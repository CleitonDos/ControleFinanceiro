package controlefinanceiro.telas;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import controlefinanceiro.dao.CartaoDAO;
import controlefinanceiro.dao.ContaDAO;
import controlefinanceiro.modelo.Cartao;
import controlefinanceiro.modelo.Conta;

public class TelaGerenciarCartoes extends JDialog {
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
    private CartaoDAO dao = new CartaoDAO();
    private ContaDAO contaDAO = new ContaDAO();

    public TelaGerenciarCartoes(JFrame telaPrincipal) {
        super(telaPrincipal, "Meus Cartões e Compromissos", true);
        setSize(720, 420);
        setLocationRelativeTo(telaPrincipal);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_JANELA);

        JPanel painelPrincipal = new JPanel(new BorderLayout(0, 16));
        painelPrincipal.setBackground(BG_SUPERFICIE);
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        String[] colunas = {"ID", "Nome", "Limite", "Fecha", "Vence", "Conta Pagadora"};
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
        colModel.getColumn(1).setMinWidth(180);
        colModel.getColumn(1).setPreferredWidth(240);
        // Coluna 2: Limite
        colModel.getColumn(2).setMinWidth(100);
        colModel.getColumn(2).setPreferredWidth(125);
        // Coluna 3: Fecha
        colModel.getColumn(3).setMinWidth(55);
        colModel.getColumn(3).setMaxWidth(85);
        colModel.getColumn(3).setPreferredWidth(65);
        // Coluna 4: Vence
        colModel.getColumn(4).setMinWidth(55);
        colModel.getColumn(4).setMaxWidth(85);
        colModel.getColumn(4).setPreferredWidth(65);
        // Coluna 5: Conta Pagadora
        colModel.getColumn(5).setMinWidth(110);
        colModel.getColumn(5).setPreferredWidth(135);

        tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85, 110)),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)
                ));
                c.setBackground(isSelected ? new Color(51, 65, 85) : BG_SUPERFICIE);
                c.setForeground(column == 0 || column == 3 || column == 4 ? FG_MUTED : FG_TEXTO);

                if (column == 3 || column == 4) {
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                } else if (column == 2) {
                    c.setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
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
                double limite = Double.parseDouble(modeloTabela.getValueAt(row, 2).toString().replace("R$ ", "").replace(",", "."));
                int fecha = (int) modeloTabela.getValueAt(row, 3);
                int vence = (int) modeloTabela.getValueAt(row, 4);
                abrirFormulario(new Cartao(id, -1, nome, limite, fecha, vence));
            }
        });
        btnDel.addActionListener(e -> {
            int row = tabela.getSelectedRow();
            if (row != -1) {
                int id = (int) modeloTabela.getValueAt(row, 0);
                if (JOptionPane.showConfirmDialog(this, "Excluir cartão?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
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
        for (Cartao c : dao.listarTodos()) {
            String nomeConta = "";
            for (Conta conta : contaDAO.listarTodas()) {
                if (conta.getId() == c.getContaId()) nomeConta = conta.getNome();
            }
            modeloTabela.addRow(new Object[]{
                c.getId(),
                c.getNome(),
                String.format("R$ %.2f", c.getLimiteTotal()),
                c.getDiaFechamento(),
                c.getDiaVencimento(),
                nomeConta
            });
        }
    }

    private void abrirFormulario(Cartao cartao) {
        JPanel p = new JPanel(new GridLayout(5, 2, 8, 10));
        p.setBackground(BG_SUPERFICIE);
        p.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JTextField txtNome = new JTextField();
        txtNome.setFont(FONT_INPUT);

        JTextField txtLimite = new JTextField("0,00");
        txtLimite.setFont(FONT_INPUT);

        JTextField txtFechamento = new JTextField("1");
        txtFechamento.setFont(FONT_INPUT);

        JTextField txtVencimento = new JTextField("1");
        txtVencimento.setFont(FONT_INPUT);

        JComboBox<Conta> cbConta = new JComboBox<>();
        cbConta.setFont(FONT_INPUT);
        for (Conta c : contaDAO.listarTodas()) {
            cbConta.addItem(c);
        }

        if (cartao != null) {
            txtNome.setText(cartao.getNome());
            txtLimite.setText(String.valueOf(cartao.getLimiteTotal()).replace(".", ","));
            txtFechamento.setText(String.valueOf(cartao.getDiaFechamento()));
            txtVencimento.setText(String.valueOf(cartao.getDiaVencimento()));
            for (int i = 0; i < cbConta.getItemCount(); i++) {
                if (cbConta.getItemAt(i).getId() == cartao.getContaId()) {
                    cbConta.setSelectedIndex(i);
                    break;
                }
            }
        }

        p.add(criarLabel("Nome:")); p.add(txtNome);
        p.add(criarLabel("Limite Total:")); p.add(txtLimite);
        p.add(criarLabel("Dia Fechamento:")); p.add(txtFechamento);
        p.add(criarLabel("Dia Vencimento:")); p.add(txtVencimento);
        p.add(criarLabel("Conta Pagadora:")); p.add(cbConta);

        if (JOptionPane.showConfirmDialog(this, p, cartao == null ? "Novo Cartão" : "Editar Cartão", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                double limite = Double.parseDouble(txtLimite.getText().replace(",", "."));
                int fecha = Integer.parseInt(txtFechamento.getText());
                int vence = Integer.parseInt(txtVencimento.getText());
                Conta contaSel = (Conta) cbConta.getSelectedItem();
                int contaId = contaSel != null ? contaSel.getId() : -1;
                String nomeDigitado = txtNome.getText().trim();

                if (cartao == null) {
                    dao.inserir(new Cartao(contaId, nomeDigitado, limite, fecha, vence));
                } else {
                    dao.atualizar(new Cartao(cartao.getId(), contaId, nomeDigitado, limite, fecha, vence));
                }
                carregarTabela();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Valores inválidos!");
            }
        }
    }
}