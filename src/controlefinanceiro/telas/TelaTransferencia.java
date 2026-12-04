package controlefinanceiro.telas;

import controlefinanceiro.dao.ContaDAO;
import controlefinanceiro.modelo.Conta;
import controlefinanceiro.util.ConexaoDB;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class TelaTransferencia extends JDialog {
    private JComboBox<Conta> cbOrigem;
    private JComboBox<Conta> cbDestino;
    private JTextField txtValor;
    private JTextField txtData;
    private JButton btnTransferir;
    private JButton btnCancelar;
    
    private ContaDAO contaDAO = new ContaDAO();
    private boolean sucesso = false;

    public TelaTransferencia(JFrame parent) {
        super(parent, "Nova Transferência entre Contas", true);
        setSize(400, 320);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(15, 23, 42)); // Fundo escuro padrão

        // Painel Principal
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0;

        // Estilos de fontes e cores
        Font fontLabel = new Font("Inter", Font.BOLD, 12);
        Font fontInput = new Font("Inter", Font.PLAIN, 13);
        Color fgLabel = new Color(226, 232, 240);

        // Conta Origem
        gbc.gridy = 0;
        JLabel lblOrigem = new JLabel("Conta de Origem (Sai o dinheiro):");
        lblOrigem.setForeground(fgLabel);
        lblOrigem.setFont(fontLabel);
        panel.add(lblOrigem, gbc);

        gbc.gridy = 1;
        cbOrigem = new JComboBox<>();
        cbOrigem.setFont(fontInput);
        panel.add(cbOrigem, gbc);

        // Conta Destino
        gbc.gridy = 2;
        JLabel lblDestino = new JLabel("Conta de Destino (Entra o dinheiro):");
        lblDestino.setForeground(fgLabel);
        lblDestino.setFont(fontLabel);
        panel.add(lblDestino, gbc);

        gbc.gridy = 3;
        cbDestino = new JComboBox<>();
        cbDestino.setFont(fontInput);
        panel.add(cbDestino, gbc);

        // Valor e Data lado a lado
        JPanel panelLinha = new JPanel(new GridLayout(1, 2, 10, 0));
        panelLinha.setBackground(new Color(30, 41, 59));

        JPanel pVal = new JPanel(new BorderLayout(0, 5));
        pVal.setBackground(new Color(30, 41, 59));
        JLabel lblValor = new JLabel("Valor (R$):");
        lblValor.setForeground(fgLabel);
        lblValor.setFont(fontLabel);
        txtValor = new JTextField();
        txtValor.setFont(fontInput);
        pVal.add(lblValor, BorderLayout.NORTH);
        pVal.add(txtValor, BorderLayout.CENTER);

        JPanel pData = new JPanel(new BorderLayout(0, 5));
        pData.setBackground(new Color(30, 41, 59));
        JLabel lblData = new JLabel("Data (dd/MM/yyyy):");
        lblData.setForeground(fgLabel);
        lblData.setFont(fontLabel);
        txtData = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        txtData.setFont(fontInput);
        pData.add(lblData, BorderLayout.NORTH);
        pData.add(txtData, BorderLayout.CENTER);

        panelLinha.add(pVal);
        panelLinha.add(pData);

        gbc.gridy = 4;
        panel.add(panelLinha, gbc);

        // Botões
        JPanel panelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panelBotoes.setBackground(new Color(30, 41, 59));
        
        btnCancelar = new JButton("Cancelar");
        btnTransferir = new JButton("Efetuar Transferência");
        btnTransferir.setBackground(new Color(16, 185, 129));
        btnTransferir.setForeground(Color.WHITE);
        btnTransferir.setFont(new Font("Inter", Font.BOLD, 12));
        btnTransferir.setFocusPainted(false);

        panelBotoes.add(btnCancelar);
        panelBotoes.add(btnTransferir);

        gbc.gridy = 5;
        gbc.insets = new Insets(20, 0, 0, 0);
        panel.add(panelBotoes, gbc);

        add(panel, BorderLayout.CENTER);

        // Carregar as contas nos Combos
        carregarContas();

        // Ações
        btnCancelar.addActionListener(e -> dispose());
        btnTransferir.addActionListener(e -> executarTransferencia());
    }

    private void carregarContas() {
        List<Conta> contas = contaDAO.listarTodas();
        for (Conta c : contas) {
            cbOrigem.addItem(c);
            cbDestino.addItem(c);
        }
    }

    private void executarTransferencia() {
        Conta origem = (Conta) cbOrigem.getSelectedItem();
        Conta destino = (Conta) cbDestino.getSelectedItem();

        if (origem == null || destino == null) {
            JOptionPane.showMessageDialog(this, "Selecione as contas de origem e destino!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (origem.getId() == destino.getId()) {
            JOptionPane.showMessageDialog(this, "A conta de origem e destino não podem ser a mesma!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double valor;
        try {
            valor = Double.parseDouble(txtValor.getText().replace(",", "."));
            if (valor <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Informe um valor válido!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String data = txtData.getText().trim();

        // Executar no Banco com Transação
        String sqlSaida = "INSERT INTO lancamentos (conta_id, tipo, valor, data, descricao) VALUES (?, 'DESPESA', ?, ?, ?)";
        String sqlEntrada = "INSERT INTO lancamentos (conta_id, tipo, valor, data, descricao) VALUES (?, 'RECEITA', ?, ?, ?)";

        try (Connection conn = ConexaoDB.conectar()) {
            conn.setAutoCommit(false);

            // 1. Lança a saída na conta de origem
            try (PreparedStatement stmt = conn.prepareStatement(sqlSaida)) {
                stmt.setInt(1, origem.getId());
                stmt.setDouble(2, valor);
                stmt.setString(3, data);
                stmt.setString(4, "Transferência enviada para " + destino.getNome());
                stmt.executeUpdate();
            }

            // 2. Lança a entrada na conta de destino
            try (PreparedStatement stmt = conn.prepareStatement(sqlEntrada)) {
                stmt.setInt(1, destino.getId());
                stmt.setDouble(2, valor);
                stmt.setString(3, data);
                stmt.setString(4, "Transferência recebida de " + origem.getNome());
                stmt.executeUpdate();
            }

            conn.commit();

            // Recalcula o saldo de ambas as contas
            contaDAO.recalcularSaldo(origem.getId());
            contaDAO.recalcularSaldo(destino.getId());

            sucesso = true;
            JOptionPane.showMessageDialog(this, "Transferência realizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            dispose();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao realizar transferência: " + e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSucesso() {
        return sucesso;
    }
}