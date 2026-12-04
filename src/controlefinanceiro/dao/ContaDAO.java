package controlefinanceiro.dao;

import controlefinanceiro.modelo.Conta;
import controlefinanceiro.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContaDAO {
    
    public List<Conta> listarTodas() {
        List<Conta> lista = new ArrayList<>();
        String sql = "SELECT * FROM contas ORDER BY id ASC";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Conta(rs.getInt("id"), rs.getString("nome"), rs.getString("tipo"), rs.getDouble("saldo_inicial"), rs.getDouble("saldo_atual")));
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    public void inserir(Conta c) {
        String sql = "INSERT INTO contas (nome, tipo, saldo_inicial, saldo_atual) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getNome());
            stmt.setString(2, c.getTipo());
            stmt.setDouble(3, c.getSaldoInicial());
            stmt.setDouble(4, c.getSaldoInicial());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public void atualizar(Conta c) {
        String sql = "UPDATE contas SET nome = ?, tipo = ?, saldo_inicial = ? WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, c.getNome());
            stmt.setString(2, c.getTipo());
            stmt.setDouble(3, c.getSaldoInicial());
            stmt.setInt(4, c.getId());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM contas WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    // ATUALIZADO: Agora recebe uma lista de IDs
    public double getSaldoInicialTotal(List<Integer> contaIds) {
        String sql = "SELECT SUM(saldo_inicial) AS total FROM contas";
        
        if (contaIds != null && !contaIds.isEmpty()) {
            String placeholders = String.join(",", Collections.nCopies(contaIds.size(), "?"));
            sql += " WHERE id IN (" + placeholders + ")";
        }
        
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            if (contaIds != null && !contaIds.isEmpty()) {
                for (int i = 0; i < contaIds.size(); i++) {
                    stmt.setInt(i + 1, contaIds.get(i));
                }
            }
            try (ResultSet rs = stmt.executeQuery()) { return rs.getDouble("total"); }
        } catch (SQLException e) { return 0.0; }
    }

    public void recalcularSaldo(int contaId) {
        String sqlSoma = "SELECT SUM(CASE WHEN tipo = 'RECEITA' THEN valor ELSE 0 END) - SUM(CASE WHEN tipo = 'DESPESA' THEN valor ELSE 0 END) AS diff FROM lancamentos WHERE conta_id = ?";
        String sqlSaldo = "SELECT saldo_inicial FROM contas WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar()) {
            double saldoInicial = 0, diff = 0;
            try (PreparedStatement stmt = conn.prepareStatement(sqlSaldo)) {
                stmt.setInt(1, contaId);
                try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) saldoInicial = rs.getDouble("saldo_inicial"); }
            }
            try (PreparedStatement stmt = conn.prepareStatement(sqlSoma)) {
                stmt.setInt(1, contaId);
                try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) diff = rs.getDouble("diff"); }
            }
            double novoSaldo = saldoInicial + diff;
            try (Connection conn2 = ConexaoDB.conectar(); PreparedStatement stmt = conn2.prepareStatement("UPDATE contas SET saldo_atual = ? WHERE id = ?")) {
                stmt.setDouble(1, novoSaldo);
                stmt.setInt(2, contaId);
                stmt.executeUpdate();
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }
}