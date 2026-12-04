package controlefinanceiro.dao;

import controlefinanceiro.modelo.Lancamento;
import controlefinanceiro.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LancamentoDAO {
    
    public void inserir(Lancamento l) {
        String sql = "INSERT INTO lancamentos (conta_id, categoria_id, tipo, valor, data, descricao) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, l.getContaId());
            if (l.getCategoriaId() > 0) stmt.setInt(2, l.getCategoriaId());
            else stmt.setNull(2, Types.INTEGER);
            stmt.setString(3, l.getTipo());
            stmt.setDouble(4, l.getValor());
            stmt.setString(5, l.getData());
            stmt.setString(6, l.getDescricao());
            stmt.executeUpdate();
            new ContaDAO().recalcularSaldo(l.getContaId());
        } catch (SQLException e) { System.err.println("Erro ao inserir: " + e.getMessage()); }
    }

    public void atualizar(Lancamento l) {
        String sql = "UPDATE lancamentos SET conta_id = ?, categoria_id = ?, tipo = ?, valor = ?, data = ?, descricao = ? WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, l.getContaId());
            if (l.getCategoriaId() > 0) stmt.setInt(2, l.getCategoriaId());
            else stmt.setNull(2, Types.INTEGER);
            stmt.setString(3, l.getTipo());
            stmt.setDouble(4, l.getValor());
            stmt.setString(5, l.getData());
            stmt.setString(6, l.getDescricao());
            stmt.setInt(7, l.getId());
            stmt.executeUpdate();
            new ContaDAO().recalcularSaldo(l.getContaId());
        } catch (SQLException e) { System.err.println("Erro ao atualizar: " + e.getMessage()); }
    }

    // ======================= LISTAR POR MES ANO CONTA (AGORA COM LISTA) ============================
    public List<Lancamento> listarPorMesAnoConta(String mesAno, List<Integer> contaIds) {
        List<Lancamento> lista = new ArrayList<>();
        String sql = "SELECT l.*, c.nome AS nome_conta, cat.nome AS nome_categoria " +
                     "FROM lancamentos l " +
                     "INNER JOIN contas c ON l.conta_id = c.id " +
                     "LEFT JOIN categorias cat ON l.categoria_id = cat.id " +
                     "WHERE l.data LIKE ?";
                     
        if (contaIds != null && !contaIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(contaIds.size(), "?"));
            sql += " AND l.conta_id IN (" + placeholders + ")";
        }
        sql += " ORDER BY SUBSTR(l.data, 7, 4) ASC, SUBSTR(l.data, 4, 2) ASC, SUBSTR(l.data, 1, 2) ASC, l.id ASC";
        
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + mesAno);
            if (contaIds != null && !contaIds.isEmpty()) {
                for (int i = 0; i < contaIds.size(); i++) {
                    stmt.setInt(i + 2, contaIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String catNome = rs.getString("nome_categoria");
                    if (catNome == null) catNome = "Sem Categoria";
                    
                    lista.add(new Lancamento(
                        rs.getInt("id"), rs.getInt("conta_id"), rs.getInt("categoria_id"),
                        rs.getString("tipo"), rs.getDouble("valor"), rs.getString("data"), 
                        rs.getString("descricao"), rs.getString("nome_conta"), catNome
                    ));
                }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }
    // ============================== FIM ======================================

    public double somar(int tipo, List<Integer> contaIds) { 
        String tipoStr = (tipo == 1) ? "RECEITA" : "DESPESA";
        String sql = "SELECT SUM(valor) AS total FROM lancamentos WHERE tipo = ?";
        
        if (contaIds != null && !contaIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(contaIds.size(), "?"));
            sql += " AND conta_id IN (" + placeholders + ")";
        }
        
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tipoStr);
            if (contaIds != null && !contaIds.isEmpty()) {
                for (int i = 0; i < contaIds.size(); i++) {
                    stmt.setInt(i + 2, contaIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) { return rs.getDouble("total"); }
        } catch (SQLException e) { return 0.0; }
    }

    public double somarAcumuladoAteMes(int mes, int ano, List<Integer> contaIds) {
        String sql = "SELECT SUM(CASE WHEN tipo = 'RECEITA' THEN valor ELSE -valor END) AS total FROM lancamentos WHERE (SUBSTR(data, 7, 4) < ?) OR (SUBSTR(data, 7, 4) = ? AND SUBSTR(data, 4, 2) < ?)";
        
        if (contaIds != null && !contaIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(contaIds.size(), "?"));
            sql += " AND conta_id IN (" + placeholders + ")";
        }
        
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            String anoStr = String.valueOf(ano);
            String mesStr = String.format("%02d", mes);
            stmt.setString(1, anoStr);
            stmt.setString(2, anoStr);
            stmt.setString(3, mesStr);
            
            if (contaIds != null && !contaIds.isEmpty()) {
                for (int i = 0; i < contaIds.size(); i++) {
                    stmt.setInt(i + 4, contaIds.get(i));
                }
            }
            
            try (ResultSet rs = stmt.executeQuery()) { return rs.getDouble("total"); }
        } catch (SQLException e) { return 0.0; }
    }

    public Map<String, Double> obterTotaisPorCategoria(String mesAno, List<Integer> contaIds) {
        Map<String, Double> totais = new LinkedHashMap<>();
        String sql = "SELECT IFNULL(cat.nome, 'Sem Categoria') AS categoria, SUM(l.valor) AS total " +
                     "FROM lancamentos l " +
                     "LEFT JOIN categorias cat ON l.categoria_id = cat.id " +
                     "WHERE l.tipo = 'DESPESA' AND l.data LIKE ?";
                     
        if (contaIds != null && !contaIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(contaIds.size(), "?"));
            sql += " AND l.conta_id IN (" + placeholders + ")";
        }
        sql += " GROUP BY l.categoria_id ORDER BY total DESC";

        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + mesAno);
            if (contaIds != null && !contaIds.isEmpty()) {
                for (int i = 0; i < contaIds.size(); i++) {
                    stmt.setInt(i + 2, contaIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    totais.put(rs.getString("categoria"), rs.getDouble("total"));
                }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return totais;
    }

    public void deletar(int id, int contaId) {
        String sql = "DELETE FROM lancamentos WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            new ContaDAO().recalcularSaldo(contaId);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }
}