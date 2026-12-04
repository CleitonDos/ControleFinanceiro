package controlefinanceiro.telas;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import controlefinanceiro.dao.ContaDAO;
import controlefinanceiro.modelo.Conta;

public class TelaGerenciarContas extends JDialog {
    private static final Color BG_JANELA = new Color(15, 23, 42);
    private static final Color BG_SUPERFICIE = new Color(30, 41, 59);
    private static final Color BG_HEADER_TABELA = new Color(15, 23, 42);
    private static final Color BORDA = new Color(51, 65, 85);
    private static final Color FG_LABEL = new Color(226, 232, 240);
    private static final Color FG_TEXTO = new Color(248, 250, 252);
    private static final Color FG_MUTED = new Color(148, 163, 184);
    private static final Color COR_SUCESSO = new Color(16, 185, 129);
    private static final Color COR_PERIGO = new Color(239, 68, 68);
    private static final Font FONT_LABEL = new Font("Inter", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("Inter", Font.PLAIN, 13);

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private ContaDAO dao = new ContaDAO();

    public TelaGerenciarContas(JFrame telaPrincipal) {
        super(telaPrincipal, "Minhas Contas", true);
        setSize(720, 420);
        setLocationRelativeTo(telaPrincipal);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_JANELA);

        JPanel painelPrincipal = new JPanel(new BorderLayout(0, 16));
        painelPrincipal.setBackground(BG_SUPERFICIE);
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] colunas = {"ID", "Nome", "Tipo", "Saldo Inicial", "Saldo Atual"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(34);
        tabela.setFont(FONT_INPUT);
        tabela.setBackground(BG_SUPERFICIE);
        tabela.setForeground(FG_TEXTO);
        tabela.setShowGrid(false);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        tabela.getTableHeader().setPreferredSize(new Dimension(0, 36));
        tabela.getTableHeader().setFont(FONT_LABEL);
        tabela.getTableHeader().setBackground(BG_HEADER_TABELA);
        tabela.getTableHeader().setForeground(FG_MUTED);
        tabela.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA));

        TableColumnModel colModel = tabela.getColumnModel();
        // Coluna 0: ID oculto
        colModel.getColumn(0).setMinWidth(0);
        colModel.getColumn(0).setMaxWidth(0);
        colModel.getColumn(0).setPreferredWidth(0);
        // Coluna 1: Nome (mais larga)
        colModel.getColumn(1).setMinWidth(220);
        colModel.getColumn(1).setPreferredWidth(270);
        // Coluna 2: Tipo
        colModel.getColumn(2).setMinWidth(105);
        colModel.getColumn(2).setPreferredWidth(130);
        // Coluna 3: Saldo Inicial
        colModel.getColumn(3).setMinWidth(110);
        colModel.getColumn(3).setPreferredWidth(130);
        // Coluna 4: Saldo Atual
        colModel.getColumn(4).setMinWidth(110);
        colModel.getColumn(4).setPreferredWidth(130);

        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85, 110)),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                c.setBackground(isSelected ? new Color(51, 65, 85) : BG_SUPERFICIE);
                c.setFont(FONT_INPUT);

                if (column == 1) {
                    c.setForeground(FG_TEXTO);
                    c.setFont(FONT_LABEL);
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 2) {
                    c.setForeground(FG_MUTED);
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 3) {
                    c.setForeground(FG_MUTED);
                    c.setHorizontalAlignment(SwingConstants.RIGHT);
                } else if (column == 4) {
                    c.setForeground(COR_SUCESSO);
                    c.setFont(FONT_LABEL);
                    c.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    c.setForeground(FG_MUTED);
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }
        });

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createLineBorder(BORDA, 1));
        scroll.getViewport().setBackground(BG_SUPERFICIE);
        painelPrincipal.add(scroll, BorderLayout.CENTER);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoes.setBackground(BG_SUPERFICIE);

        JButton btnAdd = new JButton("Adicionar");
        btnAdd.putClientProperty("JButton.backgroundColor", COR_SUCESSO);
        btnAdd.setBackground(COR_SUCESSO);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(FONT_LABEL);
        btnAdd.setFocusPainted(false);

        JButton btnEdit = new JButton("Editar");
        btnEdit.putClientProperty("JButton.backgroundColor", BG_JANELA);
        btnEdit.setBackground(BG_JANELA);
        btnEdit.setForeground(FG_LABEL);
        btnEdit.setFont(FONT_LABEL);
        btnEdit.setFocusPainted(false);

        JButton btnDel = new JButton("Excluir");
        btnDel.putClientProperty("JButton.backgroundColor", BG_JANELA);
        btnDel.setBackground(BG_JANELA);
        btnDel.setForeground(COR_PERIGO);
        btnDel.setFont(FONT_LABEL);
        btnDel.setFocusPainted(false);

        painelBotoes.add(btnAdd);
        painelBotoes.add(btnEdit);
        painelBotoes.add(btnDel);
        painelPrincipal.add(painelBotoes, BorderLayout.SOUTH);

        add(painelPrincipal, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> abrirFormulario(null));
        btnEdit.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row != -1) {
                int id = (int) modeloTabela.getValueAt(row, 0);
                String nome = (String) modeloTabela.getValueAt(row, 1);
                String tipo = (String) modeloTabela.getValueAt(row, 2);
                double saldo = Double.parseDouble(modeloTabela.getValueAt(row, 3).toString().replace("R$ ", "").replace(",", "."));
                abrirFormulario(new Conta(id, nome, tipo, saldo, saldo));
            }
        });
        btnDel.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row != -1) {
                int id = (int) modeloTabela.getValueAt(row, 0);
                if (JOptionPane.showConfirmDialog(this, "Excluir conta?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dao.deletar(id);
                    carregarTabela();
                }
            }
        });
        carregarTabela();
    }

    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(FG_LABEL);
        lbl.setFont(FONT_LABEL);
        return lbl;
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        for (Conta c : dao.listarTodas()) {
            modeloTabela.addRow(new Object[]{
                c.getId(),
                c.getNome(),
                c.getTipo(),
                String.format("R$ %.2f", c.getSaldoInicial()),
                String.format("R$ %.2f", c.getSaldoAtual())
            });
        }
    }

    private void abrirFormulario(Conta conta) {
        JPanel p = new JPanel(new GridLayout(3, 2, 8, 10));
        p.setBackground(BG_SUPERFICIE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTextField txtNome = new JTextField();
        txtNome.setFont(FONT_INPUT);

        JComboBox<String> cbTipo = new JComboBox<>(new String[]{"Conta Corrente", "Dinheiro", "Poupança", "Investimento"});
        cbTipo.setFont(FONT_INPUT);

        JTextField txtSaldo = new JTextField("0,00");
        txtSaldo.setFont(FONT_INPUT);

        if (conta != null) {
            txtNome.setText(conta.getNome());
            cbTipo.setSelectedItem(conta.getTipo());
            txtSaldo.setText(String.valueOf(conta.getSaldoInicial()).replace(".", ","));
        }

        p.add(criarLabel("Nome:")); p.add(txtNome);
        p.add(criarLabel("Tipo:")); p.add(cbTipo);
        p.add(criarLabel("Saldo Inicial:")); p.add(txtSaldo);

        if (JOptionPane.showConfirmDialog(this, p, conta == null ? "Nova Conta" : "Editar Conta", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                double saldo = Double.parseDouble(txtSaldo.getText().replace(",", "."));
                String nomeDigitado = txtNome.getText().trim();
                String tipoSelecionado = cbTipo.getSelectedItem().toString();
                if (conta == null) {
                    dao.inserir(new Conta(nomeDigitado, tipoSelecionado, saldo));
                } else {
                    dao.atualizar(new Conta(conta.getId(), nomeDigitado, tipoSelecionado, saldo, saldo));
                }
                carregarTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Valor inválido!");
            }
        }
    }
}