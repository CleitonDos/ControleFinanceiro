package controlefinanceiro;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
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
 *
 * <p>Esta classe é o coração do sistema. Ela é responsável por:</p>
 * <ul>
 *   <li>Exibir o dashboard com os cards de KPI (Saldo, Receitas, Despesas);</li>
 *   <li>Listar os lançamentos de contas e as faturas de cartão em tabelas;</li>
 *   <li>Renderizar os gráficos 3D de despesas por categoria e resumo de fatura;</li>
 *   <li>Aplicar filtros de múltipla seleção (contas, cartões e status de fatura);</li>
 *   <li>Gerenciar a navegação para as telas de cadastro e edição.</li>
 * </ul>
 *
 * <p>O sistema utiliza o tema escuro do FlatLaf e um layout baseado em
 * {@link GridBagLayout} para manter os cards, tabelas e gráficos sempre alinhados.</p>
 *
 * @author Seu Nome
 * @version 1.0
 */
public class Principal {

    // =========================================================================
    // PALETA DE CORES GLOBAL DO TEMA ESCURO
    // =========================================================================

    /** Cor de fundo geral da janela (preto azulado). */
    static Color bgBody = new Color(11, 17, 32);

    /** Cor de fundo de cards, tabelas e painéis elevados. */
    static Color bgSurface = new Color(30, 41, 59);

    /** Cor de fundo de inputs e cabeçalhos de tabela. */
    static Color bgInput = new Color(15, 23, 42);

    /** Cor de bordas sutis para separar elementos. */
    static Color borderColor = new Color(51, 65, 85);

    /** Cor principal dos textos (quase branco). */
    static Color textMain = new Color(248, 250, 252);

    /** Cor secundária para textos menos importantes (cinza claro). */
    static Color textMuted = new Color(148, 163, 184);

    /** Azul primário (botões, destaques, saldo). */
    static Color colorPrimary = new Color(59, 130, 246);

    /** Verde de sucesso (receitas, valores positivos). */
    static Color colorSuccess = new Color(16, 185, 129);

    /** Vermelho de perigo (despesas, valores negativos). */
    static Color colorDanger = new Color(239, 68, 68);

    /** Laranja de alerta (fatura paga, informações extras). */
    static Color colorWarning = new Color(245, 158, 11);

    /** Cor de destaque da aba selecionada. */
    static Color colorTabSelected = new Color(59, 130, 246);

    // =========================================================================
    // FORMATADORES DE MOEDA E PORCENTAGEM (LOCALIZADOS PARA PT-BR)
    // =========================================================================

    /** Locale brasileiro para formatar valores monetários corretamente. */
    static final Locale LOCALE_PT_BR = new Locale("pt", "BR");

    /** Formatador de moeda no padrão R$ 1.234,56. */
    static final NumberFormat MOEDA_BR = NumberFormat.getCurrencyInstance(LOCALE_PT_BR);

    /** Formatador de porcentagem no padrão 50%. */
    static final NumberFormat PCT_BR = NumberFormat.getPercentInstance(LOCALE_PT_BR);

    // =========================================================================
    // COMPONENTES PRINCIPAIS E DAOs
    // =========================================================================

    /** Janela principal do sistema. */
    static JFrame janela;

    /** DAO responsável pelos lançamentos de contas. */
    static LancamentoDAO lancamentoDAO = new LancamentoDAO();

    /** DAO responsável pelas faturas de cartão. */
    static FaturaCartaoDAO faturaDAO = new FaturaCartaoDAO();

    /** DAO responsável pelas contas. */
    static ContaDAO contaDAO = new ContaDAO();

    /** DAO responsável pelos cartões de crédito. */
    static CartaoDAO cartaoDAO = new CartaoDAO();

    // =========================================================================
    // FILTROS DE MÚLTIPLA SELEÇÃO
    // =========================================================================

    /** Combo de seleção do mês (Janeiro a Dezembro). */
    static JComboBox<String> cbMes;

    /** Combo de seleção do ano (ano atual até +9 anos). */
    static JComboBox<String> cbAno;

    /** Botão que abre o popup de filtro por múltiplas contas. */
    static JButton btnFiltroConta;

    /** Botão que abre o popup de filtro por múltiplos cartões. */
    static JButton btnFiltroCartao;

    /** Botão que abre o popup de filtro por status (Aberta/Paga). */
    static JButton btnFiltroStatus;

    /** IDs das contas atualmente selecionadas no filtro. */
    static Set<Integer> idsContasSelecionadas = new HashSet<>();

    /** IDs dos cartões atualmente selecionados no filtro. */
    static Set<Integer> idsCartoesSelecionados = new HashSet<>();

    /** Status de faturas selecionados (ABERTA e/ou PAGA). */
    static Set<String> statusSelecionados = new HashSet<>();

    /** Flag de controle para evitar recarregamentos desnecessários. */
    static boolean atualizandoCombos = false;

    // =========================================================================
    // LABELS DINÂMICOS (cards de KPI)
    // =========================================================================

    /** Label do valor total do saldo. */
    static JLabel lblSaldoContaVal = new JLabel("R$ 0,00");

    /** Label do total de receitas. */
    static JLabel lblRecContaVal = new JLabel("R$ 0,00");

    /** Label do total de despesas. */
    static JLabel lblDespContaVal = new JLabel("R$ 0,00");

    /** Label que exibe o nome da conta filtrada no card de saldo. */
    static JLabel lblContaFiltroCard = new JLabel("Todas as Contas");

    /** Label da fatura em aberto. */
    static JLabel lblFaturaVal = new JLabel("R$ 0,00");

    /** Label do limite disponível. */
    static JLabel lblLimiteVal = new JLabel("R$ 0,00");

    /** Label da fatura paga. */
    static JLabel lblComprasCartaoVal = new JLabel("R$ 0,00");

    // =========================================================================
    // LABELS DE CONTAGEM DE REGISTROS
    // =========================================================================

    /** Badge que mostra a quantidade de lançamentos na tabela. */
    static JLabel lblCountContas = new JLabel("0 registros");

    /** Badge que mostra a quantidade de faturas na tabela. */
    static JLabel lblCountCartoes = new JLabel("0 registros");

    // =========================================================================
    // TABELAS E MODELOS
    // =========================================================================

    /** Tabela visual de lançamentos. */
    static JTable tabelaContas;

    /** Modelo de dados da tabela de lançamentos. */
    static DefaultTableModel modeloContas;

    /** Lista em memória dos lançamentos exibidos (para edição/exclusão). */
    static List<Lancamento> listaLancamentos = new ArrayList<>();

    /** Tabela visual de faturas. */
    static JTable tabelaCartoes;

    /** Modelo de dados da tabela de faturas. */
    static DefaultTableModel modeloCartoes;

    /** Lista em memória das faturas exibidas (para edição/exclusão). */
    static List<FaturaCartao> listaFaturas = new ArrayList<>();

    // =========================================================================
    // GRÁFICOS (JFreeChart)
    // =========================================================================

    /** Painel do gráfico de despesas por categoria. */
    static ChartPanel graficoContas;

    /** Label central com o total de despesas dentro do gráfico. */
    static JLabel lblCentroTotalContas;

    /** Painel da legenda personalizada abaixo do gráfico de contas. */
    static JPanel painelLegendaContas;

    /** Painel do gráfico de resumo de fatura. */
    static ChartPanel graficoCartoes;

    /** Label central com o total da fatura dentro do gráfico. */
    static JLabel lblCentroTotalCartoes;

    /** Painel da legenda personalizada abaixo do gráfico de cartões. */
    static JPanel painelLegendaCartoes;

    // =========================================================================
    // CONSTANTES DE LAYOUT
    // =========================================================================

    /** Margem esquerda padrão da janela. */
    static final int MARGEM_ESQ = 20;

    /** Margem direita padrão da janela. */
    static final int MARGEM_DIR = 20;

    /** Margem superior padrão da janela. */
    static final int MARGEM_TOPO = 14;

    /** Margem inferior padrão da janela. */
    static final int MARGEM_BAIXO = 20;

    /** Altura fixa dos cards de KPI (para não variar com o texto). */
    static final int ALTURA_CARD = 96;

    /**
     * Ponto de entrada da aplicação.
     *
     * <p>Configura o tema escuro do FlatLaf, cria a janela principal e monta
     * todo o layout do dashboard, incluindo cabeçalho, abas, cards, tabelas
     * e gráficos.</p>
     *
     * @param args argumentos de linha de comando (não utilizados)
     */
    public static void main(String[] args) {
        // Cria as tabelas do banco de dados se ainda não existirem
        controlefinanceiro.util.ConexaoDB.criarTabela();

        // Aplica o tema escuro do FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        // Customiza as cores das abas (JTabbedPane) para combinar com o tema
        UIManager.put("TabbedPane.selectedBackground", bgBody);
        UIManager.put("TabbedPane.background", bgBody);
        UIManager.put("TabbedPane.contentAreaColor", bgBody);
        UIManager.put("TabbedPane.tabAreaBackground", bgBody);
        UIManager.put("TabbedPane.underlineColor", colorTabSelected);
        UIManager.put("TabbedPane.hoverColor", bgSurface);
        UIManager.put("TabbedPane.focusColor", new Color(0, 0, 0, 0));

        // Configuração da janela principal
        janela = new JFrame("Controle Financeiro");
        janela.setSize(1240, 820);
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setLocationRelativeTo(null);

        JPanel painelPrincipal = new JPanel(new BorderLayout());
        painelPrincipal.setBackground(bgBody);

        // ================= MONTAGEM DO CABEÇALHO =================
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(bgBody);
        header.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, MARGEM_ESQ, MARGEM_TOPO, MARGEM_DIR));

        // ----- Lado esquerdo: logo + seletor de período -----
        JPanel headerLeft = new JPanel();
        headerLeft.setLayout(new BoxLayout(headerLeft, BoxLayout.X_AXIS));
        headerLeft.setOpaque(false);

        JLabel logo = new JLabel("Controle Financeiro");
        logo.setFont(new Font("Inter", Font.BOLD, 20));
        logo.setForeground(colorSuccess);
        headerLeft.add(logo);
        headerLeft.add(Box.createHorizontalStrut(24)); // Espaço fixo entre logo e período

        JPanel periodSelector = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        periodSelector.setOpaque(false);
        JLabel lblPeriodo = new JLabel("Período:");
        lblPeriodo.setFont(new Font("Inter", Font.PLAIN, 13));
        lblPeriodo.setForeground(textMuted);

        // Preenche o combo de meses
        String[] meses = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        };
        cbMes = estilizarCombo(new JComboBox<>(meses));

        // Preenche o combo de anos (ano atual + 9 anos)
        int anoAtual = LocalDate.now().getYear();
        String[] anos = new String[10];
        for (int i = 0; i < 10; i++) {
            anos[i] = String.valueOf(anoAtual + i);
        }
        cbAno = estilizarCombo(new JComboBox<>(anos));

        // Seleciona o mês e ano atuais por padrão
        cbMes.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cbAno.setSelectedItem(String.valueOf(anoAtual));

        // Recarrega os dados sempre que o mês ou ano mudar
        cbMes.addActionListener(e -> carregarDados());
        cbAno.addActionListener(e -> carregarDados());

        periodSelector.add(lblPeriodo);
        periodSelector.add(cbMes);
        periodSelector.add(cbAno);
        headerLeft.add(periodSelector);

        header.add(headerLeft, BorderLayout.WEST);

        // ----- Lado direito: botões de ação -----
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerRight.setOpaque(false);

        JButton btnContas = criarBotaoOutline("Gerenciar Contas");
        btnContas.addActionListener(e -> {
            new TelaGerenciarContas(janela).setVisible(true);
            atualizarCombosFiltro();
            carregarDados();
        });

        JButton btnCartoes = criarBotaoOutline("Gerenciar Compromissos");
        btnCartoes.addActionListener(e -> {
            new TelaGerenciarCartoes(janela).setVisible(true);
            atualizarCombosFiltro();
            carregarDados();
        });

        JButton btnTransferencia = criarBotaoOutline("Transferência");
        btnTransferencia.setForeground(colorPrimary);
        btnTransferencia.addActionListener(e -> {
            TelaTransferencia tela = new TelaTransferencia(janela);
            tela.setVisible(true);
            if (tela.isSucesso()) {
                carregarDados();
            }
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
            for (Lancamento l : tela.getLancamentosSalvos()) {
                lancamentoDAO.inserir(l);
            }
            for (FaturaCartao f : tela.getFaturasSalvas()) {
                faturaDAO.inserir(f);
            }
            carregarDados();
        });

        headerRight.add(btnContas);
        headerRight.add(btnCartoes);
        headerRight.add(btnTransferencia);
        headerRight.add(btnNova);
        header.add(headerRight, BorderLayout.EAST);

        // Container do cabeçalho com linha separadora inferior
        JPanel headerContainer = new JPanel(new BorderLayout());
        headerContainer.setBackground(bgBody);
        headerContainer.add(header, BorderLayout.CENTER);
        JPanel linhaSep = new JPanel();
        linhaSep.setPreferredSize(new Dimension(0, 1));
        linhaSep.setBackground(borderColor);
        headerContainer.add(linhaSep, BorderLayout.SOUTH);

        painelPrincipal.add(headerContainer, BorderLayout.NORTH);

        // ================= MONTAGEM DAS ABAS =================
        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("Inter", Font.PLAIN, 14));
        abas.setOpaque(false);
        abas.setBackground(bgBody);
        abas.putClientProperty("JTabbedPane.tabType", "underlined");
        abas.setBorder(BorderFactory.createEmptyBorder(12, MARGEM_ESQ, 0, MARGEM_DIR));

        // Labels customizadas para cada aba (para controlar cor e negrito)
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

        // Monta as abas usando as labels customizadas
        abas.addTab(null, null, criarAbaContas(), null);
        abas.setTabComponentAt(0, lblAbaContas);

        abas.addTab(null, null, criarAbaCartoes(), null);
        abas.setTabComponentAt(1, lblAbaCartoes);

        // Listener que atualiza o estilo da aba selecionada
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

        // Estado inicial: primeira aba selecionada
        lblAbaContas.setForeground(textMain);
        lblAbaContas.setFont(new Font("Inter", Font.BOLD, 14));

        painelPrincipal.add(abas, BorderLayout.CENTER);
        janela.add(painelPrincipal);

        // Carrega os filtros e os dados iniciais
        atualizarCombosFiltro();
        carregarDados();
        janela.setVisible(true);
    }

    // =========================================================================
    // MÉTODOS UTILITÁRIOS DE UI
    // =========================================================================

    /**
     * Aplica o estilo padrão do sistema a um {@link JComboBox}.
     *
     * @param combo o combo a ser estilizado
     * @param <T>   o tipo dos itens do combo
     * @return o próprio combo (para encadeamento)
     */
    private static <T> JComboBox<T> estilizarCombo(JComboBox<T> combo) {
        combo.setBackground(bgSurface);
        combo.setForeground(textMain);
        combo.setFont(new Font("Inter", Font.PLAIN, 13));
        combo.setBorder(BorderFactory.createLineBorder(borderColor, 1));
        return combo;
    }

    /**
     * Formata um valor numérico como moeda brasileira (R$).
     *
     * @param valor o valor a ser formatado
     * @return string formatada no padrão R$ 1.234,56
     */
    private static String formatarMoeda(double valor) {
        return MOEDA_BR.format(valor);
    }

    /**
     * Cria um botão com estilo "outline" (fundo transparente e borda cinza).
     *
     * @param texto texto exibido no botão
     * @return botão estilizado
     */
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
    // FILTROS DE MÚLTIPLA SELEÇÃO (Contas, Cartões e Status)
    // =========================================================================

    /**
     * Cria um botão que abre um menu popup com checkboxes para seleção múltipla.
     *
     * <p>O botão mostra o texto padrão quando nenhum item está selecionado,
     * e "X selecionado(s)" quando há itens marcados.</p>
     *
     * @param textoPadrao texto exibido quando nenhum item está selecionado
     * @param itens       lista de objetos (Conta ou Cartao) que serão exibidos
     * @param selecionados conjunto de IDs já selecionados (mantido em memória)
     * @param onChange    callback executado sempre que a seleção mudar
     * @return botão configurado
     */
    private static JButton criarBotaoFiltroMultiplo(String textoPadrao, List<?> itens, Set<Integer> selecionados, Consumer<Set<Integer>> onChange) {
        JButton btn = criarBotaoOutline(textoPadrao);
        btn.setPreferredSize(new Dimension(170, 30));

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(bgSurface);

        // Item "Todos" — limpa a seleção
        JCheckBoxMenuItem itemTodos = new JCheckBoxMenuItem("Todos");
        itemTodos.setBackground(bgSurface);
        itemTodos.setForeground(textMain);
        itemTodos.setSelected(selecionados.isEmpty());
        itemTodos.addActionListener(e -> {
            selecionados.clear();
            popup.setVisible(false);
            atualizarTextoBotaoFiltro(btn, textoPadrao, selecionados);
            onChange.accept(selecionados);
        });
        popup.add(itemTodos);
        popup.addSeparator();

        // Um checkbox para cada item (conta ou cartão)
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
            JCheckBoxMenuItem cbItem = new JCheckBoxMenuItem(nome);
            cbItem.setBackground(bgSurface);
            cbItem.setForeground(textMain);
            cbItem.setSelected(selecionados.contains(id));

            cbItem.addActionListener(e -> {
                if (cbItem.isSelected()) {
                    selecionados.add(finalId);
                } else {
                    selecionados.remove(finalId);
                }
                atualizarTextoBotaoFiltro(btn, textoPadrao, selecionados);
                onChange.accept(selecionados);
            });
            popup.add(cbItem);
        }

        btn.addActionListener(e -> popup.show(btn, 0, btn.getHeight()));
        return btn;
    }

    /**
     * Atualiza o texto de um botão de filtro múltiplo com base na seleção atual.
     *
     * @param btn         botão a ser atualizado
     * @param textoPadrao texto exibido quando nenhum item está selecionado
     * @param selecionados conjunto de itens selecionados
     */
    private static void atualizarTextoBotaoFiltro(JButton btn, String textoPadrao, Set<Integer> selecionados) {
        if (selecionados.isEmpty()) {
            btn.setText(textoPadrao);
        } else {
            btn.setText(selecionados.size() + " selecionado(s)");
        }
    }

    /**
     * Cria o botão de filtro por status de fatura (Aberta / Paga).
     *
     * @return botão configurado
     */
    private static JButton criarBotaoFiltroStatus() {
        JButton btn = criarBotaoOutline("Todos os Status");
        btn.setPreferredSize(new Dimension(130, 30));

        JPopupMenu popup = new JPopupMenu();
        popup.setBackground(bgSurface);

        // Opção "Todos"
        JCheckBoxMenuItem itemTodos = new JCheckBoxMenuItem("Todos");
        itemTodos.setBackground(bgSurface);
        itemTodos.setForeground(textMain);
        itemTodos.setSelected(statusSelecionados.isEmpty());
        itemTodos.addActionListener(e -> {
            statusSelecionados.clear();
            popup.setVisible(false);
            atualizarTextoBotaoStatus(btn);
            carregarDados();
        });
        popup.add(itemTodos);
        popup.addSeparator();

        // Opções "Aberta" e "Paga"
        String[] statusList = {"ABERTA", "PAGA"};
        for (String s : statusList) {
            JCheckBoxMenuItem cbItem = new JCheckBoxMenuItem(s.equals("ABERTA") ? "Aberta" : "Paga");
            cbItem.setBackground(bgSurface);
            cbItem.setForeground(textMain);
            cbItem.setSelected(statusSelecionados.contains(s));

            cbItem.addActionListener(e -> {
                if (cbItem.isSelected()) {
                    statusSelecionados.add(s);
                } else {
                    statusSelecionados.remove(s);
                }
                atualizarTextoBotaoStatus(btn);
                carregarDados();
            });
            popup.add(cbItem);
        }

        btn.addActionListener(e -> popup.show(btn, 0, btn.getHeight()));
        return btn;
    }

    /**
     * Atualiza o texto do botão de filtro de status.
     *
     * @param btn o botão a ser atualizado
     */
    private static void atualizarTextoBotaoStatus(JButton btn) {
        if (statusSelecionados.isEmpty()) {
            btn.setText("Todos os Status");
        } else {
            btn.setText(statusSelecionados.size() + " selecionado(s)");
        }
    }

    /**
     * Atualiza os filtros de contas e cartões após alteração nas listas de
     * contas ou cartões (por exemplo, após o usuário criar ou excluir um).
     */
    private static void atualizarCombosFiltro() {
        atualizandoCombos = true;

        // Recria o botão de filtro de contas
        List<Conta> contas = contaDAO.listarTodas();
        if (btnFiltroConta != null) {
            btnFiltroConta = criarBotaoFiltroMultiplo("Todas as Contas", contas, idsContasSelecionadas, (sel) -> {
                if (!atualizandoCombos) carregarDados();
            });
            Container parent = btnFiltroConta.getParent();
            if (parent != null) {
                parent.removeAll();
                parent.add(btnFiltroConta);
                parent.revalidate();
                parent.repaint();
            }
        }

        // Recria o botão de filtro de cartões
        List<Cartao> cartoes = cartaoDAO.listarTodos();
        if (btnFiltroCartao != null) {
            btnFiltroCartao = criarBotaoFiltroMultiplo("Todos os Cartões", cartoes, idsCartoesSelecionados, (sel) -> {
                if (!atualizandoCombos) carregarDados();
            });
            Container parent = btnFiltroCartao.getParent();
            if (parent != null) {
                parent.removeAll();
                parent.add(btnFiltroCartao);
                parent.revalidate();
                parent.repaint();
            }
        }

        atualizandoCombos = false;
    }

    // =========================================================================
    // CRIAÇÃO DAS ABAS
    // =========================================================================

    /**
     * Cria a aba "Contas e Dinheiro".
     *
     * <p>Layout:</p>
     * <pre>
     * +-------------+-------------+-------------+
     * | Saldo Geral | Receitas    | Despesas    |   (linha 0: cards de KPI)
     * +-------------+-------------+-------------+
     * | Lançamentos Recentes        | Despesas  |   (linha 1: tabela + gráfico)
     * | (tabela)                    | por Cat.  |
     * +-----------------------------+-----------+
     * </pre>
     *
     * @return painel completo da aba
     */
    private static JPanel criarAbaContas() {
        JPanel painelAba = new JPanel(new GridBagLayout());
        painelAba.setBackground(bgBody);
        painelAba.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, 0, MARGEM_BAIXO, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        // --- LINHA 0: Cards de KPI ---

        // Card 1: Saldo Geral (ocupa 33% da largura)
        JPanel cardSaldo = criarCardKPI("Saldo Geral (Contas)", lblSaldoContaVal, colorPrimary, lblContaFiltroCard);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.33; gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 18, 10);
        painelAba.add(cardSaldo, gbc);

        // Card 2: Receitas (33%)
        JPanel cardRec = criarCardKPI("Receitas no Mês", lblRecContaVal, colorSuccess);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 5, 18, 10);
        painelAba.add(cardRec, gbc);

        // Card 3: Despesas (34%)
        JPanel cardDesp = criarCardKPI("Despesas no Mês", lblDespContaVal, colorDanger);
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.34;
        gbc.insets = new Insets(0, 5, 18, 0);
        painelAba.add(cardDesp, gbc);

        // --- LINHA 1: Tabela de Lançamentos ---
        JPanel cardTabela = criarCardPrototipo();
        cardTabela.setLayout(new BorderLayout(0, 0));

        // Cabeçalho da tabela: título + contador + filtro + botões de ação
        JPanel headerTabela = new JPanel(new BorderLayout());
        headerTabela.setBackground(bgInput);
        headerTabela.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        // Título "Lançamentos Recentes" + badge de contagem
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

        // Filtro de contas + botões Editar e Excluir
        JPanel painelDireitaHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelDireitaHeader.setOpaque(false);

        btnFiltroConta = criarBotaoFiltroMultiplo("Todas as Contas", contaDAO.listarTodas(), idsContasSelecionadas, (sel) -> {
            if (!atualizandoCombos) carregarDados();
        });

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

        // Modelo e tabela de lançamentos
        modeloContas = new DefaultTableModel(new String[]{"Data", "Descrição", "Conta", "Categoria", "Tipo", "Valor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaContas = criarTabelaPadrao(modeloContas);
        JScrollPane scrollContas = new JScrollPane(tabelaContas);
        scrollContas.setBorder(null);
        scrollContas.getViewport().setBackground(bgSurface);
        cardTabela.add(scrollContas, BorderLayout.CENTER);

        // Posiciona a tabela na linha 1, ocupando 66% da largura
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2; gbc.weightx = 0.66; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        painelAba.add(cardTabela, gbc);

        // --- LINHA 1 (lado direito): Gráfico de despesas ---
        graficoContas = criarChartPanel();
        lblCentroTotalContas = new JLabel("R$ 0,00");
        painelLegendaContas = criarPainelLegenda();

        JPanel cardGrafico = criarCardGrafico(
            "Despesas por Categoria",
            "Total Despesas:",
            graficoContas,
            lblCentroTotalContas,
            painelLegendaContas
        );

        gbc.gridx = 2; gbc.gridy = 1;
        gbc.gridwidth = 1; gbc.weightx = 0.34; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 10, 0, 0);
        painelAba.add(cardGrafico, gbc);

        return painelAba;
    }

    /**
     * Cria a aba "Compromissos" (faturas de cartão de crédito).
     *
     * <p>Layout semelhante ao da aba de contas, mas com:</p>
     * <ul>
     *   <li>Cards: Fatura em Aberto, Limite Disponível e Fatura Paga;</li>
     *   <li>Tabela com coluna extra "Conta Pagadora" e filtro de status;</li>
     *   <li>Gráfico de resumo (Disponível x Em Aberto).</li>
     * </ul>
     *
     * @return painel completo da aba
     */
    private static JPanel criarAbaCartoes() {
        JPanel painelAba = new JPanel(new GridBagLayout());
        painelAba.setBackground(bgBody);
        painelAba.setBorder(BorderFactory.createEmptyBorder(MARGEM_TOPO, 0, MARGEM_BAIXO, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;

        // --- Cards de KPI ---
        JPanel cardFatura = criarCardKPI("Fatura em Aberto", lblFaturaVal, colorDanger);
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.33; gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 18, 10);
        painelAba.add(cardFatura, gbc);

        JPanel cardLimite = criarCardKPI("Limite Disponível", lblLimiteVal, colorSuccess);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.33;
        gbc.insets = new Insets(0, 5, 18, 10);
        painelAba.add(cardLimite, gbc);

        JPanel cardFaturaPaga = criarCardKPI("Fatura Paga", lblComprasCartaoVal, colorWarning);
        gbc.gridx = 2; gbc.gridy = 0;
        gbc.gridwidth = 1; gbc.weightx = 0.34;
        gbc.insets = new Insets(0, 5, 18, 0);
        painelAba.add(cardFaturaPaga, gbc);

        // --- Tabela de Faturas ---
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

        // Filtro por cartão + filtro por status + botões de ação
        btnFiltroCartao = criarBotaoFiltroMultiplo("Todos os Cartões", cartaoDAO.listarTodos(), idsCartoesSelecionados, (sel) -> {
            if (!atualizandoCombos) carregarDados();
        });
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

        // Modelo e tabela de faturas (note a coluna extra "Conta Pagadora")
        modeloCartoes = new DefaultTableModel(new String[]{"Data", "Descrição", "Cartão", "Conta Pagadora", "Status", "Valor"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabelaCartoes = criarTabelaPadrao(modeloCartoes);
        JScrollPane scrollCartoes = new JScrollPane(tabelaCartoes);
        scrollCartoes.setBorder(null);
        scrollCartoes.getViewport().setBackground(bgSurface);
        cardTabela.add(scrollCartoes, BorderLayout.CENTER);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2; gbc.weightx = 0.66; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 10);
        painelAba.add(cardTabela, gbc);

        // --- Gráfico de resumo de fatura ---
        graficoCartoes = criarChartPanel();
        lblCentroTotalCartoes = new JLabel("R$ 0,00");
        painelLegendaCartoes = criarPainelLegenda();

        JPanel cardGrafico = criarCardGrafico(
            "Resumo Visual",
            "Fatura em Aberto:",
            graficoCartoes,
            lblCentroTotalCartoes,
            painelLegendaCartoes
        );

        gbc.gridx = 2; gbc.gridy = 1;
        gbc.gridwidth = 1; gbc.weightx = 0.34; gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 10, 0, 0);
        painelAba.add(cardGrafico, gbc);

        return painelAba;
    }

    // =========================================================================
    // CRIAÇÃO DE COMPONENTES CUSTOMIZADOS (Cards, ChartPanel, etc.)
    // =========================================================================

    /**
     * Cria um painel {@link ChartPanel} já configurado para exibir os gráficos
     * do sistema (sem borda, transparente e com tooltips habilitados).
     *
     * @return painel de gráfico configurado
     */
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

    /**
     * Cria o painel vertical usado para exibir a legenda personalizada abaixo
     * dos gráficos.
     *
     * @return painel de legenda vazio
     */
    private static JPanel criarPainelLegenda() {
        JPanel legenda = new JPanel();
        legenda.setLayout(new BoxLayout(legenda, BoxLayout.Y_AXIS));
        legenda.setBackground(bgSurface);
        legenda.setBorder(BorderFactory.createEmptyBorder(6, 16, 12, 16));
        return legenda;
    }

    /**
     * Cria o card completo do gráfico, incluindo cabeçalho com título, a área
     * do gráfico em si, a barra com o total e a legenda personalizada.
     *
     * @param tituloCard     título exibido no cabeçalho do card
     * @param tituloTotal    rótulo do total exibido abaixo do gráfico
     * @param chartPanel     painel do gráfico a ser inserido
     * @param lblValorTotal  label dinâmica para o valor total
     * @param painelLegenda  painel da legenda personalizada
     * @return card do gráfico montado
     */
    private static JPanel criarCardGrafico(
            String tituloCard,
            String tituloTotal,
            ChartPanel chartPanel,
            JLabel lblValorTotal,
            JPanel painelLegenda
    ) {
        JPanel cardGrafico = criarCardPrototipo();
        cardGrafico.setLayout(new BorderLayout());

        // Cabeçalho do card (fundo mais escuro + borda inferior)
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

        // Área central: gráfico em cima + barra com o total embaixo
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

        // Legenda personalizada (com scroll caso haja muitas categorias)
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

    /**
     * Cria um painel genérico com bordas arredondadas usado como base para
     * cards, tabelas e gráficos.
     *
     * @return painel com cantos arredondados e fundo escuro
     */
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

    /**
     * Cria um card de KPI (Key Performance Indicator), com título, valor em
     * destaque e, opcionalmente, um texto extra à direita do valor.
     *
     * @param titulo       título do card (ex: "Saldo Geral")
     * @param lblValor     label que exibirá o valor principal
     * @param corDestaque  cor da barra lateral e do valor
     * @return card montado
     */
    private static JPanel criarCardKPI(String titulo, JLabel lblValor, Color corDestaque) {
        return criarCardKPI(titulo, lblValor, corDestaque, null);
    }

    /**
     * Sobrecarga que permite adicionar um label extra (ex: nome da conta
     * filtrada) ao lado direito do valor.
     *
     * @param titulo       título do card
     * @param lblValor     label do valor principal
     * @param corDestaque  cor de destaque do card
     * @param lblExtra     label extra (pode ser {@code null})
     * @return card montado
     */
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
                g2.fillRect(0, 0, 5, getHeight()); // Barra lateral colorida
                g2.setClip(oldClip);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(round);
                g2.dispose();
            }
        };

        // Tamanho FIXO para não variar com o conteúdo (evita "pular" no layout)
        card.setPreferredSize(new Dimension(0, ALTURA_CARD));
        card.setMinimumSize(new Dimension(0, ALTURA_CARD));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, ALTURA_CARD));

        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Título do card
        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Inter", Font.PLAIN, 13));
        lblTitulo.setForeground(textMuted);
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(14, 22, 0, 20);
        card.add(lblTitulo, gbc);

        // Painel base: valor à esquerda + label extra à direita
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

    // =========================================================================
    // TABELAS
    // =========================================================================

    /**
     * Cria uma {@link JTable} com o estilo padrão do sistema:
     * <ul>
     *   <li>Fundo escuro e texto claro;</li>
     *   <li>Sem grade visível entre células;</li>
     *   <li>Linhas inferiores sutis;</li>
     *   <li>Colunas com larguras específicas (ver bloco "LARGURA DAS COLUNAS");</li>
     *   <li>Renderer customizado para cores por tipo/status.</li>
     * </ul>
     *
     * @param modelo modelo de dados da tabela
     * @return tabela estilizada
     */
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

        // =====================================================================
        // LARGURA DAS COLUNAS
        // Verificamos se a tabela é a de cartões (que tem a coluna "Conta
        // Pagadora"). Se NÃO for, é a tabela de contas.
        // =====================================================================
        boolean isTabelaCartoes = "Conta Pagadora".equals(t.getColumnName(3));

        if (!isTabelaCartoes) {
            // Tabela de CONTAS
            // Colunas: Data | Descrição | Conta | Categoria | Tipo | Valor
            t.getColumnModel().getColumn(0).setPreferredWidth(100);   // Data
            t.getColumnModel().getColumn(0).setMaxWidth(100);        // Data não cresce

            t.getColumnModel().getColumn(1).setPreferredWidth(280);  // Descrição (larga)
            t.getColumnModel().getColumn(1).setMinWidth(200);        // Descrição mínimo

            t.getColumnModel().getColumn(2).setPreferredWidth(95);   // Conta
            t.getColumnModel().getColumn(3).setPreferredWidth(110);  // Categoria
            t.getColumnModel().getColumn(4).setPreferredWidth(95);   // Tipo
            t.getColumnModel().getColumn(5).setPreferredWidth(110);  // Valor
        } else {
            // Tabela de CARTÕES
            // Colunas: Data | Descrição | Cartão | Conta Pagadora | Status | Valor
            t.getColumnModel().getColumn(0).setPreferredWidth(100);   // Data
            t.getColumnModel().getColumn(0).setMaxWidth(100);        // Data não cresce

            t.getColumnModel().getColumn(1).setPreferredWidth(200);  // Descrição (larga)
            t.getColumnModel().getColumn(1).setMinWidth(150);        // Descrição mínimo

            t.getColumnModel().getColumn(2).setPreferredWidth(100);  // Cartão
            t.getColumnModel().getColumn(3).setPreferredWidth(120);  // Conta Pagadora
            t.getColumnModel().getColumn(4).setPreferredWidth(90);   // Status
            t.getColumnModel().getColumn(5).setPreferredWidth(110);  // Valor
        }
        // =====================================================================

        // Renderer customizado: aplica cores por tipo (Receita/Despesa) ou
        // status (Aberta/Paga), além de alinhamento por coluna.
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(51, 65, 85, 110)),
                    BorderFactory.createEmptyBorder(0, 16, 0, 16)
                ));

                // Cor de fundo quando a linha está selecionada
                if (isSelected) {
                    c.setBackground(new Color(51, 65, 85));
                    c.setForeground(textMain);
                } else {
                    c.setBackground(bgSurface);
                    c.setForeground(textMain);
                }

                // Estilo por coluna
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
                    // Coluna tipo (Receita/Despesa) ou status (Aberta/Paga) — usa badges HTML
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
                    // Coluna valor: colorida conforme o tipo/status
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
    // CARREGAMENTO DOS DADOS (Lógica Central)
    // =========================================================================

    /**
     * Carrega todos os dados da tela principal (lançamentos, faturas, totais
     * e gráficos), respeitando os filtros de mês/ano, contas, cartões e status
     * atualmente selecionados.
     *
     * <p>Este método é chamado sempre que qualquer filtro é alterado.</p>
     */
    public static void carregarDados() {
        // Obtém mês e ano selecionados
        int mes = cbMes.getSelectedIndex() + 1;
        int ano = Integer.parseInt(cbAno.getSelectedItem().toString());
        String mesAnoStr = String.format("%02d/%d", mes, ano);

        // =============== FILTRO DE CONTAS ===============
        // Se o usuário não selecionou nenhuma conta, usamos todas
        List<Integer> contasParaFiltrar = new ArrayList<>(idsContasSelecionadas);
        if (contasParaFiltrar.isEmpty()) {
            for (Conta c : contaDAO.listarTodas()) {
                contasParaFiltrar.add(c.getId());
            }
        }

        // Atualiza o label do card de saldo conforme a seleção
        if (idsContasSelecionadas.isEmpty()) {
            lblContaFiltroCard.setText("Todas as Contas");
        } else if (idsContasSelecionadas.size() == 1) {
            for (Conta c : contaDAO.listarTodas()) {
                if (c.getId() == contasParaFiltrar.get(0)) {
                    String tipo = (c.getTipo() != null && !c.getTipo().trim().isEmpty()) ? c.getTipo().trim() : "";
                    if (!tipo.isEmpty()) {
                        lblContaFiltroCard.setText(
                            "<html><div style='text-align:left;'>" +
                            c.getNome() +
                            "<br><span style='font-size:11px; color:#94A3B8;'>" + tipo + "</span>" +
                            "</div></html>"
                        );
                    } else {
                        lblContaFiltroCard.setText(c.getNome());
                    }
                    break;
                }
            }
        } else {
            lblContaFiltroCard.setText(idsContasSelecionadas.size() + " Contas");
        }

        // Limpa tabela e lista antes de repopular
        modeloContas.setRowCount(0);
        listaLancamentos.clear();

        // Busca lançamentos do mês para as contas selecionadas
        List<Lancamento> lancamentosMes = lancamentoDAO.listarPorMesAnoConta(mesAnoStr, contasParaFiltrar);

        // Soma receitas e despesas
        double rec = 0.0;
        double desp = 0.0;
        for (Lancamento l : lancamentosMes) {
            if ("RECEITA".equalsIgnoreCase(l.getTipo())) rec += l.getValor();
            else if ("DESPESA".equalsIgnoreCase(l.getTipo())) desp += l.getValor();
        }

        // Calcula o saldo total (saldo inicial + movimentações anteriores + do mês)
        double saldoInicialBase = contaDAO.getSaldoInicialTotal(contasParaFiltrar);
        double movimentacaoAnterior = lancamentoDAO.somarAcumuladoAteMes(mes, ano, contasParaFiltrar);
        double saldoTotal = saldoInicialBase + movimentacaoAnterior + (rec - desp);

        // Atualiza os cards de KPI
        lblRecContaVal.setText(formatarMoeda(rec));
        lblDespContaVal.setText(formatarMoeda(desp));
        lblSaldoContaVal.setText(formatarMoeda(saldoTotal));

        // Popula a tabela de lançamentos
        for (Lancamento l : lancamentosMes) {
            listaLancamentos.add(l);
            modeloContas.addRow(new Object[]{
                l.getData(),
                l.getDescricao(),
                l.getNomeConta(),
                l.getNomeCategoria(),
                l.getTipo(),
                formatarMoeda(l.getValor())
            });
        }

        // Atualiza o badge de contagem
        lblCountContas.setText(listaLancamentos.size() + " registros");

        // Atualiza o gráfico de despesas por categoria
        Map<String, Double> despesasPorCategoria = lancamentoDAO.obterTotaisPorCategoria(mesAnoStr, contasParaFiltrar);
        atualizarGraficoPorCategoria(graficoContas, painelLegendaContas, lblCentroTotalContas, despesasPorCategoria);

        // =============== FILTRO DE CARTÕES ===============
        List<Integer> cartoesParaFiltrar = new ArrayList<>(idsCartoesSelecionados);
        if (cartoesParaFiltrar.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) {
                cartoesParaFiltrar.add(c.getId());
            }
        }

        modeloCartoes.setRowCount(0);
        listaFaturas.clear();

        // Fatura em aberto / paga (só conta se o status está nos filtros)
        double faturaAberta = 0.0;
        double faturaPaga = 0.0;

        boolean mostraAberta = statusSelecionados.isEmpty() || statusSelecionados.contains("ABERTA");
        boolean mostraPaga = statusSelecionados.isEmpty() || statusSelecionados.contains("PAGA");

        if (mostraAberta) {
            faturaAberta = faturaDAO.somarFaturaAberta(mes, ano, cartoesParaFiltrar);
        }
        if (mostraPaga) {
            faturaPaga = faturaDAO.somarFaturaPaga(mes, ano, cartoesParaFiltrar);
        }

        // Calcula o limite total dos cartões selecionados
        double limiteTotal = 0;
        if (idsCartoesSelecionados.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) {
                limiteTotal += c.getLimiteTotal();
            }
        } else {
            for (Cartao c : cartaoDAO.listarTodos()) {
                if (idsCartoesSelecionados.contains(c.getId())) {
                    limiteTotal += c.getLimiteTotal();
                }
            }
        }

        // Atualiza os cards de KPI de fatura
        lblFaturaVal.setText(formatarMoeda(faturaAberta));
        lblComprasCartaoVal.setText(formatarMoeda(faturaPaga));

        // Calcula o limite usado (soma das faturas não pagas)
        double limiteUsadoTotal = 0;
        if (idsCartoesSelecionados.isEmpty()) {
            for (Cartao c : cartaoDAO.listarTodos()) {
                limiteUsadoTotal += faturaDAO.somarFaturaTotalCartao(c.getId());
            }
        } else {
            for (Cartao c : cartaoDAO.listarTodos()) {
                if (idsCartoesSelecionados.contains(c.getId())) {
                    limiteUsadoTotal += faturaDAO.somarFaturaTotalCartao(c.getId());
                }
            }
        }

        double limiteDisponivel = limiteTotal - limiteUsadoTotal;
        lblLimiteVal.setText(formatarMoeda(limiteDisponivel));

        // Popula a tabela de faturas
        for (FaturaCartao f : faturaDAO.listarPorMesAnoCartao(mes, ano, cartoesParaFiltrar)) {
            // Aplica o filtro de status
            if (!statusSelecionados.isEmpty() && !statusSelecionados.contains(f.getStatus())) {
                continue;
            }

            listaFaturas.add(f);

            // Busca o nome da conta pagadora (vinculada ao cartão)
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

            modeloCartoes.addRow(new Object[]{
                f.getDataCompra(),
                f.getDescricao(),
                f.getNomeCartao(),
                nomeContaPagadora,
                f.getStatus(),
                formatarMoeda(f.getValor())
            });
        }

        // Atualiza o badge de contagem
        lblCountCartoes.setText(listaFaturas.size() + " registros");

        // Atualiza o gráfico de resumo de fatura
        atualizarGraficoSimples(graficoCartoes, painelLegendaCartoes, lblCentroTotalCartoes, Math.max(0.0, limiteDisponivel), Math.max(0.0, faturaAberta));
    }

    // =========================================================================
    // GRÁFICOS (JFreeChart)
    // =========================================================================

    /**
     * Cria um gráfico de pizza 3D estilizado para o tema escuro (sem sombra,
     * sem legenda nativa e com tooltips personalizados).
     *
     * @param dataset conjunto de dados do gráfico
     * @return gráfico configurado
     */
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
        plot.setLabelGenerator(null); // Sem legendas nas fatias (usamos legenda externa)

        // Tooltips personalizados: "Categoria: R$ X (Y%)"
        StandardPieToolTipGenerator tipGenerator = new StandardPieToolTipGenerator(
            "{0}: {1} ({2})",
            MOEDA_BR,
            PCT_BR
        );
        plot.setToolTipGenerator(tipGenerator);

        return chart;
    }

    /**
     * Cria uma linha de legenda customizada contendo: bolinha colorida,
     * texto da categoria e valor à direita.
     *
     * @param cor             cor da bolinha
     * @param textoEsquerda   texto principal (ex: "Alimentação (30%)")
     * @param textoDireita    valor monetário (ex: "R$ 350,00")
     * @return painel representando uma linha da legenda
     */
    private static JPanel criarItemLegenda(Color cor, String textoEsquerda, String textoDireita) {
        JPanel linha = new JPanel(new BorderLayout(8, 0));
        linha.setOpaque(false);
        linha.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        linha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JPanel painelEsq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        painelEsq.setOpaque(false);

        // Bolinha colorida desenhada manualmente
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

    /**
     * Atualiza o gráfico de despesas por categoria e sua legenda personalizada.
     *
     * @param painel         painel do gráfico (ChartPanel)
     * @param painelLegenda  painel da legenda abaixo do gráfico
     * @param lblCentro      label com o valor total no centro
     * @param dados          mapa de "categoria → valor total"
     */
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

        // Paleta de cores para as categorias (rotação automática)
        Color[] cores = {
            colorDanger, colorWarning, colorPrimary,
            new Color(139, 92, 246), new Color(236, 72, 153), new Color(14, 165, 233),
            colorSuccess, new Color(168, 85, 247)
        };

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
        painel.revalidate();
        painel.repaint();

        painelLegenda.revalidate();
        painelLegenda.repaint();
    }

    /**
     * Atualiza o gráfico de resumo de fatura (Disponível x Em Aberto) e
     * sua legenda personalizada.
     *
     * @param painel              painel do gráfico
     * @param painelLegenda       painel da legenda
     * @param lblCentro           label com o valor da fatura no centro
     * @param limiteDisponivel    valor do limite disponível
     * @param faturaAberta        valor da fatura em aberto
     */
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
        painel.revalidate();
        painel.repaint();

        painelLegenda.revalidate();
        painelLegenda.repaint();
    }

    // =========================================================================
    // AÇÕES DOS BOTÕES DE TABELA (Editar, Excluir, Pagar)
    // =========================================================================

    /**
     * Abre a tela de edição para o lançamento selecionado na tabela de contas.
     */
    private static void acaoEditarLancamento() {
        int row = tabelaContas.getSelectedRow();
        if (row != -1) {
            TelaNovaTransacao t = new TelaNovaTransacao(janela, listaLancamentos.get(row));
            t.setVisible(true);
            for (Lancamento l : t.getLancamentosSalvos()) {
                lancamentoDAO.atualizar(l);
            }
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(janela, "Selecione um lançamento.");
        }
    }

    /**
     * Exclui o lançamento selecionado na tabela de contas (mediante confirmação).
     */
    private static void acaoExcluirLancamento() {
        int row = tabelaContas.getSelectedRow();
        if (row != -1) {
            Lancamento l = listaLancamentos.get(row);
            if (JOptionPane.showConfirmDialog(janela, "Excluir lançamento?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                lancamentoDAO.deletar(l.getId(), l.getContaId());
                carregarDados();
            }
        } else {
            JOptionPane.showMessageDialog(janela, "Selecione um lançamento.");
        }
    }

    /**
     * Abre a tela de edição para a fatura selecionada.
     */
    private static void acaoEditarFatura() {
        int row = tabelaCartoes.getSelectedRow();
        if (row != -1) {
            TelaNovaTransacao t = new TelaNovaTransacao(janela, listaFaturas.get(row));
            t.setVisible(true);
            for (FaturaCartao f : t.getFaturasSalvas()) {
                faturaDAO.atualizar(f);
            }
            carregarDados();
        } else {
            JOptionPane.showMessageDialog(janela, "Selecione uma fatura.");
        }
    }

    /**
     * Exclui a fatura selecionada (mediante confirmação).
     */
    private static void acaoExcluirFatura() {
        int row = tabelaCartoes.getSelectedRow();
        if (row != -1) {
            FaturaCartao f = listaFaturas.get(row);
            if (JOptionPane.showConfirmDialog(janela, "Excluir fatura?", "Aviso", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                faturaDAO.deletar(f.getId());
                carregarDados();
            }
        } else {
            JOptionPane.showMessageDialog(janela, "Selecione uma fatura.");
        }
    }

    /**
     * Abre o diálogo de pagamento da fatura selecionada, permitindo escolher:
     * <ul>
     *   <li>A conta de onde o dinheiro será debitado;</li>
     *   <li>A data efetiva do pagamento (via calendário).</li>
     * </ul>
     * Após o pagamento, o filtro é automaticamente alterado para o mês/ano da
     * data escolhida, para que o usuário veja o débito na hora.
     */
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

        // Tenta pré-selecionar a conta vinculada ao cartão
        Cartao cartao = cartaoDAO.buscarPorId(f.getCartaoId());

        // Monta o painel de pagamento
        JPanel painelPagamento = new JPanel(new GridLayout(5, 2, 5, 8));
        painelPagamento.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Linha 1: valor da fatura
        painelPagamento.add(new JLabel("Fatura:"));
        JLabel lblValor = new JLabel(formatarMoeda(f.getValor()));
        lblValor.setForeground(colorDanger);
        lblValor.setFont(new Font("Arial", Font.BOLD, 14));
        painelPagamento.add(lblValor);

        // Linha 2: nome do cartão
        painelPagamento.add(new JLabel("Cartão:"));
        JLabel lblCartao = new JLabel(f.getNomeCartao());
        lblCartao.setFont(new Font("Arial", Font.BOLD, 12));
        painelPagamento.add(lblCartao);

        // Linha 3: combo de contas para débito
        painelPagamento.add(new JLabel("Debitar da conta:"));
        JComboBox<Conta> cbContaDebito = new JComboBox<>();
        List<Conta> contas = contaDAO.listarTodas();
        for (Conta c : contas) {
            cbContaDebito.addItem(c);
        }
        // Pré-seleciona a conta vinculada ao cartão, se houver
        if (cartao != null && cartao.getContaId() > 0) {
            for (int i = 0; i < cbContaDebito.getItemCount(); i++) {
                if (cbContaDebito.getItemAt(i).getId() == cartao.getContaId()) {
                    cbContaDebito.setSelectedIndex(i);
                    break;
                }
            }
        }
        painelPagamento.add(cbContaDebito);

        // Linha 4: calendário de data de pagamento
        painelPagamento.add(new JLabel("Data do Pagamento:"));
        JDateChooser dateChooser = new JDateChooser();
        dateChooser.setDate(new java.util.Date());
        dateChooser.setDateFormatString("dd/MM/yyyy");

        // Estilização do calendário para o tema escuro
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
        // Reaplica as cores sempre que a data mudar
        dateChooser.addPropertyChangeListener("date", evt -> estilizar.accept(dateChooser));

        painelPagamento.add(dateChooser);

        // Linha 5: aviso
        painelPagamento.add(new JLabel(""));
        JLabel lblAviso = new JLabel("Escolha a conta e a data do débito");
        lblAviso.setFont(new Font("Arial", Font.ITALIC, 10));
        lblAviso.setForeground(Color.GRAY);
        painelPagamento.add(lblAviso);

        // Exibe o diálogo de confirmação
        int opcao = JOptionPane.showConfirmDialog(janela, painelPagamento,
            "Confirmar Pagamento de Fatura", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opcao != JOptionPane.OK_OPTION) return;

        // Validações finais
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

        // Executa o pagamento
        boolean sucesso = faturaDAO.pagarFatura(f.getId(), contaEscolhida.getId(), dataPagamento);
        if (sucesso) {
            JOptionPane.showMessageDialog(janela,
                "Fatura paga com sucesso!\n\n" +
                "Valor: " + formatarMoeda(f.getValor()) + "\n" +
                "Conta debitada: " + contaEscolhida.getNome() + "\n" +
                "Data do débito: " + dataPagamento);

            // Muda o filtro para o mês/ano da data de pagamento para o usuário
            // já visualizar o débito lançado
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