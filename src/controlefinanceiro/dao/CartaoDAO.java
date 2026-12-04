package controlefinanceiro.dao;

import controlefinanceiro.modelo.Cartao;
import controlefinanceiro.util.ConexaoDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartaoDAO {
    public List<Cartao> listarTodos() {
        List<Cartao> lista = new ArrayList<>();
        String sql = "SELECT * FROM cartoes_credito ORDER BY id ASC";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cartao(rs.getInt("id"), rs.getInt("conta_id"), rs.getString("nome"), rs.getDouble("limite_total"), rs.getInt("dia_fechamento"), rs.getInt("dia_vencimento")));
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return lista;
    }

    // MÉTODO NOVO ADICIONADO AQUI
    public Cartao buscarPorId(int id) {
        Cartao cartao = null;
        String sql = "SELECT * FROM cartoes_credito WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                cartao = new Cartao(
                    rs.getInt("id"),
                    rs.getInt("conta_id"),
                    rs.getString("nome"),
                    rs.getDouble("limite_total"),
                    rs.getInt("dia_fechamento"),
                    rs.getInt("dia_vencimento")
                );
            }
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return cartao;
    }

    public void inserir(Cartao c) {
        String sql = "INSERT INTO cartoes_credito (conta_id, nome, limite_total, dia_fechamento, dia_vencimento) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getContaId());
            stmt.setString(2, c.getNome());
            stmt.setDouble(3, c.getLimiteTotal());
            stmt.setInt(4, c.getDiaFechamento());
            stmt.setInt(5, c.getDiaVencimento());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public void atualizar(Cartao c) {
        String sql = "UPDATE cartoes_credito SET conta_id = ?, nome = ?, limite_total = ?, dia_fechamento = ?, dia_vencimento = ? WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, c.getContaId());
            stmt.setString(2, c.getNome());
            stmt.setDouble(3, c.getLimiteTotal());
            stmt.setInt(4, c.getDiaFechamento());
            stmt.setInt(5, c.getDiaVencimento());
            stmt.setInt(6, c.getId());
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }

    public void deletar(int id) {
        String sql = "DELETE FROM cartoes_credito WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) { System.err.println(e.getMessage()); }
    }
}