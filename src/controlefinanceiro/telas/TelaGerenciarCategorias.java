package controlefinanceiro.telas;

import controlefinanceiro.dao.CategoriaDAO;
import controlefinanceiro.modelo.Categoria;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TelaGerenciarCategorias extends JDialog {

    private JTable tabela;
    private DefaultTableModel modeloTabela;
    private CategoriaDAO dao = new CategoriaDAO();

    public TelaGerenciarCategorias(JFrame parent) {
        super(parent, "Gerenciar Categorias", true);
        setSize(450, 420);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // Tabela de listagem
        String[] colunas = {"ID", "Nome da Categoria"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabela = new JTable(modeloTabela);
        tabela.setRowHeight(32);
        tabela.setFont(new Font("Inter", Font.PLAIN, 14));
        tabela.getTableHeader().setFont(new Font("Inter", Font.BOLD, 13));
        
        // Esconde a coluna ID
        tabela.getColumnModel().getColumn(0).setMinWidth(0);
        tabela.getColumnModel().getColumn(0).setMaxWidth(0);
        tabela.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scroll, BorderLayout.CENTER);

        // Painel de botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));

        JButton btnAdicionar = new JButton("Adicionar");
        btnAdicionar.putClientProperty("JButton.buttonType", "roundRect");

        JButton btnEditar = new JButton("Editar");
        btnEditar.putClientProperty("JButton.buttonType", "roundRect");

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.setForeground(new Color(239, 68, 68));
        btnExcluir.putClientProperty("JButton.buttonType", "roundRect");

        JButton btnFechar = new JButton("Fechar");
        btnFechar.putClientProperty("JButton.buttonType", "roundRect");

        painelBotoes.add(btnAdicionar);
        painelBotoes.add(btnEditar);
        painelBotoes.add(btnExcluir);
        painelBotoes.add(btnFechar);
        add(painelBotoes, BorderLayout.SOUTH);

        // Ações dos botões
        btnAdicionar.addActionListener(e -> abrirFormulario(null));

        btnEditar.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma categoria para editar.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabela.getValueAt(linha, 0);
            String nome = (String) modeloTabela.getValueAt(linha, 1);
            abrirFormulario(new Categoria(id, nome));
        });

        btnExcluir.addActionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (linha == -1) {
                JOptionPane.showMessageDialog(this, "Selecione uma categoria para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int id = (int) modeloTabela.getValueAt(linha, 0);
            String nome = (String) modeloTabela.getValueAt(linha, 1);

            int resp = JOptionPane.showConfirmDialog(this,
                    "Deseja realmente excluir a categoria \"" + nome + "\"?",
                    "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

            if (resp == JOptionPane.YES_OPTION) {
                boolean ok = dao.deletar(id);
                if (ok) {
                    carregarTabela();
                } else {
                    JOptionPane.showMessageDialog(this, "Erro ao excluir categoria.", "Erro", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnFechar.addActionListener(e -> dispose());

        carregarTabela();
    }

    private void carregarTabela() {
        modeloTabela.setRowCount(0);
        List<Categoria> categorias = dao.listarTodas();
        for (Categoria c : categorias) {
            modeloTabela.addRow(new Object[]{c.getId(), c.getNome()});
        }
    }

    private void abrirFormulario(Categoria categoriaParaEditar) {
        String titulo = (categoriaParaEditar == null) ? "Nova Categoria" : "Editar Categoria";
        String nomeInicial = (categoriaParaEditar == null) ? "" : categoriaParaEditar.getNome();

        String nome = (String) JOptionPane.showInputDialog(
                this,
                "Nome da Categoria:",
                titulo,
                JOptionPane.PLAIN_MESSAGE,
                null,
                null,
                nomeInicial
        );

        // Se o usuário cancelou ou deixou em branco
        if (nome == null) return;
        nome = nome.trim();
        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(this, "O nome da categoria não pode ficar vazio.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (categoriaParaEditar == null) {
            dao.inserir(new Categoria(nome));
        } else {
            dao.atualizar(new Categoria(categoriaParaEditar.getId(), nome));
        }
        carregarTabela();
    }
}