package controlefinanceiro.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoDB {
    
    private static final String URL = "jdbc:sqlite:controle_financeiro.db";

    public static Connection conectar() {
        try {
            return DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.err.println("Erro na conexão: " + e.getMessage());
            return null;
        }
    }

    public static void criarTabela() {
        String sqlCategorias = "CREATE TABLE IF NOT EXISTS categorias (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL);";
        
        // Cria as tabelas que ainda não existem (se já existem, não faz nada)
        String sqlContas = "CREATE TABLE IF NOT EXISTS contas (id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL, tipo TEXT NOT NULL, saldo_inicial REAL DEFAULT 0.0, saldo_atual REAL DEFAULT 0.0);";
        String sqlCartoes = "CREATE TABLE IF NOT EXISTS cartoes_credito (id INTEGER PRIMARY KEY AUTOINCREMENT, conta_id INTEGER, nome TEXT NOT NULL, limite_total REAL NOT NULL, dia_fechamento INTEGER, dia_vencimento INTEGER, FOREIGN KEY(conta_id) REFERENCES contas(id));";
        String sqlLancamentos = "CREATE TABLE IF NOT EXISTS lancamentos (id INTEGER PRIMARY KEY AUTOINCREMENT, conta_id INTEGER NOT NULL, tipo TEXT NOT NULL, valor REAL NOT NULL, data TEXT NOT NULL, descricao TEXT NOT NULL, FOREIGN KEY(conta_id) REFERENCES contas(id));";
        String sqlFaturas = "CREATE TABLE IF NOT EXISTS faturas_cartao (id INTEGER PRIMARY KEY AUTOINCREMENT, cartao_id INTEGER NOT NULL, valor REAL NOT NULL, data_compra TEXT NOT NULL, descricao TEXT NOT NULL, mes_fatura INTEGER NOT NULL, ano_fatura INTEGER NOT NULL, status TEXT DEFAULT 'ABERTA', FOREIGN KEY(cartao_id) REFERENCES cartoes_credito(id));";

        // Insere padrões iniciais se as tabelas estiverem vazias
        String sqlContaPadrao = "INSERT INTO contas (nome, tipo, saldo_inicial, saldo_atual) SELECT 'Carteira', 'Dinheiro', 0.0, 0.0 WHERE NOT EXISTS (SELECT 1 FROM contas);";
        String sqlCategoriaPadrao = "INSERT INTO categorias (nome) SELECT 'Outros' WHERE NOT EXISTS (SELECT 1 FROM categorias);";
                     
        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            
            // 1. Garante que as tabelas existem
            stmt.execute(sqlCategorias);
            stmt.execute(sqlContas);
            stmt.execute(sqlCartoes);
            stmt.execute(sqlLancamentos);
            stmt.execute(sqlFaturas);
            stmt.execute(sqlContaPadrao);
            stmt.execute(sqlCategoriaPadrao);
            
            // 2. MÁGICA DA MIGRAÇÃO: Tenta adicionar a coluna categoria_id na tabela lancamentos
            try {
                stmt.execute("ALTER TABLE lancamentos ADD COLUMN categoria_id INTEGER REFERENCES categorias(id);");
                System.out.println("Coluna 'categoria_id' adicionada à tabela de lançamentos!");
            } catch (SQLException e) {
                // A coluna já existe, então ignora.
            }

            // 3. MÁGICA DA MIGRAÇÃO PARA FATURAS: Tenta adicionar a coluna categoria_id na tabela faturas_cartao
            try {
                stmt.execute("ALTER TABLE faturas_cartao ADD COLUMN categoria_id INTEGER REFERENCES categorias(id);");
                System.out.println("Coluna 'categoria_id' adicionada à tabela de faturas_cartao!");
            } catch (SQLException e) {
                // A coluna já existe, então ignora.
            }
            
            System.out.println("Banco de dados verificado e pronto para uso.");
            
        } catch (SQLException e) {
            System.err.println("Erro ao criar as tabelas: " + e.getMessage());
        }
    }
}