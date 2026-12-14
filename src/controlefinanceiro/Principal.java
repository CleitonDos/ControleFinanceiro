package controlefinanceiro;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

import com.formdev.flatlaf.FlatDarkLaf;
import com.toedter.calendar.JDateChooser;
import controlefinanceiro.dao.LancamentoDAO;
import controlefinanceiro.dao.FaturaCartaoDAO;
import controlefinanceiro.dao.ContaDAO;
import controlefinanceiro.dao.CartaoDAO;
import controlefinanceiro.modelo.Conta;
import controlefinanceiro.modelo.Cartao;
import controlefinanceiro.modelo.Lancamento;
import controlefinanceiro.modelo.FaturaCartao;
import controlefinanceiro.telas.TelaNovaTransacao;
import controlefinanceiro.telas.TelaTransferencia;
import controlefinanceiro.telas.TelaGerenciarContas;
import controlefinanceiro.telas.TelaGerenciarCartoes;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.labels.StandardPieToolTipGenerator;
import org.jfree.chart.plot.PiePlot3D;
import org.jfree.chart.util.Rotation;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Tela Principal do sistema "Controle Financeiro".
 */
public class Principal {

    // =========================================================================
    // PALETA DE CORES GLOBAL DO TEMA ESCURO
    // =========================================================================
    static Color bgBody = new Color(11, 17, 32);
    static Color bgSurface = new Color(30, 41, 59);
    static Color bgInput = new Color(15, 23, 42);
    static Color borderColor = new Color(51, 65, 85);
    static Color textMain = new Color(248, 250, 252);
    static Color textMuted = new Color(148, 163, 184);
    static Color colorPrimary = new Color(59, 130, 246);
    static Color colorSuccess = new Color(16, 185, 129);
    static Color colorDanger = new Color(239, 68, 68);
    static Color colorWarning = new Color(245, 158, 11);
    static Color colorTabSelected = new Color(59, 130, 246);

    // =========================================================================
    // FORMATADORES
    // =========================================================================
    static final Locale LOCALE_PT_BR = new Locale("pt", "BR");
    static final NumberFormat MOEDA_BR = NumberFormat.getCurrencyInstance(LOCALE_PT_BR);
    static final NumberFormat PCT_BR = NumberFormat.getPercentInstance(LOCALE_PT_BR);

    // =========================================================================
    // COMPONENTES E DAOs
    // =========================================================================
    static JFrame janela;
    static LancamentoDAO lancamentoDAO = new LancamentoDAO();
    static FaturaCartaoDAO faturaDAO = new FaturaCartaoDAO();
    static ContaDAO contaDAO = new ContaDAO();
    static CartaoDAO cartaoDAO = new CartaoDAO();

    // =========================================================================
    // FILTROS
    // =========================================================================
    static JComboBox<String> cbMes, cbAno;
    static JButton btnFiltroConta, btnFiltroCartao, btnFiltroStatus;
    static JPopupMenu popupFiltroConta, popupFiltroCartao, popupFiltroStatus;

    static Set<Integer> idsContasSelecionadas = new HashSet<>();
    static Set<Integer> idsCartoesSelecionados = new HashSet<>();
    static Set<String> statusSelecionados = new HashSet<>();
    static boolean atualizandoCombos = false;

    // =========================================================================
    // LABELS
    // =========================================================================
    static JLabel lblSaldoContaVal = new JLabel("R$ 0,00"), lblRecContaVal = new JLabel("R$ 0,00"), lblDespContaVal = new JLabel("R$ 0,00");
    static JLabel lblContaFiltroCard = new JLabel("Todas as Contas");
    static JLabel lblFaturaVal = new JLabel("R$ 0,00"), lblLimiteVal = new JLabel("R$ 0,00"), lblComprasCartaoVal = new JLabel("R$ 0,00");
    static JLabel lblCountContas = new JLabel("0 registros"), lblCountCartoes = new JLabel("0 registros");

    // =========================================================================
    // TABELAS E GRÁFICOS
    // =========================================================================
    static JTable tabelaContas, tabelaCartoes;
    static DefaultTableModel modeloContas, modeloCartoes;
    static List<Lancamento> listaLancamentos = new ArrayList<>();
    static List<FaturaCartao> listaFaturas = new ArrayList<>();

    static ChartPanel graficoContas, graficoCartoes;
    static JLabel lblCentroTotalContas, lblCentroTotalCartoes;
    static JPanel painelLegendaContas, painelLegendaCartoes;

    static final int MARGEM_ESQ = 20, MARGEM_DIR = 20, MARGEM_TOPO = 14, MARGEM_BAIXO = 20, ALTURA_CARD = 96;

    public static void main(String[] args) {
        controlefinanceiro.util.ConexaoDB.criarTabela();
        try { UIManager.setLookAndFeel(new FlatDarkLaf()); } catch (Exception ex) {}

        UIManager.put("TabbedPane.selectedBackground", bgBody);
        UIManager.put("TabbedPane.background", bgBody);
        UIManager.put("TabbedPane.contentAreaColor", bgBody);
        UIManager.put("TabbedPane.tabAreaBackground", bgBody);
        UIManager.put("TabbedPane.underlineColor", colorTabSelected);
        UIManager.put("TabbedPane.hoverColor", bgSurface);
        UIManager.put("TabbedPane.focusColor", new Color(0, 0, 0, 0));

        janela = new JFrame("Controle Financeiro");
        configurarIcone();
        janela.setSize(1240, 820);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLocationRelativeTo(null);

        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.setBackground(bgBody);

        // CABEÇALHO
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(bgBody);
        header.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, MARGEM_ESQ, MARGEM_TOPO, MARGEM_DIR));

        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.X_AXIS));
        headerLeft.setOpaque(false);

        JLabel logo = new JLabel("Controle Financeiro");
        logo.setFont(new Font("Inter", Font.BOLD, 20));
        logo.setForeground(colorSuccess);
        headerLeft.add(logo);
        headerLeft.add(Box.createHorizontalStrut(24));

        JPanel periodSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        periodSelector.setOpaque(false);
        JLabel lblPeriodo = new JLabel("Período:");
        lblPeriodo.setFont(new Font("Inter", Font.PLAIN, 13));
        lblPeriodo.setForeground(textMuted);

        String[] meses = {"Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho", "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};
        cbMes = estilizarCombo(new JComboBox<>(meses));
        int anoAtual = LocalDate.now().getYear();
        String[] anos = new String[10];
        for (int i = 0; i < 10; i++) anos[i] = String.valueOf(anoAtual + i);
        cbAno = estilizarCombo(new JComboBox<>(anos));

        cbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cbAno.setSelectedItem(String.valueOf(anoAtual));
        cbMes.addActionListener(e -> carregarDados());
        cbAno.addActionListener(e -> carregarDados());

        periodSelector.add(lblPeriodo);
        periodSelector.add(cbMes);
        periodSelector.add(cbAno);
        headerLeft.add(periodSelector);
        header.add(headerLeft, BorderLayout.WEST);

        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JButton btnContas = criarBotaoOutline("Gerenciar Contas");
        btnContas.addActionListener(e -> { new TelaGerenciarContas(janela).setVisible(true); atualizarCombosFiltro(); carregarDados(); });

        JButton btnCartoes = criarBotaoOutline("Gerenciar Compromissos");
        btnCartoes.addActionListener(e -> { new TelaGerenciarCartoes(janela).setVisible(true); atualizarCombosFiltro(); carregarDados(); });

        JButton btnTransferencia = criarBotaoOutline("Transferência");
        btnTransferencia.setForeground(colorPrimary);
        btnTransferencia.addActionListener(e -> {
            TelaTransferencia tela = new TelaTransferencia(janela);
            tela.setVisible(true);
            if (tela.isSucesso()) carregarDados();
        });

        JButton btnNova = new JButton("+ Nova Transação");
        btnNova.setBackground(colorPrimary);
        btnNova.setForeground(Color.WHITE);
        btnNova.setFont(new Font("Inter", Font.BOLD, 13));
        btnNova.setFocusPainted(false);
        btnNova.putClientProperty("JButton.buttonType", "roundRect");
        btnNova.addActionListener(e -> {
            TelaNovaTransacao tela = new TelaNovaTransacao(janela, 1);
            tela.setVisible(true);
            for (Lancamento l : tela.getLancamentosSalvos()) lancamentoDAO.inserir(l);
            for (FaturaCartao f : tela.getFaturasSalvas()) faturaDAO.inserir(f);
            carregarDados();
        });

        headerRight.add(btnContas); headerRight.add(btnCartoes); headerRight.add(btnTransferencia); headerRight.add(btnNova);
        header.add(headerRight, BorderLayout.EAST);

        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setBackground(bgBody);
        headerContainer.add(header, BorderLayout.CENTER);
        JPanel linhaSep = new JPanel();
        linhaSep.setPreferredSize(new Dimension(0, 1));
        linhaSep.setBackground(borderColor);
        headerContainer.add(linhaSep, BorderLayout.SOUTH);
        painelPrincipal.add(headerContainer, BorderLayout.NORTH);

        // ABAS
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("Inter", Font.PLAIN, 14));
        abas.setOpaque(false);
        abas.setBackground(bgBody);
        abas.putClientProperty("JTabbedPane.tabType", "underlined");
        abas.setBorder(BorderFactory.createEmptyBorder(12, MARGEM_ESQ, 0, MARGEM_DIR));

        JLabel lblAbaContas = new JLabel("Contas e Dinheiro");
        lblAbaContas.setOpaque(false);
        lblAbaContas.setFont(new Font("Inter", Font.PLAIN, 14));
        lblAbaContas.setForeground(textMuted);
        lblAbaContas.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        JLabel lblAbaCartoes = new JLabel("Compromissos");
        lblAbaCartoes.setOpaque(false);
        lblAbaCartoes.setFont(new Font("Inter", Font.PLAIN, 14));
        lblAbaCartoes.setForeground(textMuted);
        lblAbaCartoes.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        abas.addTab(null, null, criarAbaContas(), null);
        abas.setTabComponentAt(0, lblAbaContas);
        abas.addTab(null, null, criarAbaCartoes(), null);
        abas.setTabComponentAt(1, lblAbaCartoes);

        abas.addChangeListener(e -> {
            int selectedIndex = abas.getSelectedIndex();
            for (int i = 0; i < abas.getTabCount(); i++) {
                JLabel lbl = (JLabel) abas.getTabComponentAt(i);
                if (lbl != null) {
                    if (i == selectedIndex) {
                        lbl.setForeground(textMain);
                        lbl.setFont(new Font("Inter", Font.BOLD, 14));
                    } else {
                        lbl.setForeground(textMuted);
                        lbl.setFont(new Font("Inter", Font.PLAIN, 14));
                    }
                }
            }
        });

        lblAbaContas.setForeground(textMain);
        lblAbaContas.setFont(new Font("Inter", Font.BOLD, 14));

        painelPrincipal.add(abas, BorderLayout.CENTER);
        janela.add(painelPrincipal);

        atualizarCombosFiltro();
        carregarDados();
        janela.setVisible(true);
    }

    private static void configurarIcone() {
    URL url = Principal.class.getResource("/controlefinanceiro/Icone/Carteira.png");
    if (url == null) {
        return;
    }
    Image img = new ImageIcon(url).getImage();
    janela.setIconImage(img);
}

    private static <T> JComboBox<T> estilizarCombo(JComboBox<T> combo) {
        combo.setBackground(bgSurface);
        combo.setForeground(textMain);
        combo.setFont(new Font("Inter", Font.PLAIN, 13));
        combo.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        return combo;
    }

    private static String formatarMoeda(double valor) {
        return MOEDA_BR.format(valor);
    }

    private static JButton criarBotaoOutline(String texto) {
        JButton btn = new JButton(texto);
        btn.setBackground(bgBody);
        btn.setForeground(textMuted);
        btn.setFont(new Font("Inter", Font.PLAIN, 13));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(borderColor, 1),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setFocusPainted(false);
        return btn;
    }

    // =========================================================================
    // FILTROS (AGORA COM JCHECKBOX PARA NÃO FECHAR O MENU)
    // =========================================================================

    private static JButton criarBotaoFiltroMultiplo(String textoPadrao, List<?> itens,
                                                     Set<Integer> selecionados,
                                                     Consumer<Set<Integer>> onChange,
                                                     boolean isConta) {
        JButton btn = criarBotaoOutline(textoPadrao);
        btn.setPreferredSize(new Dimension(170, 30));

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(bgSurface);

        if (isConta) popupFiltroConta = popup;
        else popupFiltroCartao = popup;

        popularPopupFiltro(popup, textoPadrao, btn, itens, selecionados, onChange);

        btn.addActionListener(e -> {
            popularPopupFiltro(popup, textoPadrao, btn, itens, selecionados, onChange);
            popup.show(btn, 0, btn.getHeight());
        });
        return btn;
    }

    private static void popularPopupFiltro(JPopupMenu popup, String textoPadrao, JButton btn,
                                            List<?> itens, Set<Integer> selecionados,
                                            Consumer<Set<Integer>> onChange) {
        popup.removeAll();

        JPanel painelItens = new JPanel();
        painelItens.setLayout(new BoxLayout(painelItens, BoxLayout.Y_AXIS));
        painelItens.setBackground(bgSurface);
        painelItens.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JCheckBox cbTodos = new JCheckBox("Todos");
        cbTodos.setBackground(bgSurface);
        cbTodos.setForeground(textMain);
        cbTodos.setFocusPainted(false);
        cbTodos.setSelected(selecionados.isEmpty());
        cbTodos.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        cbTodos.setMaximumSize(new Dimension(Integer.MAX_VALUE, cbTodos.getPreferredSize().height));

        List<JCheckBox> checkboxesIndividuais = new ArrayList<>();

        cbTodos.addActionListener(e -> {
            if (cbTodos.isSelected()) {
                selecionados.clear();
                for (JCheckBox cb : checkboxesIndividuais) {
                    cb.setSelected(false);
                }
                atualizarTextoBotaoFiltro(btn, textoPadrao, selecionados);
                onChange.accept(selecionados);
            }
        });

        painelItens.add(cbTodos);
        painelItens.add(new JSeparator());

        for (Object item : itens) {
            int id = -1;
            String nome = "";

            if (item instanceof Conta) {
                id = ((Conta) item).getId();
                nome = ((Conta) item).getNome();
            } else if (item instanceof Cartao) {
                id = ((Cartao) item).getId();
                nome = ((Cartao) item).getNome();
            }

            final int finalId = id;
            JCheckBox cbItem = new JCheckBox(nome);
            cbItem.setBackground(bgSurface);
            cbItem.setForeground(textMain);
            cbItem.setFocusPainted(false);
            cbItem.setSelected(selecionados.contains(id));
            cbItem.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
            cbItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, cbItem.getPreferredSize().height));

            cbItem.addActionListener(e -> {
                if (cbItem.isSelected()) selecionados.add(finalId);
                else selecionados.remove(finalId);

                cbTodos.setSelected(selecionados.isEmpty());
                atualizarTextoBotaoFiltro(btn, textoPadrao, selecionados);
                onChange.accept(selecionados);
            });

            checkboxesIndividuais.add(cbItem);
            painelItens.add(cbItem);
        }

        JScrollPane scroll = new JScrollPane(painelItens);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(bgSurface);
        int alturaPreferida = painelItens.getPreferredSize().height;
        scroll.setPreferredSize(new Dimension(180, Math.min(250, alturaPreferida + 10)));

        popup.add(scroll);
    }

    private static void atualizarTextoBotaoFiltro(JButton btn, String textoPadrao, Set<Integer> selecionados) {
        if (selecionados.isEmpty()) btn.setText(textoPadrao);
        else btn.setText(selecionados.size() + " selecionado(s)");
    }

    private static JButton criarBotaoFiltroStatus() {
        JButton btn = criarBotaoOutline("Todos os Status");
        btn.setPreferredSize(new Dimension(140, 30));

        popupFiltroStatus = new JPopupMenu();
        popupFiltroStatus.setBackground(bgSurface);

        popularPopupFiltroStatus(btn);

        btn.addActionListener(e -> {
            popularPopupFiltroStatus(btn);
            popupFiltroStatus.show(btn, 0, btn.getHeight());
        });

        return btn;
    }

    private static void popularPopupFiltroStatus(JButton btn) {
        popupFiltroStatus.removeAll();

        JPanel painelItens = new JPanel();
        painelItens.setLayout(new BoxLayout(painelItens, BoxLayout.Y_AXIS));
        painelItens.setBackground(bgSurface);
        painelItens.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JCheckBox cbTodos = new JCheckBox("Todos");
        cbTodos.setBackground(bgSurface);
        cbTodos.setForeground(textMain);
        cbTodos.setFocusPainted(false);
        cbTodos.setSelected(statusSelecionados.isEmpty());
        cbTodos.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        cbTodos.setMaximumSize(new Dimension(Integer.MAX_VALUE, cbTodos.getPreferredSize().height));

        JCheckBox cbAberta = new JCheckBox("Aberta");
        cbAberta.setBackground(bgSurface);
        cbAberta.setForeground(textMain);
        cbAberta.setFocusPainted(false);
        cbAberta.setSelected(statusSelecionados.contains("ABERTA"));
        cbAberta.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        cbAberta.setMaximumSize(new Dimension(Integer.MAX_VALUE, cbAberta.getPreferredSize().height));

        JCheckBox cbPaga = new JCheckBox("Paga");
        cbPaga.setBackground(bgSurface);
        cbPaga.setForeground(textMain);
        cbPaga.setFocusPainted(false);
        cbPaga.setSelected(statusSelecionados.contains("PAGA"));
        cbPaga.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        cbPaga.setMaximumSize(new Dimension(Integer.MAX_VALUE, cbPaga.getPreferredSize().height));

        cbTodos.addActionListener(e -> {
            if (cbTodos.isSelected()) {
                statusSelecionados.clear();
                cbAberta.setSelected(false);
                cbPaga.setSelected(false);
                atualizarTextoBotaoStatus(btn);
                carregarDados();
            }
        });

        cbAberta.addActionListener(e -> {
            if (cbAberta.isSelected()) statusSelecionados.add("ABERTA");
            else statusSelecionados.remove("ABERTA");
            cbTodos.setSelected(statusSelecionados.isEmpty());
            atualizarTextoBotaoStatus(btn);
            carregarDados();
        });

        cbPaga.addActionListener(e -> {
            if (cbPaga.isSelected()) statusSelecionados.add("PAGA");
            else statusSelecionados.remove("PAGA");
            cbTodos.setSelected(statusSelecionados.isEmpty());
            atualizarTextoBotaoStatus(btn);
            carregarDados();
        });

        painelItens.add(cbTodos);
        painelItens.add(new JSeparator());
        painelItens.add(cbAberta);
        painelItens.add(cbPaga);

        popupFiltroStatus.add(painelItens);
    }

    private static void atualizarTextoBotaoStatus(JButton btn) {
        if (statusSelecionados.isEmpty()) {
            btn.setText("Todos os Status");
        } else if (statusSelecionados.size() == 2) {
            btn.setText("Abertas e Pagas");
        } else if (statusSelecionados.contains("ABERTA")) {
            btn.setText("Apenas Abertas");
        } else if (statusSelecionados.contains("PAGA")) {
            btn.setText("Apenas Pagas");
        }
    }

    private static void atualizarCombosFiltro() {
        atualizandoCombos = true;

        if (popupFiltroConta != null && btnFiltroConta != null) {
            List<Conta> contas = contaDAO.listarTodas();
            Set<Integer> idsValidos = new HashSet<>();
            for (Conta c : contas) idsValidos.add(c.getId());
            idsContasSelecionadas.retainAll(idsValidos);

            popularPopupFiltro(popupFiltroConta, "Todas as Contas", btnFiltroConta,
                    contas, idsContasSelecionadas,
                    sel -> { if (!atualizandoCombos) carregarDados(); });

            atualizarTextoBotaoFiltro(btnFiltroConta, "Todas as Contas", idsContasSelecionadas);
        }

        if (popupFiltroCartao != null && btnFiltroCartao != null) {
            List<Cartao> cartoes = cartaoDAO.listarTodos();
            Set<Integer> idsValidos = new HashSet<>();
            for (Cartao c : cartoes) idsValidos.add(c.getId());
            idsCartoesSelecionados.retainAll(idsValidos);

            popularPopupFiltro(popupFiltroCartao, "Todos os Cartões", btnFiltroCartao,
                    cartoes, idsCartoesSelecionados,
                    sel -> { if (!atualizandoCombos) carregarDados(); });

            atualizarTextoBotaoFiltro(btnFiltroCartao, "Todos os Cartões", idsCartoesSelecionados);
        }

        atualizandoCombos = false;
    }

    // =========================================================================
    // CRIAÇÃO DAS ABAS
    // =========================================================================

    private static JPanel criarAbaContas() {
        JPanel painelAba = new JPanel(new GridBagLayout());
        painelAba.setBackground(bgBody);
        painelAba.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, 0, MARGEM_BAIXO, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        JPanel cardSaldo = criarCardKPI("Saldo Geral (Contas)", lblSaldoContaVal, colorPrimary, lblContaFiltroCard);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.33; gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 18, 10);
        painelAba.add(cardSaldo, gbc);

        JPanel cardRec = criarCardKPI("Receitas no Mês", lblRecContaVal, colorSuccess);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 5, 18, 10);
        painelAba.add(cardRec, gbc);

        JPanel cardDesp = criarCardKPI("Despesas no Mês", lblDespContaVal, colorDanger);
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.34;
        gbc.insets = new Insets(0, 5, 18, 0);
        painelAba.add(cardDesp, gbc);

        JPanel cardTabela = criarCardPrototipo();
        cardTabela.setLayout(new BorderLayout(0, 0));

        JPanel headerTabela = new JPanel(new BorderLayout());
        headerTabela.setBackground(bgInput);
        headerTabela.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        JPanel painelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painelTitulo.setOpaque(false);
        JLabel lblTransacoes = new JLabel("Lançamentos Recentes");
        lblTransacoes.setFont(new Font("Inter", Font.BOLD, 15));
        lblTransacoes.setForeground(textMain);
        painelTitulo.add(lblTransacoes);

        lblCountContas.setOpaque(true);
        lblCountContas.setBackground(borderColor);
        lblCountContas.setForeground(textMuted);
        lblCountContas.setFont(new Font("Inter", Font.BOLD, 11));
        lblCountContas.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        painelTitulo.add(lblCountContas);

        headerTabela.add(painelTitulo, BorderLayout.WEST);

        JPanel painelDireitaHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelDireitaHeader.setOpaque(false);

        btnFiltroConta = criarBotaoFiltroMultiplo("Todas as Contas", contaDAO.listarTodas(), idsContasSelecionadas,
            (sel) -> { if (!atualizandoCombos) carregarDados(); }, true);

        JButton btnEditar = criarBotaoOutline("Editar");
        btnEditar.setFont(new Font("Inter", Font.PLAIN, 12));
        btnEditar.addActionListener(e -> acaoEditarLancamento());

        JButton btnDel = criarBotaoOutline("Excluir");
        btnDel.setFont(new Font("Inter", Font.PLAIN, 12));
        btnDel.setForeground(colorDanger);
        btnDel.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68, 90), 1));
        btnDel.addActionListener(e -> acaoExcluirLancamento());

        painelDireitaHeader.add(btnFiltroConta);
        painelDireitaHeader.add(btnEditar);
        painelDireitaHeader.add(btnDel);

        headerTabela.add(painelDireitaHeader, BorderLayout.EAST);
        cardTabela.add(headerTabela, BorderLayout.NORTH);

        modeloContas = new DefaultTableModel(new String[]{"Data", "Descrição", "Conta", "Categoria", "Tipo", "Valor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaContas = criarTabelaPadrao(modeloContas);
        JScrollPane scrollContas = new JScrollPane(tabelaContas);
        scrollContas.setBorder(null);
        scrollContas.getViewport().setBackground(bgSurface);
        cardTabela.add(scrollContas, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 0.66; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        painelAba.add(cardTabela, gbc);

        graficoContas = criarChartPanel();
        lblCentroTotalContas = new JLabel("R$ 0,00");
        painelLegendaContas = criarPainelLegenda();

        JPanel cardGrafico = criarCardGrafico("Despesas por Categoria", "Total Despesas:", graficoContas, lblCentroTotalContas, painelLegendaContas);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.34; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 10, 0, 0);
        painelAba.add(cardGrafico, gbc);

        return painelAba;
    }

    private static JPanel criarAbaCartoes() {
        JPanel painelAba = new JPanel(new GridBagLayout());
        painelAba.setBackground(bgBody);
        painelAba.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, 0, MARGEM_BAIXO, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        JPanel cardFatura = criarCardKPI("Fatura em Aberto", lblFaturaVal, colorDanger);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1; gbc.weightx = 0.33; gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 18, 10);
        painelAba.add(cardFatura, gbc);

        JPanel cardLimite = criarCardKPI("Limite Disponível", lblLimiteVal, colorSuccess);
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 5, 18, 10);
        painelAba.add(cardLimite, gbc);

        JPanel cardFaturaPaga = criarCardKPI("Fatura Paga", lblComprasCartaoVal, colorWarning);
        gbc.gridx = 2; gbc.gridy = 0; gbc.weightx = 0.34;
        gbc.insets = new Insets(0, 5, 18, 0);
        painelAba.add(cardFaturaPaga, gbc);

        JPanel cardTabela = criarCardPrototipo();
        cardTabela.setLayout(new BorderLayout(0, 0));

        JPanel headerTabela = new JPanel(new BorderLayout());
        headerTabela.setBackground(bgInput);
        headerTabela.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        JPanel painelTitulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        painelTitulo.setOpaque(false);
        JLabel lblComprasRecentes = new JLabel("Faturas do Mês");
        lblComprasRecentes.setFont(new Font("Inter", Font.BOLD, 15));
        lblComprasRecentes.setForeground(textMain);
        painelTitulo.add(lblComprasRecentes);

        lblCountCartoes.setOpaque(true);
        lblCountCartoes.setBackground(borderColor);
        lblCountCartoes.setForeground(textMuted);
        lblCountCartoes.setFont(new Font("Inter", Font.BOLD, 11));
        lblCountCartoes.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        painelTitulo.add(lblCountCartoes);

        headerTabela.add(painelTitulo, BorderLayout.WEST);

        JPanel painelDireitaHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        painelDireitaHeader.setOpaque(false);

        btnFiltroCartao = criarBotaoFiltroMultiplo("Todos os Cartões", cartaoDAO.listarTodos(), idsCartoesSelecionados,
            (sel) -> { if (!atualizandoCombos) carregarDados(); }, false);
        btnFiltroStatus = criarBotaoFiltroStatus();

        JButton btnEditar = criarBotaoOutline("Editar");
        btnEditar.setFont(new Font("Inter", Font.PLAIN, 12));
        btnEditar.addActionListener(e -> acaoEditarFatura());

        JButton btnPagarFatura = criarBotaoOutline("Pagar Fatura");
        btnPagarFatura.setFont(new Font("Inter", Font.PLAIN, 12));
        btnPagarFatura.setForeground(colorSuccess);
        btnPagarFatura.addActionListener(e -> acaoPagarFatura());

        JButton btnDel = criarBotaoOutline("Excluir");
        btnDel.setFont(new Font("Inter", Font.PLAIN, 12));
        btnDel.setForeground(colorDanger);
        btnDel.setBorder(BorderFactory.createLineBorder(new Color(239, 68, 68, 90), 1));
        btnDel.addActionListener(e -> acaoExcluirFatura());

        painelDireitaHeader.add(btnFiltroCartao);
        painelDireitaHeader.add(btnFiltroStatus);
        painelDireitaHeader.add(btnEditar);
        painelDireitaHeader.add(btnPagarFatura);
        painelDireitaHeader.add(btnDel);

        headerTabela.add(painelDireitaHeader, BorderLayout.EAST);
        cardTabela.add(headerTabela, BorderLayout.NORTH);

        modeloCartoes = new DefaultTableModel(new String[]{"Data", "Descrição", "Cartão", "Conta Pagadora", "Status", "Valor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaCartoes = criarTabelaPadrao(modeloCartoes);
        JScrollPane scrollCartoes = new JScrollPane(tabelaCartoes);
        scrollCartoes.setBorder(null);
        scrollCartoes.getViewport().setBackground(bgSurface);
        cardTabela.add(scrollCartoes, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.weightx = 0.66; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        painelAba.add(cardTabela, gbc);

        graficoCartoes = criarChartPanel();
        lblCentroTotalCartoes = new JLabel("R$ 0,00");
        painelLegendaCartoes = criarPainelLegenda();

        JPanel cardGrafico = criarCardGrafico("Resumo Visual", "Fatura em Aberto:", graficoCartoes, lblCentroTotalCartoes, painelLegendaCartoes);

        gbc.gridx = 2; gbc.gridy = 1; gbc.gridwidth = 1; gbc.weightx = 0.34; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 10, 0, 0);
        painelAba.add(cardGrafico, gbc);

        return painelAba;
    }

    // =========================================================================
    // COMPONENTES CUSTOMIZADOS
    // =========================================================================

    private static ChartPanel criarChartPanel() {
        ChartPanel panel = new ChartPanel(null);
        panel.setOpaque(false);
        panel.setDisplayToolTips(true);
        panel.setInitialDelay(150);
        panel.setReshowDelay(50);
        panel.setDismissDelay(8000);
        panel.setMouseWheelEnabled(false);
        panel.setMinimumSize(new Dimension(180, 175));
        panel.setPreferredSize(new Dimension(240, 210));
        return panel;
    }

    private static JPanel criarPainelLegenda() {
        JPanel legenda = new JPanel();
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.setBackground(bgSurface);
        legenda.setBorder(BorderFactory.createEmptyBorder(6, 16, 12, 16));
        return legenda;
    }

    private static JPanel criarCardGrafico(String tituloCard, String tituloTotal, ChartPanel chartPanel, JLabel lblValorTotal, JPanel painelLegenda) {
        JPanel cardGrafico = criarCardPrototipo();
        cardGrafico.setLayout(new BorderLayout());

        JPanel headerGrafico = new JPanel(new BorderLayout());
        headerGrafico.setBackground(bgInput);
        headerGrafico.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));
        JLabel lblResumo = new JLabel(tituloCard);
        lblResumo.setFont(new Font("Inter", Font.BOLD, 15));
        lblResumo.setForeground(textMain);
        headerGrafico.add(lblResumo, BorderLayout.WEST);
        cardGrafico.add(headerGrafico, BorderLayout.NORTH);

        JPanel areaCentral = new JPanel(new BorderLayout());
        areaCentral.setOpaque(false);
        areaCentral.add(chartPanel, BorderLayout.CENTER);

        JPanel barraTotal = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        barraTotal.setOpaque(false);
        barraTotal.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));

        JLabel lblTituloTotal = new JLabel(tituloTotal);
        lblTituloTotal.setFont(new Font("Inter", Font.PLAIN, 12));
        lblTituloTotal.setForeground(textMuted);

        lblValorTotal.setFont(new Font("Inter", Font.BOLD, 14));
        lblValorTotal.setForeground(textMain);

        barraTotal.add(lblTituloTotal);
        barraTotal.add(lblValorTotal);
        areaCentral.add(barraTotal, BorderLayout.SOUTH);

        JScrollPane scrollLegenda = new JScrollPane(painelLegenda);
        scrollLegenda.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(51, 65, 85, 110)));
        scrollLegenda.getViewport().setBackground(bgSurface);
        scrollLegenda.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollLegenda.setPreferredSize(new Dimension(0, 185));
        scrollLegenda.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        cardGrafico.add(areaCentral, BorderLayout.CENTER);
        cardGrafico.add(scrollLegenda, BorderLayout.SOUTH);

        return cardGrafico;
    }

    private static JPanel criarCardPrototipo() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape clip = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(bgSurface);
                g2.fill(clip);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(clip);
                g2.dispose();
            }
        };
    }

    private static JPanel criarCardKPI(String titulo, JLabel lblValor, Color corDestaque) {
        return criarCardKPI(titulo, lblValor, corDestaque, null);
    }

    private static JPanel criarCardKPI(String titulo, JLabel lblValor, Color corDestaque, JLabel lblExtra) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape round = new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(bgSurface);
                g2.fill(round);
                Shape oldClip = g2.getClip();
                g2.clip(round);
                g2.setColor(corDestaque);
                g2.fillRect(0, 0, 5, getHeight());
                g2.setClip(oldClip);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(round);
                g2.dispose();
            }
        };

        card.setPreferredSize(new Dimension(0, ALTURA_CARD));
        card.setMinimumSize(new Dimension(0, ALTURA_CARD));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_CARD));

        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Inter", Font.PLAIN, 13));
        lblTitulo.setForeground(textMuted);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(14, 22, 0, 20);
        card.add(lblTitulo, gbc);

        JPanel painelBase = new JPanel(new GridBagLayout());
        painelBase.setOpaque(false);
        GridBagConstraints gb = new GridBagConstraints();
        gb.gridy = 0;
        gb.fill = GridBagConstraints.NONE;

        lblValor.setFont(new Font("Inter", Font.BOLD, 24));
        lblValor.setForeground(corDestaque);
        gb.gridx = 0;
        gb.weightx = 0;
        gb.anchor = GridBagConstraints.WEST;
        gb.insets = new Insets(0, 0, 0, 0);
        painelBase.add(lblValor, gb);

        if (lblExtra != null) {
            lblExtra.setFont(new Font("Inter", Font.BOLD, 16));
            lblExtra.setForeground(colorWarning);
            lblExtra.setHorizontalAlignment(SwingConstants.RIGHT);
            gb.gridx = 1;
            gb.weightx = 1.0;
            gb.anchor = GridBagConstraints.EAST;
            gb.fill = GridBagConstraints.HORIZONTAL;
            gb.insets = new Insets(0, 12, 0, 0);
            painelBase.add(lblExtra, gb);
        }

        gbc.gridy = 1;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(0, 22, 14, 20);
        card.add(painelBase, gbc);

        return card;
    }

    private static JTable criarTabelaPadrao(DefaultTableModel modelo) {
        JTable t = new JTable(modelo);
        t.setRowHeight(40);
        t.setFont(new Font("Inter", Font.PLAIN, 13));
        t.setBackground(bgSurface);
        t.setForeground(textMain);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.getTableHeader().setPreferredSize(new Dimension(0, 38));
        t.getTableHeader().setFont(new Font("Inter", Font.BOLD, 11));
        t.getTableHeader().setBackground(bgSurface);
        t.getTableHeader().setForeground(textMuted);
        t.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor));

        boolean isTabelaCartoes = "Conta Pagadora".equals(t.getColumnName(3));

        if (!isTabelaCartoes) {
            t.getColumnModel().getColumn(0).setPreferredWidth(90);
            t.getColumnModel().getColumn(0).setMaxWidth(100);
            t.getColumnModel().getColumn(1).setPreferredWidth(280);
            t.getColumnModel().getColumn(1).setMinWidth(200);
            t.getColumnModel().getColumn(2).setPreferredWidth(95);
            t.getColumnModel().getColumn(3).setPreferredWidth(110);
            t.getColumnModel().getColumn(4).setPreferredWidth(95);
            t.getColumnModel().getColumn(5).setPreferredWidth(110);
        } else {
            t.getColumnModel().getColumn(0).setPreferredWidth(90);
            t.getColumnModel().getColumn(0).setMaxWidth(100);
            t.getColumnModel().getColumn(1).setPreferredWidth(200);
            t.getColumnModel().getColumn(1).setMinWidth(150);
            t.getColumnModel().getColumn(2).setPreferredWidth(100);
            t.getColumnModel().getColumn(3).setPreferredWidth(120);
            t.getColumnModel().getColumn(4).setPreferredWidth(90);
            t.getColumnModel().getColumn(5).setPreferredWidth(110);
        }

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85, 110)),
                    BorderFactory.createEmptyBorder(0, 16, 0, 16)
                ));
                if (isSelected) {
                    c.setBackground(new Color(51, 65, 85));
                    c.setForeground(textMain);
                } else {
                    c.setBackground(bgSurface);
                    c.setForeground(textMain);
                }

                if (column == 0) {
                    c.setForeground(textMuted);
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 1) {
                    c.setForeground(textMain);
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 2 || column == 3) {
                    c.setForeground(textMuted);
                    c.setHorizontalAlignment(SwingConstants.LEFT);
                } else if (column == 4) {
                    String tipo = (String) value;
                    c.setHorizontalAlignment(SwingConstants.CENTER);
                    if ("RECEITA".equals(tipo)) {
                        c.setText("<html><div style='text-align: center;'><span style='background-color: rgba(16, 185, 129, 0.15); color: #10b981; padding: 3px 8px; border-radius: 5px; font-size: 11px; font-weight: bold;'>Receita</span></div></html>");
                    } else if ("DESPESA".equals(tipo)) {
                        c.setText("<html><div style='text-align: center;'><span style='background-color: rgba(239, 68, 68, 0.15); color: #ef4444; padding: 3px 8px; border-radius: 5px; font-size: 11px; font-weight: bold;'>Despesa</span></div></html>");
                    } else if ("ABERTA".equals(tipo)) {
                        c.setText("<html><div style='text-align: center;'><span style='background-color: rgba(59, 130, 246, 0.15); color: #3b82f6; padding: 3px 8px; border-radius: 5px; font-size: 11px; font-weight: bold;'>Aberta</span></div></html>");
                    } else if ("PAGA".equals(tipo)) {
                        c.setText("<html><div style='text-align: center;'><span style='background-color: rgba(16, 185, 129, 0.15); color: #10b981; padding: 3px 8px; border-radius: 5px; font-size: 11px; font-weight: bold;'>Paga</span></div></html>");
                    }
                } else if (column == 5) {
                    c.setHorizontalAlignment(SwingConstants.RIGHT);
                    String tipo = (String) table.getModel().getValueAt(row, 4);
                    if ("RECEITA".equals(tipo) || "PAGA".equals(tipo)) {
                        c.setForeground(colorSuccess);
                    } else if ("DESPESA".equals(tipo) || "ABERTA".equals(tipo)) {
                        c.setForeground(colorDanger);
                    }
                }
                return c;
            }
        });
        return t;
    }

    // =========================================================================
    // CARREGAMENTO DOS DADOS
    // =========================================================================

    public static void carregarDados() {
        int mes = cbMes.getSelectedIndex() + 1;
        int ano = Integer.parseInt(cbAno.getSelectedItem().toString());
        String mesAnoStr = String.format("%02d/%d", mes, ano);

        List<Integer> contasParaFiltrar = new ArrayList<>(idsContasSelecionadas);
        if (contasParaFiltrar.isEmpty()) {
            for (Conta c : contaDAO.listarTodas()) contasParaFiltrar.add(c.getId());
        }

        if (idsContasSelecionadas.isEmpty()) {
            lblContaFiltroCard.setText("Todas as Contas");
        } else if (idsContasSelecionadas.size() == 1) {
            for (Conta c : contaDAO.listarTodas()) {
                if (c.getId() == contasParaFiltrar.get(0)) {
                    String tipo = (c.getTipo() != null && !c.getTipo().trim().isEmpty()) ? c.getTipo().trim() : "";
                    if (!tipo.isEmpty()) {
                        lblContaFiltroCard.setText("<html><div style='text-align:left;'>" + c.getNome() + "<br><span style='font-size:11px; color:#94A3B8;'>" + tipo + "</span></div></html>");
                    } else {
                        lblContaFiltroCard.setText(c.getNome());
                    }
                    break;
                }
            }
        } else {
            lblContaFiltroCard.setText(idsContasSelecionadas.size() + " Contas");
        }

        modeloContas.setRowCount(0);
        listaLancamentos.clear();

        List<Lancamento> lancamentosMes = lancamentoDAO.listarPorMesAnoConta(mesAnoStr, contasParaFiltrar);
        double rec = 0.0;
        double desp = 0.0;
        for (Lancamento l : lancamentosMes) {
            if ("RECEITA".equalsIgnoreCase(l.getTipo())) rec += l.getValor();
            else if ("DESPESA".equalsIgnoreCase(l.getTipo())) desp += l.getValor();
        }

        double saldoInicialBase = contaDAO.getSaldoInicialTotal(contasParaFiltrar);
        double movimentacaoAnterior = lancamentoDAO.somarAcumuladoAteMes(mes, ano, contasParaFiltrar);
        double saldoTotal = saldoInicialBase + movimentacaoAnterior + (rec - desp);

        lblRecContaVal.setText(formatarMoeda(rec));
        lblDespContaVal.setText(formatarMoeda(desp));
        lblSaldoContaVal.setText(formatarMoeda(saldoTotal));

        for (Lancamento l : lancamentosMes) {
            listaLancamentos.add(l);
            modeloContas.addRow(new Object[]{l.getData(), l.getDescricao(), l.getNomeConta(), l.getNomeCategoria(), l.getTipo(), formatarMoeda(l.getValor())});
        }

        lblCountContas.setText(listaLancamentos.size() + " registros");

        Map<String, Double> despesasPorCategoria = lancamentoDAO.obterTotaisPorCategoria(mesAnoStr, contasParaFiltrar);
        atualizarGraficoPorCategoria(graficoContas, painelLegendaContas, lblCentroTotalContas, despesasPorCategoria);

        List<Integer> cartoesParaFiltrar = new ArrayList<>(idsCartoesSelecionados);
        if (cartoesParaFiltrar.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) cartoesParaFiltrar.add(c.getId());
        }

        modeloCartoes.setRowCount(0);
        listaFaturas.clear();

        double faturaAberta = 0.0;
        double faturaPaga = 0.0;

        boolean mostraAberta = statusSelecionados.isEmpty() || statusSelecionados.contains("ABERTA");
        boolean mostraPaga = statusSelecionados.isEmpty() || statusSelecionados.contains("PAGA");

        if (mostraAberta) faturaAberta = faturaDAO.somarFaturaAberta(mes, ano, cartoesParaFiltrar);
        if (mostraPaga) faturaPaga = faturaDAO.somarFaturaPaga(mes, ano, cartoesParaFiltrar);

        double limiteTotal = 0;
        if (idsCartoesSelecionados.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) limiteTotal += c.getLimiteTotal();
        } else {
            for (Cartao c : cartaoDAO.listarTodos()) {
                if (idsCartoesSelecionados.contains(c.getId())) limiteTotal += c.getLimiteTotal();
            }
        }

        lblFaturaVal.setText(formatarMoeda(faturaAberta));
        lblComprasCartaoVal.setText(formatarMoeda(faturaPaga));

        double limiteUsadoTotal = 0;
        if (idsCartoesSelecionados.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) limiteUsadoTotal += faturaDAO.somarFaturaTotalCartao(c.getId());
        } else {
            for (Cartao c : cartaoDAO.listarTodos()) {
                if (idsCartoesSelecionados.contains(c.getId())) limiteUsadoTotal += faturaDAO.somarFaturaTotalCartao(c.getId());
            }
        }

        double limiteDisponivel = limiteTotal - limiteUsadoTotal;
        lblLimiteVal.setText(formatarMoeda(limiteDisponivel));

        for (FaturaCartao f : faturaDAO.listarPorMesAnoCartao(mes, ano, cartoesParaFiltrar)) {
            if (!statusSelecionados.isEmpty() && !statusSelecionados.contains(f.getStatus())) continue;

            listaFaturas.add(f);

            String nomeContaPagadora = "Não definida";
            Cartao cartaoDaFatura = cartaoDAO.buscarPorId(f.getCartaoId());
            if (cartaoDaFatura != null && cartaoDaFatura.getContaId() > 0) {
                for (Conta c : contaDAO.listarTodas()) {
                    if (c.getId() == cartaoDaFatura.getContaId()) {
                        nomeContaPagadora = c.getNome();
                        break;
                    }
                }
            }

            modeloCartoes.addRow(new Object[]{f.getDataCompra(), f.getDescricao(), f.getNomeCartao(), nomeContaPagadora, f.getStatus(), formatarMoeda(f.getValor())});
        }

        lblCountCartoes.setText(listaFaturas.size() + " registros");

        atualizarGraficoSimples(graficoCartoes, painelLegendaCartoes, lblCentroTotalCartoes, Math.max(0.0, limiteDisponivel), Math.max(0.0, faturaAberta));
    }

    // =========================================================================
    // GRÁFICOS
    // =========================================================================

    private static JFreeChart criarPieChart3DBase(DefaultPieDataset dataset) {
        JFreeChart chart = ChartFactory.createPieChart3D(null, dataset, false, true, false);
        chart.setBackgroundPaint(null);
        chart.setBorderVisible(false);
        chart.setPadding(org.jfree.chart.ui.RectangleInsets.ZERO_INSETS);

        PiePlot3D plot = (PiePlot3D) chart.getPlot();
        plot.setBackgroundPaint(null);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setStartAngle(290);
        plot.setDirection(Rotation.CLOCKWISE);
        plot.setForegroundAlpha(0.92f);
        plot.setDepthFactor(0.14);
        plot.setDarkerSides(true);
        plot.setCircular(false);
        plot.setInteriorGap(0.05);
        plot.setLabelGenerator(null);

        StandardPieToolTipGenerator tipGenerator = new StandardPieToolTipGenerator("{0}: {1} ({2})", MOEDA_BR, PCT_BR);
        plot.setToolTipGenerator(tipGenerator);

        return chart;
    }

    private static JPanel criarItemLegenda(Color cor, String textoEsquerda, String textoDireita) {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel painelEsq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelEsq.setOpaque(false);

        JPanel bolinha = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(cor);
                g2.fill(new Ellipse2D.Float(0, 0, 10, 10));
                g2.dispose();
            }
        };
        bolinha.setPreferredSize(new Dimension(10, 10));
        bolinha.setMinimumSize(new Dimension(10, 10));
        bolinha.setMaximumSize(new Dimension(10, 10));
        bolinha.setOpaque(false);
        painelEsq.add(bolinha);

        JLabel lblCat = new JLabel(textoEsquerda);
        lblCat.setForeground(textMuted);
        lblCat.setFont(new Font("Inter", Font.PLAIN, 12));
        painelEsq.add(lblCat);

        JLabel lblValor = new JLabel(textoDireita);
        lblValor.setForeground(textMain);
        lblValor.setFont(new Font("Inter", Font.BOLD, 12));

        linha.add(painelEsq, BorderLayout.WEST);
        linha.add(lblValor, BorderLayout.EAST);
        return linha;
    }

    private static void atualizarGraficoPorCategoria(ChartPanel painel, JPanel painelLegenda, JLabel lblCentro, Map<String, Double> dados) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        double totalDespesas = 0.0;

        if (dados == null || dados.isEmpty()) {
            dataset.setValue("Sem Despesas", 100);
        } else {
            for (Map.Entry<String, Double> entry : dados.entrySet()) {
                dataset.setValue(entry.getKey(), entry.getValue());
                totalDespesas += entry.getValue();
            }
        }

        lblCentro.setText(formatarMoeda(totalDespesas));

        JFreeChart chart = criarPieChart3DBase(dataset);
        PiePlot3D plot = (PiePlot3D) chart.getPlot();

        Color[] cores = {colorDanger, colorWarning, colorPrimary, new Color(139, 92, 246), new Color(236, 72, 153), new Color(14, 165, 233), colorSuccess, new Color(168, 85, 247)};

        painelLegenda.removeAll();

        if (dados == null || dados.isEmpty()) {
            plot.setSectionPaint("Sem Despesas", borderColor);
            JLabel lblVazio = new JLabel("Nenhuma despesa registrada no período");
            lblVazio.setForeground(textMuted);
            lblVazio.setFont(new Font("Inter", Font.PLAIN, 12));
            lblVazio.setAlignmentX(Component.CENTER_ALIGNMENT);
            painelLegenda.add(Box.createVerticalStrut(12));
            painelLegenda.add(lblVazio);
        } else {
            int i = 0;
            for (Map.Entry<String, Double> entry : dados.entrySet()) {
                String cat = entry.getKey();
                double valor = entry.getValue();
                Color cor = cores[i % cores.length];

                plot.setSectionPaint(cat, cor);

                double pct = totalDespesas > 0 ? (valor / totalDespesas) : 0.0;
                String textoCat = cat + " (" + PCT_BR.format(pct) + ")";
                painelLegenda.add(criarItemLegenda(cor, textoCat, formatarMoeda(valor)));
                i++;
            }
        }

        painel.setChart(chart);
        painel.revalidate(); painel.repaint();
        painelLegenda.revalidate(); painelLegenda.repaint();
    }

    private static void atualizarGraficoSimples(ChartPanel painel, JPanel painelLegenda, JLabel lblCentro, double limiteDisponivel, double faturaAberta) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        boolean semDados = (limiteDisponivel <= 0 && faturaAberta <= 0);

        if (semDados) {
            dataset.setValue("Sem Dados", 100);
        } else {
            if (faturaAberta > 0) dataset.setValue("Em Aberto", faturaAberta);
            if (limiteDisponivel > 0) dataset.setValue("Disponível", limiteDisponivel);
        }

        lblCentro.setText(formatarMoeda(faturaAberta));

        JFreeChart chart = criarPieChart3DBase(dataset);
        PiePlot3D plot = (PiePlot3D) chart.getPlot();

        painelLegenda.removeAll();

        if (semDados) {
            plot.setSectionPaint("Sem Dados", borderColor);
            JLabel lblVazio = new JLabel("Sem dados de limite ou fatura");
            lblVazio.setForeground(textMuted);
            lblVazio.setFont(new Font("Inter", Font.PLAIN, 12));
            lblVazio.setAlignmentX(Component.CENTER_ALIGNMENT);
            painelLegenda.add(Box.createVerticalStrut(12));
            painelLegenda.add(lblVazio);
        } else {
            if (faturaAberta > 0) {
                plot.setSectionPaint("Em Aberto", colorDanger);
                painelLegenda.add(criarItemLegenda(colorDanger, "Fatura em Aberto", formatarMoeda(faturaAberta)));
            }
            if (limiteDisponivel > 0) {
                plot.setSectionPaint("Disponível", colorSuccess);
                painelLegenda.add(criarItemLegenda(colorSuccess, "Limite Disponível", formatarMoeda(limiteDisponivel)));
            }
        }

        painel.setChart(chart);
        painel.revalidate(); painel.repaint();
        painelLegenda.revalidate(); painelLegenda.repaint();
    }

    // =========================================================================
    // AÇÕES
    // =========================================================================

    private static void acaoEditarLancamento() {
        int row = tabelaContas.getSelectedRow();
        if (row != -1) {
            TelaNovaTransacao t = new TelaNovaTransacao(janela, listaLancamentos.get(row));
            t.setVisible(true);
            for (Lancamento l : t.getLancamentosSalvos()) lancamentoDAO.atualizar(l);
            carregarDados();
        } else JOptionPane.showMessageDialog(janela, "Selecione um lançamento.");
    }

    private static void acaoExcluirLancamento() {
        int row = tabelaContas.getSelectedRow();
        if (row != -1) {
            Lancamento l = listaLancamentos.get(row);
            if (JOptionPane.showConfirmDialog(janela, "Excluir lançamento?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                lancamentoDAO.deletar(l.getId(), l.getContaId());
                carregarDados();
            }
        } else JOptionPane.showMessageDialog(janela, "Selecione um lançamento.");
    }

    private static void acaoEditarFatura() {
        int row = tabelaCartoes.getSelectedRow();
        if (row != -1) {
            TelaNovaTransacao t = new TelaNovaTransacao(janela, listaFaturas.get(row));
            t.setVisible(true);
            for (FaturaCartao f : t.getFaturasSalvas()) faturaDAO.atualizar(f);
            carregarDados();
        } else JOptionPane.showMessageDialog(janela, "Selecione uma fatura.");
    }

    private static void acaoExcluirFatura() {
        int row = tabelaCartoes.getSelectedRow();
        if (row != -1) {
            FaturaCartao f = listaFaturas.get(row);
            if (JOptionPane.showConfirmDialog(janela, "Excluir fatura?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                faturaDAO.deletar(f.getId());
                carregarDados();
            }
        } else JOptionPane.showMessageDialog(janela, "Selecione uma fatura.");
    }

    private static void acaoPagarFatura() {
        int row = tabelaCartoes.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(janela, "Selecione uma fatura na tabela para realizar o pagamento.");
            return;
        }

        FaturaCartao f = listaFaturas.get(row);
        if ("PAGA".equalsIgnoreCase(f.getStatus())) {
            JOptionPane.showMessageDialog(janela, "Esta fatura já está paga!");
            return;
        }

        Cartao cartao = cartaoDAO.buscarPorId(f.getCartaoId());

        JPanel painelPagamento = new JPanel(new GridLayout(5, 2, 5, 8));
        painelPagamento.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        painelPagamento.add(new JLabel("Fatura:"));
        JLabel lblValor = new JLabel(formatarMoeda(f.getValor()));
        lblValor.setForeground(colorDanger);
        lblValor.setFont(new Font("Arial", Font.BOLD, 14));
        painelPagamento.add(lblValor);

        painelPagamento.add(new JLabel("Cartão:"));
        JLabel lblCartao = new JLabel(f.getNomeCartao());
        lblCartao.setFont(new Font("Arial", Font.BOLD, 12));
        painelPagamento.add(lblCartao);

        painelPagamento.add(new JLabel("Debitar da conta:"));
        JComboBox<Conta> cbContaDebito = new JComboBox<>();
        List<Conta> contas = contaDAO.listarTodas();
        for (Conta c : contas) cbContaDebito.addItem(c);

        if (cartao != null && cartao.getContaId() > 0) {
            for (int i = 0; i < cbContaDebito.getItemCount(); i++) {
                if (cbContaDebito.getItemAt(i).getId() == cartao.getContaId()) {
                    cbContaDebito.setSelectedIndex(i);
                    break;
                }
            }
        }
        painelPagamento.add(cbContaDebito);

        painelPagamento.add(new JLabel("Data do Pagamento:"));
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDate(new java.util.Date());
        dateChooser.setDateFormatString("dd/MM/yyyy");

        Consumer<JDateChooser> estilizar = (dc) -> {
            JTextField editor = (JTextField) dc.getDateEditor().getUiComponent();
            editor.setForeground(Color.WHITE);
            editor.setBackground(bgSurface);
            editor.setCaretColor(Color.WHITE);
            editor.setSelectionColor(colorPrimary);
            editor.setSelectedTextColor(Color.WHITE);
            dc.getCalendarButton().setBackground(bgSurface);
            dc.getCalendarButton().setForeground(Color.WHITE);
        };

        estilizar.accept(dateChooser);
        dateChooser.addPropertyChangeListener("date", evt -> estilizar.accept(dateChooser));

        painelPagamento.add(dateChooser);

        painelPagamento.add(new JLabel(""));
        JLabel lblAviso = new JLabel("Escolha a conta e a data do débito");
        lblAviso.setFont(new Font("Arial", Font.ITALIC, 10));
        lblAviso.setForeground(Color.GRAY);
        painelPagamento.add(lblAviso);

        int opcao = JOptionPane.showConfirmDialog(janela, painelPagamento,
            "Confirmar Pagamento de Fatura", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opcao != JOptionPane.OK_OPTION) return;

        Conta contaEscolhida = (Conta) cbContaDebito.getSelectedItem();
        if (contaEscolhida == null) {
            JOptionPane.showMessageDialog(janela, "Selecione uma conta para debitar!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (dateChooser.getDate() == null) {
            JOptionPane.showMessageDialog(janela, "Selecione uma data válida!", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        String dataPagamento = sdf.format(dateChooser.getDate());

        boolean sucesso = faturaDAO.pagarFatura(f.getId(), contaEscolhida.getId(), dataPagamento);
        if (sucesso) {
            JOptionPane.showMessageDialog(janela,
                "Fatura paga com sucesso!\n\n" +
                "Valor: " + formatarMoeda(f.getValor()) + "\n" +
                "Conta debitada: " + contaEscolhida.getNome() + "\n" +
                "Data do débito: " + dataPagamento);

            try {
                LocalDate data = LocalDate.parse(dataPagamento, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                cbMes.setSelectedIndex(data.getMonthValue() - 1);
                cbAno.setSelectedItem(String.valueOf(data.getYear()));
            } catch (Exception ex) { }

            carregarDados();
        } else {
            JOptionPane.showMessageDialog(janela, "Erro ao pagar fatura. Verifique o console.");
        }
    }
}