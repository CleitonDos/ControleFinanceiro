package controlefinanceiro.telas;

import controlefinanceiro.dao.CategoriaDAO;
import controlefinanceiro.dao.ContaDAO;
import controlefinanceiro.dao.CartaoDAO;
import controlefinanceiro.modelo.Categoria;
import controlefinanceiro.modelo.Conta;
import controlefinanceiro.modelo.Cartao;
import controlefinanceiro.modelo.Lancamento;
import controlefinanceiro.modelo.FaturaCartao;
import com.toedter.calendar.JDateChooser;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;

public class TelaNovaTransacao extends JDialog {
    private static final Color BG_JANELA = new Color(15, 23, 42);
    private static final Color BG_SUPERFICIE = new Color(30, 41, 59);
    private static final Color FG_LABEL = new Color(226, 232, 240);
    private static final Color COR_SUCESSO = new Color(16, 185, 129);
    private static final Font FONT_LABEL = new Font("Inter", Font.BOLD, 12);
    private static final Font FONT_INPUT = new Font("Inter", Font.PLAIN, 13);

    private JComboBox<String> comboTipoTransacao;
    private JComboBox<String> comboTipoReceitaDespesa;
    private JComboBox<Object> comboOrigem;
    private JComboBox<Categoria> comboCategorias;
    private JTextField txtValor;
    private JDateChooser dateChooser;
    private JTextField txtDescricao;
    private JTextField txtParcelas;
    private JLabel lblOrigem;
    private JLabel lblAvisoFatura;
    private JCheckBox chkValorTotal;

    private boolean isEdicao = false;
    private Object objetoParaEditar;

    private List<Lancamento> lancamentosSalvos = new ArrayList<>();
    private List<FaturaCartao> faturasSalvas = new ArrayList<>();

    public TelaNovaTransacao(JFrame parent, int idPreenchido) {
        super(parent, "Nova Transação", true);
        this.isEdicao = false;
        inicializarTela(null);
    }

    public TelaNovaTransacao(JFrame parent, Object obj) {
        super(parent, "Editar Transação", true);
        this.isEdicao = true;
        this.objetoParaEditar = obj;
        inicializarTela(obj);
    }

    private JLabel criarLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setForeground(FG_LABEL);
        lbl.setFont(FONT_LABEL);
        return lbl;
    }

    private JPanel envolverCampoCurto(JComponent campo, int largura, int altura) {
        campo.setPreferredSize(new Dimension(largura, altura));
        campo.setMinimumSize(new Dimension(largura, altura));
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        wrapper.setOpaque(false);
        wrapper.add(campo);
        return wrapper;
    }

    private void estilizarCalendario(JDateChooser dc) {
        JTextField editor = (JTextField) dc.getDateEditor().getUiComponent();
        editor.setFont(FONT_INPUT);
        editor.setForeground(Color.WHITE);
        editor.setBackground(BG_SUPERFICIE);
        editor.setCaretColor(Color.WHITE);
        editor.setSelectionColor(new Color(59, 130, 246));
        editor.setSelectedTextColor(Color.WHITE);

        dc.getCalendarButton().setBackground(BG_SUPERFICIE);
        dc.getCalendarButton().setForeground(Color.WHITE);
    }

    private void aplicarSugestaoTipoAutomatico() {
        String selecionado = (String) comboTipoTransacao.getSelectedItem();
        boolean isCartaoOuCompromisso = selecionado != null && !selecionado.contains("Conta");

        comboTipoReceitaDespesa.setEnabled(true);
        if (isCartaoOuCompromisso) {
            comboTipoReceitaDespesa.setSelectedItem("DESPESA");
        }
    }

    private void inicializarTela(Object obj) {
        setSize(480, 660);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_JANELA);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(BG_SUPERFICIE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        int linha = 0;

        gbc.gridy = linha++;
        panel.add(criarLabel("Lançar em:"), gbc);

        gbc.gridy = linha++;
        comboTipoTransacao = new JComboBox<>(new String[]{"Conta (Dinheiro/Banco)", "Cartão de Crédito e Compromissos"});
        comboTipoTransacao.setFont(FONT_INPUT);
        comboTipoTransacao.addActionListener(e -> {
            aplicarSugestaoTipoAutomatico();
            atualizarComboOrigem();
            atualizarAvisoFatura();
        });
        panel.add(comboTipoTransacao, gbc);

        gbc.gridy = linha++;
        panel.add(criarLabel("Tipo:"), gbc);

        gbc.gridy = linha++;
        comboTipoReceitaDespesa = new JComboBox<>(new String[]{"RECEITA", "DESPESA"});
        comboTipoReceitaDespesa.setFont(FONT_INPUT);
        panel.add(comboTipoReceitaDespesa, gbc);

        gbc.gridy = linha++;
        lblOrigem = criarLabel("Conta:");
        panel.add(lblOrigem, gbc);

        gbc.gridy = linha++;
        comboOrigem = new JComboBox<>();
        comboOrigem.setFont(FONT_INPUT);
        comboOrigem.addActionListener(e -> atualizarAvisoFatura());
        panel.add(comboOrigem, gbc);

        gbc.gridy = linha++;
        panel.add(criarLabel("Categoria:"), gbc);

        gbc.gridy = linha++;
        JPanel painelCategoria = new JPanel(new BorderLayout(8, 0));
        painelCategoria.setOpaque(false);
        comboCategorias = new JComboBox<>();
        comboCategorias.setFont(FONT_INPUT);
        carregarComboCategorias();
        painelCategoria.add(comboCategorias, BorderLayout.CENTER);

        // BOTÃO ALTERADO: agora abre a tela de gerenciamento de categorias
        JButton btnGerenciarCategorias = new JButton("...");
        btnGerenciarCategorias.setFont(FONT_LABEL);
        btnGerenciarCategorias.setFocusPainted(false);
        btnGerenciarCategorias.setToolTipText("Gerenciar categorias (Adicionar, Editar, Excluir)");
        btnGerenciarCategorias.addActionListener(e -> {
            TelaGerenciarCategorias telaCategorias = new TelaGerenciarCategorias((JFrame) getOwner());
            telaCategorias.setVisible(true);
            carregarComboCategorias();
        });
        painelCategoria.add(btnGerenciarCategorias, BorderLayout.EAST);
        panel.add(painelCategoria, gbc);

        // VALOR (comprimento reduzido)
        gbc.gridy = linha++;
        panel.add(criarLabel("Valor (R$):"), gbc);

        gbc.gridy = linha++;
        txtValor = new JTextField();
        txtValor.setFont(FONT_INPUT);
        panel.add(envolverCampoCurto(txtValor, 140, 30), gbc);

        // DATA (comprimento reduzido)
        gbc.gridy = linha++;
        panel.add(criarLabel("Data:"), gbc);

        gbc.gridy = linha++;
        dateChooser = new JDateChooser();
        dateChooser.setDate(new Date());
        dateChooser.setDateFormatString("dd/MM/yyyy");
        estilizarCalendario(dateChooser);
        dateChooser.addPropertyChangeListener("date", evt -> {
            estilizarCalendario(dateChooser);
            atualizarAvisoFatura();
        });
        panel.add(envolverCampoCurto(dateChooser, 165, 30), gbc);

        gbc.gridy = linha++;
        lblAvisoFatura = new JLabel(" ");
        lblAvisoFatura.setFont(new Font("Inter", Font.PLAIN, 11));
        lblAvisoFatura.setForeground(new Color(245, 158, 11));
        panel.add(lblAvisoFatura, gbc);

        gbc.gridy = linha++;
        panel.add(criarLabel("Descrição:"), gbc);

        gbc.gridy = linha++;
        txtDescricao = new JTextField();
        txtDescricao.setFont(FONT_INPUT);
        panel.add(txtDescricao, gbc);

        // PARCELAS (comprimento reduzido)
        gbc.gridy = linha++;
        panel.add(criarLabel("Parcelas:"), gbc);

        gbc.gridy = linha++;
        txtParcelas = new JTextField("1");
        txtParcelas.setFont(FONT_INPUT);
        txtParcelas.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { atualizarCheckboxParcelas(); }
            public void removeUpdate(DocumentEvent e) { atualizarCheckboxParcelas(); }
            public void changedUpdate(DocumentEvent e) { atualizarCheckboxParcelas(); }
        });
        panel.add(envolverCampoCurto(txtParcelas, 80, 30), gbc);

        gbc.gridy = linha++;
        chkValorTotal = new JCheckBox("O valor digitado é o TOTAL (não a parcela)");
        chkValorTotal.setOpaque(false);
        chkValorTotal.setFont(new Font("Inter", Font.PLAIN, 12));
        chkValorTotal.setForeground(new Color(203, 213, 225));
        chkValorTotal.setVisible(false);
        panel.add(chkValorTotal, gbc);

        atualizarComboOrigem();
        aplicarSugestaoTipoAutomatico();

        if (obj != null) {
            comboTipoTransacao.setEnabled(false);
            txtParcelas.setEnabled(false);
            chkValorTotal.setVisible(false);
            comboTipoReceitaDespesa.setEnabled(true);

            if (obj instanceof Lancamento) {
                Lancamento l = (Lancamento) obj;
                comboTipoTransacao.setSelectedIndex(0);
                atualizarComboOrigem();
                comboTipoReceitaDespesa.setSelectedItem(l.getTipo());
                txtValor.setText(String.valueOf(l.getValor()).replace(".", ","));
                txtDescricao.setText(l.getDescricao());

                try {
                    LocalDate ld = LocalDate.parse(l.getData(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    dateChooser.setDate(Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                } catch (Exception ex) { }

                for (int i = 0; i < comboOrigem.getItemCount(); i++) {
                    if (comboOrigem.getItemAt(i) instanceof Conta) {
                        Conta c = (Conta) comboOrigem.getItemAt(i);
                        if (c.getId() == l.getContaId()) { comboOrigem.setSelectedIndex(i); break; }
                    }
                }
                for (int i = 0; i < comboCategorias.getItemCount(); i++) {
                    if (comboCategorias.getItemAt(i).getId() == l.getCategoriaId()) { comboCategorias.setSelectedIndex(i); break; }
                }
            } else if (obj instanceof FaturaCartao) {
                FaturaCartao f = (FaturaCartao) obj;
                comboTipoTransacao.setSelectedIndex(1);
                atualizarComboOrigem();
                comboTipoReceitaDespesa.setSelectedItem("DESPESA");
                txtValor.setText(String.valueOf(f.getValor()).replace(".", ","));
                txtDescricao.setText(f.getDescricao());

                try {
                    LocalDate ld = LocalDate.parse(f.getDataCompra(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    dateChooser.setDate(Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                } catch (Exception ex) { }

                for (int i = 0; i < comboOrigem.getItemCount(); i++) {
                    if (comboOrigem.getItemAt(i) instanceof Cartao) {
                        Cartao c = (Cartao) comboOrigem.getItemAt(i);
                        if (c.getId() == f.getCartaoId()) { comboOrigem.setSelectedIndex(i); break; }
                    }
                }
                for (int i = 0; i < comboCategorias.getItemCount(); i++) {
                    if (comboCategorias.getItemAt(i).getId() == f.getCategoriaId()) { comboCategorias.setSelectedIndex(i); break; }
                }
            }
        }

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoes.setBackground(BG_SUPERFICIE);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.putClientProperty("JButton.backgroundColor", BG_JANELA);
        btnCancelar.setBackground(BG_JANELA);
        btnCancelar.setForeground(FG_LABEL);
        btnCancelar.setFont(FONT_LABEL);
        btnCancelar.setFocusPainted(false);
        btnCancelar.addActionListener(e -> dispose());

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.putClientProperty("JButton.backgroundColor", COR_SUCESSO);
        btnSalvar.setBackground(COR_SUCESSO);
        btnSalvar.setForeground(Color.WHITE);
        btnSalvar.setFont(FONT_LABEL);
        btnSalvar.setFocusPainted(false);
        btnSalvar.addActionListener(e -> salvar());

        painelBotoes.add(btnCancelar);
        painelBotoes.add(btnSalvar);

        gbc.gridy = linha;
        gbc.insets = new Insets(16, 0, 0, 0);
        panel.add(painelBotoes, gbc);

        add(panel, BorderLayout.CENTER);
    }

    private void atualizarCheckboxParcelas() {
        try {
            int numParcelas = Integer.parseInt(txtParcelas.getText());
            chkValorTotal.setVisible(numParcelas > 1);
        } catch (NumberFormatException ex) {
            chkValorTotal.setVisible(false);
        }
    }

    private void atualizarComboOrigem() {
        comboOrigem.removeAllItems();
        String selecionado = (String) comboTipoTransacao.getSelectedItem();

        if (selecionado != null && selecionado.contains("Conta")) {
            lblOrigem.setText("Conta:");
            for (Conta c : new ContaDAO().listarTodas()) comboOrigem.addItem(c);
            lblAvisoFatura.setText(" ");
        } else {
            lblOrigem.setText("Cartão:");
            for (Cartao c : new CartaoDAO().listarTodos()) comboOrigem.addItem(c);
            atualizarAvisoFatura();
        }
    }

    private void atualizarAvisoFatura() {
        if (comboTipoTransacao.getSelectedIndex() != 1) {
            lblAvisoFatura.setText(" ");
            return;
        }

        Object itemSelecionado = comboOrigem.getSelectedItem();
        if (!(itemSelecionado instanceof Cartao)) return;

        Cartao cartao = (Cartao) itemSelecionado;

        try {
            if (dateChooser.getDate() == null) {
                lblAvisoFatura.setText(" ");
                return;
            }

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            LocalDate dataBase = LocalDate.parse(sdf.format(dateChooser.getDate()), DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            int mesFatura = dataBase.getMonthValue();
            int anoFatura = dataBase.getYear();

            if (dataBase.getDayOfMonth() > cartao.getDiaFechamento()) {
                mesFatura++;
                if (mesFatura > 12) { mesFatura = 1; anoFatura++; }
            }

            String[] meses = {"Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez"};
            String nomeMes = meses[mesFatura - 1];

            lblAvisoFatura.setText("Aviso: Esta compra cairá na fatura de " + nomeMes + "/" + anoFatura);
        } catch (Exception ex) {
            lblAvisoFatura.setText(" ");
        }
    }

    private void carregarComboCategorias() {
        comboCategorias.removeAllItems();
        for (Categoria cat : new CategoriaDAO().listarTodas()) comboCategorias.addItem(cat);
    }

    private void salvar() {
        try {
            String tipoLancamento = (String) comboTipoTransacao.getSelectedItem();
            String tipoRD = (String) comboTipoReceitaDespesa.getSelectedItem();
            Object origemSelecionada = comboOrigem.getSelectedItem();
            Categoria categoriaSelecionada = (Categoria) comboCategorias.getSelectedItem();

            if (origemSelecionada == null) {
                JOptionPane.showMessageDialog(this, "Selecione uma conta ou cartão válido!");
                return;
            }

            if (dateChooser.getDate() == null) {
                JOptionPane.showMessageDialog(this, "Selecione uma data válida!", "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double valorDigitado = Double.parseDouble(txtValor.getText().replace(",", "."));

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            String dataStr = sdf.format(dateChooser.getDate());

            String descricao = txtDescricao.getText().trim();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate dataBase = LocalDate.parse(dataStr, fmt);

            int catId = categoriaSelecionada != null ? categoriaSelecionada.getId() : 0;
            int numParcelas = 1;

            if (!isEdicao) {
                numParcelas = Integer.parseInt(txtParcelas.getText());
                if (numParcelas < 1) numParcelas = 1;
            }

            double valorTotal, valorParcela;

            if (isEdicao || numParcelas == 1) {
                valorTotal = valorDigitado;
                valorParcela = valorDigitado;
            } else {
                if (chkValorTotal.isSelected()) {
                    valorTotal = valorDigitado;
                    valorParcela = Math.round((valorTotal / numParcelas) * 100.0) / 100.0;
                } else {
                    valorParcela = valorDigitado;
                    valorTotal = valorParcela * numParcelas;
                }
            }

            double diferencaCentavos = 0;
            if (!isEdicao && numParcelas > 1 && chkValorTotal.isSelected()) {
                diferencaCentavos = valorTotal - (valorParcela * numParcelas);
            }

            if (isEdicao) {
                if (objetoParaEditar instanceof Lancamento) {
                    Lancamento l = (Lancamento) objetoParaEditar;
                    Conta conta = (Conta) origemSelecionada;
                    lancamentosSalvos.add(new Lancamento(l.getId(), conta.getId(), catId, tipoRD, valorTotal, dataStr, descricao, null, null));
                } else if (objetoParaEditar instanceof FaturaCartao) {
                    FaturaCartao f = (FaturaCartao) objetoParaEditar;
                    Cartao cartao = (Cartao) origemSelecionada;
                    faturasSalvas.add(new FaturaCartao(f.getId(), cartao.getId(), catId, valorTotal, dataStr, descricao, f.getMesFatura(), f.getAnoFatura(), f.getStatus(), null));
                }
            } else {
                if (tipoLancamento != null && tipoLancamento.contains("Conta")) {
                    Conta conta = (Conta) origemSelecionada;
                    for (int i = 0; i < numParcelas; i++) {
                        LocalDate d = dataBase.plusMonths(i);
                        String desc = numParcelas > 1 ? descricao + " (" + (i + 1) + "/" + numParcelas + ")" : descricao;

                        double valorFinal = valorParcela;
                        if (i == 0) valorFinal += diferencaCentavos;

                        lancamentosSalvos.add(new Lancamento(conta.getId(), catId, tipoRD, valorFinal, d.format(fmt), desc));
                    }
                } else {
                    Cartao cartao = (Cartao) origemSelecionada;

                    for (int i = 0; i < numParcelas; i++) {
                        LocalDate d = dataBase.plusMonths(i);
                        int mesFatura = d.getMonthValue();
                        int anoFatura = d.getYear();

                        if (d.getDayOfMonth() > cartao.getDiaFechamento()) {
                            mesFatura++;
                            if (mesFatura > 12) { mesFatura = 1; anoFatura++; }
                        }
                        String desc = numParcelas > 1 ? descricao + " (" + (i + 1) + "/" + numParcelas + ")" : descricao;

                        double valorFinal = valorParcela;
                        if (i == 0) valorFinal += diferencaCentavos;

                        faturasSalvas.add(new FaturaCartao(cartao.getId(), catId, valorFinal, d.format(fmt), desc, mesFatura, anoFatura, "ABERTA"));
                    }
                }
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    public List<Lancamento> getLancamentosSalvos() { return lancamentosSalvos; }
    public List<FaturaCartao> getFaturasSalvas() { return faturasSalvas; }
}