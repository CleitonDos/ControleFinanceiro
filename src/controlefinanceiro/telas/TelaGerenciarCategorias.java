package controlefinanceiro.telas;

import controlefinanceiro.dao.CategoriaDAO;
import controlefinanceiro.modelo.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaGerenciarCategorias extends JDialog {
    private JTable tabela;
    private DefaultTableModel modelo;
    private CategoriaDAO categoriaDAO = new CategoriaDAO();
    
    // Cores padrão do tema escuro
    private Color bgBody = new Color(15, 23, 42);
    private Color bgSurface = new Color(30, 41, 59);
    private Color borderColor = new Color(51, 65, 85);
    private Color textMain = new Color(248, 250, 252);
    private Color textMuted = new Color(148, 163, 184);
    private Color colorPrimary = new Color(16, 185, 129);
    private Color colorDanger = new Color(244, 63, 94);

    public TelaGerenciarCategorias(JFrame parent) {
        super(parent, "Gerenciar Categorias", true);
        setSize(500, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        getContentPane().setBackground(bgBody);

        // Painel Principal
        JPanel painel = new JPanel(new BorderLayout(0, 15));
        painel.setBackground(bgBody);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Título / Topo
        JLabel lblTitulo = new JLabel("Categorias Cadastradas");
        lblTitulo.setFont(new Font("Inter", Font.BOLD, 16));
        lblTitulo.setForeground(textMain);
        painel.add(lblTitulo, BorderLayout.NORTH);

        // Tabela
        modelo = new DefaultTableModel(new String[]{"ID", "Nome da Categoria"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tabela = new JTable(modelo);
        tabela.setRowHeight(30);
        tabela.setFont(new Font("Inter", Font.PLAIN, 13));
        tabela.setBackground(bgSurface);
        tabela.setForeground(textMain);
        tabela.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
        tabela.getTableHeader().setBackground(bgSurface);
        tabela.getTableHeader().setForeground(textMuted);
        
        // Esconde a coluna de ID se preferir, ou deixa visível. Vamos ocultar o ID para ficar mais limpo se quiser, ou manter.
        tabela.getColumnModel().getColumn(0).setMaxWidth(50);

        JScrollPane scrollPane = new JScrollPane(tabela);
        scrollPane.getViewport().setBackground(bgSurface);
        painel.add(scrollPane, BorderLayout.CENTER);

        // Painel de Botões Inferior
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoes.setBackground(bgBody);

        JButton btnNovo = new JButton("+ Nova Categoria");
        btnNovo.setBackground(colorPrimary);
        btnNovo.setForeground(Color.BLACK);
        btnNovo.setFont(new Font("Inter", Font.BOLD, 12));
        btnNovo.setFocusPainted(false);

        JButton btnEditar = new JButton("Editar");
        btnEditar.setBackground(new Color(59, 130, 246));
        btnEditar.setForeground(Color.WHITE);
        btnEditar.setFont(new Font("Inter", Font.BOLD, 12));
        btnEditar.setFocusPainted(false);

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setBackground(colorDanger);
        btnExcluir.setForeground(Color.WHITE);
        btnExcluir.setFont(new Font("Inter", Font.BOLD, 12));
        btnExcluir.setFocusPainted(false);

        painelBotoes.add(btnNovo);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);

        painel.add(painelBotoes, BorderLayout.SOUTH);
        add(painel, BorderLayout.CENTER);

        // Ações dos botões
        btnNovo.addActionListener(e -> acaoNovaCategoria());
        btnEditar.addActionListener(e -> acaoEditarCategoria());
        btnExcluir.addActionListener(e -> acaoExcluirCategoria());

        carregarTabela();
    }

    private void carregarTabela() {
        modelo.setRowCount(0);
        List<Categoria> lista = categoriaDAO.listarTodas();
        for (Categoria c : lista) {
            modelo.addRow(new Object[]{c.getId(), c.getNome()});
        }
    }

    private void acaoNovaCategoria() {
        String nome = JOptionPane.showInputDialog(this, "Digite o nome da nova categoria:", "Nova Categoria", JOptionPane.QUESTION_MESSAGE);
        if (nome != null && !nome.trim().isEmpty()) {
            Categoria c = new Categoria();
            c.setNome(nome.trim());
            categoriaDAO.inserir(c);
            carregarTabela();
        }
    }

    private void acaoEditarCategoria() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria para editar!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelo.getValueAt(linhaSelecionada, 0);
        String nomeAtual = (String) modelo.getValueAt(linhaSelecionada, 1);

        String novoNome = (String) JOptionPane.showInputDialog(this, "Edite o nome da categoria:", "Editar Categoria", JOptionPane.QUESTION_MESSAGE, null, null, nomeAtual);
        if (novoNome != null && !novoNome.trim().isEmpty()) {
            Categoria c = new Categoria();
            c.setId(id);
            c.setNome(novoNome.trim());
            categoriaDAO.atualizar(c); // Certifique-se de que o método atualizar existe no CategoriaDAO
            carregarTabela();
        }
    }

    private void acaoExcluirCategoria() {
        int linhaSelecionada = tabela.getSelectedRow();
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma categoria para excluir!", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) modelo.getValueAt(linhaSelecionada, 0);
        String nome = (String) modelo.getValueAt(linhaSelecionada, 1);

        int confirmacao = JOptionPane.showConfirmDialog(this, "Deseja realmente excluir a categoria \"" + nome + "\"?", "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
        if (confirmacao == JOptionPane.YES_OPTION) {
            categoriaDAO.excluir(id); // Certifique-se de que o método excluir existe no CategoriaDAO
            carregarTabela();
        }
    }
}