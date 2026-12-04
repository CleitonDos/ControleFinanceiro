package controlefinanceiro.modelo;

public class FaturaCartao {
    private int id;
    private int cartaoId;
    private int categoriaId; // NOVO
    private double valor;
    private String dataCompra;
    private String descricao;
    private int mesFatura;
    private int anoFatura;
    private String status;
    private String nomeCartao;

    // Construtor para buscar do banco (10 parâmetros)
    public FaturaCartao(int id, int cartaoId, int categoriaId, double valor, String dataCompra, String descricao, int mesFatura, int anoFatura, String status, String nomeCartao) {
        this.id = id;
        this.cartaoId = cartaoId;
        this.categoriaId = categoriaId;
        this.valor = valor;
        this.dataCompra = dataCompra;
        this.descricao = descricao;
        this.mesFatura = mesFatura;
        this.anoFatura = anoFatura;
        this.status = status;
        this.nomeCartao = nomeCartao;
    }

    // Construtor para NOVA fatura (8 parâmetros)
    public FaturaCartao(int cartaoId, int categoriaId, double valor, String dataCompra, String descricao, int mesFatura, int anoFatura, String status) {
        this.cartaoId = cartaoId;
        this.categoriaId = categoriaId;
        this.valor = valor;
        this.dataCompra = dataCompra;
        this.descricao = descricao;
        this.mesFatura = mesFatura;
        this.anoFatura = anoFatura;
        this.status = status;
    }

    public int getId() { return id; }
    public int getCartaoId() { return cartaoId; }
    public int getCategoriaId() { return categoriaId; }
    public double getValor() { return valor; }
    public String getDataCompra() { return dataCompra; }
    public String getDescricao() { return descricao; }
    public int getMesFatura() { return mesFatura; }
    public int getAnoFatura() { return anoFatura; }
    public String getStatus() { return status; }
    public String getNomeCartao() { return nomeCartao; }
}