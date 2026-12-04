package controlefinanceiro.dao;

import controlefinanceiro.modelo.FaturaCartao;
import controlefinanceiro.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FaturaCartaoDAO {
    
    public void inserir(FaturaCartao f) {
        String sql = "INSERT INTO faturas_cartao (cartao_id, categoria_id, valor, data_compra, descricao, mes_fatura, ano_fatura, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, f.getCartaoId());
            if (f.getCategoriaId() > 0) stmt.setInt(2, f.getCategoriaId());
            else stmt.setNull(2, Types.INTEGER);
            stmt.setDouble(3, f.getValor());
            stmt.setString(4, f.getDataCompra());
            stmt.setString(5, f.getDescricao());
            stmt.setInt(6, f.getMesFatura());
            stmt.setInt(7, f.getAnoFatura());
            stmt.setString(8, f.getStatus());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public List<FaturaCartao> listarPorMesAnoCartao(int mes, int ano, List<Integer> cartaoIds) {
        List<FaturaCartao> lista = new ArrayList<>();
        String sql = "SELECT f.*, c.nome AS nome_cartao FROM faturas_cartao f INNER JOIN cartoes_credito c ON f.cartao_id = c.id WHERE f.mes_fatura = ? AND f.ano_fatura = ?";
        
        if (cartaoIds != null && !cartaoIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(cartaoIds.size(), "?"));
            sql += " AND f.cartao_id IN (" + placeholders + ")";
        }
        sql += " ORDER BY SUBSTR(f.data_compra, 7, 4) ASC, SUBSTR(f.data_compra, 4, 2) ASC, SUBSTR(f.data_compra, 1, 2) ASC, f.id ASC";

        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mes);
            stmt.setInt(2, ano);
            if (cartaoIds != null && !cartaoIds.isEmpty()) {
                for (int i = 0; i < cartaoIds.size(); i++) {
                    stmt.setInt(i + 3, cartaoIds.get(i));
                }
            }
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new FaturaCartao(
                        rs.getInt("id"), rs.getInt("cartao_id"), rs.getInt("categoria_id"),
                        rs.getDouble("valor"), rs.getString("data_compra"), rs.getString("descricao"), 
                        rs.getInt("mes_fatura"), rs.getInt("ano_fatura"), rs.getString("status"), 
                        rs.getString("nome_cartao")
                    ));
                }
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    public double somarFaturaAberta(int mes, int ano, List<Integer> cartaoIds) {
        String sql = "SELECT SUM(valor) AS total FROM faturas_cartao WHERE mes_fatura = ? AND ano_fatura = ? AND status = 'ABERTA'";
        if (cartaoIds != null && !cartaoIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(cartaoIds.size(), "?"));
            sql += " AND cartao_id IN (" + placeholders + ")";
        }
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mes);
            stmt.setInt(2, ano);
            if (cartaoIds != null && !cartaoIds.isEmpty()) {
                for (int i = 0; i < cartaoIds.size(); i++) {
                    stmt.setInt(i + 3, cartaoIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) { 
                if (rs.next()) return rs.getDouble("total"); 
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return 0.0;
    }

    public double somarFaturaPaga(int mes, int ano, List<Integer> cartaoIds) {
        String sql = "SELECT SUM(valor) AS total FROM faturas_cartao WHERE mes_fatura = ? AND ano_fatura = ? AND status = 'PAGA'";
        if (cartaoIds != null && !cartaoIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(cartaoIds.size(), "?"));
            sql += " AND cartao_id IN (" + placeholders + ")";
        }
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, mes);
            stmt.setInt(2, ano);
            if (cartaoIds != null && !cartaoIds.isEmpty()) {
                for (int i = 0; i < cartaoIds.size(); i++) {
                    stmt.setInt(i + 3, cartaoIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) { 
                if (rs.next()) return rs.getDouble("total"); 
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return 0.0;
    }

    public double somarFaturaTotalCartao(int cartaoId) {
        String sql = "SELECT SUM(valor) AS total FROM faturas_cartao WHERE cartao_id = ? AND status != 'PAGA'";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cartaoId);
            try (ResultSet rs = stmt.executeQuery()) { return rs.getDouble("total"); }
        } catch (SQLException e) { return 0.0; }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM faturas_cartao WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public void atualizar(FaturaCartao f) {
        String sql = "UPDATE faturas_cartao SET cartao_id = ?, categoria_id = ?, valor = ?, data_compra = ?, descricao = ?, mes_fatura = ?, ano_fatura = ?, status = ? WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, f.getCartaoId());
            if (f.getCategoriaId() > 0) stmt.setInt(2, f.getCategoriaId());
            else stmt.setNull(2, Types.INTEGER);
            stmt.setDouble(3, f.getValor());
            stmt.setString(4, f.getDataCompra());
            stmt.setString(5, f.getDescricao());
            stmt.setInt(6, f.getMesFatura());
            stmt.setInt(7, f.getAnoFatura());
            stmt.setString(8, f.getStatus());
            stmt.setInt(9, f.getId());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public boolean pagarFatura(int faturaId, int contaId, String dataPagamento) {
        String sqlBuscarFatura = "SELECT valor, descricao, mes_fatura, ano_fatura FROM faturas_cartao WHERE id = ? AND status = 'ABERTA'";
        String sqlAtualizarFatura = "UPDATE faturas_cartao SET status = 'PAGA' WHERE id = ?";
        String sqlInserirDespesa = "INSERT INTO lancamentos (conta_id, tipo, valor, data, descricao) VALUES (?, 'DESPESA', ?, ?, ?)";

        try (Connection conn = ConexaoDB.conectar()) {
            conn.setAutoCommit(false);

            double valor = 0.0;
            String descOriginal = "";
            int mes = 0, ano = 0;

            try (PreparedStatement pstmtBusca = conn.prepareStatement(sqlBuscarFatura)) {
                pstmtBusca.setInt(1, faturaId);
                try (ResultSet rs = pstmtBusca.executeQuery()) {
                    if (rs.next()) {
                        valor = rs.getDouble("valor");
                        descOriginal = rs.getString("descricao");
                        mes = rs.getInt("mes_fatura");
                        ano = rs.getInt("ano_fatura");
                    } else {
                        return false;
                    }
                }
            }

            try (PreparedStatement pstmtFat = conn.prepareStatement(sqlAtualizarFatura)) {
                pstmtFat.setInt(1, faturaId);
                pstmtFat.executeUpdate();
            }

            try (PreparedStatement pstmtLanc = conn.prepareStatement(sqlInserirDespesa)) {
                pstmtLanc.setInt(1, contaId);
                pstmtLanc.setDouble(2, valor);
                pstmtLanc.setString(3, dataPagamento);
                pstmtLanc.setString(4, "Pgto Fatura: " + descOriginal + " (" + String.format("%02d/%d", mes, ano) + ")");
                pstmtLanc.executeUpdate();
            }

            conn.commit();
            
            System.out.println("Pagamento de fatura: contaId=" + contaId + ", valor=" + valor + ", data=" + dataPagamento);
            
            new ContaDAO().recalcularSaldo(contaId);
            
            return true;

        } catch (SQLException e) {
            System.err.println("Erro ao pagar fatura: " + e.getMessage());
            return false;
        }
    }
}