package controlefinanceiro.modelo;

public class Lancamento {
    private int id;
    private int contaId;
    private int categoriaId;
    private String tipo;
    private double valor;
    private String data;
    private String descricao;
    private String nomeConta;
    private String nomeCategoria; // NOVO CAMPO

    // Construtor para buscar do banco
    public Lancamento(int id, int contaId, int categoriaId, String tipo, double valor, String data, String descricao, String nomeConta, String nomeCategoria) {
        this.id = id;
        this.contaId = contaId;
        this.categoriaId = categoriaId;
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
        this.descricao = descricao;
        this.nomeConta = nomeConta;
        this.nomeCategoria = nomeCategoria;
    }

    // Construtor usado pela TelaNovaTransacao
    public Lancamento(int contaId, int categoriaId, String tipo, double valor, String data, String descricao) {
        this.contaId = contaId;
        this.categoriaId = categoriaId;
        this.tipo = tipo;
        this.valor = valor;
        this.data = data;
        this.descricao = descricao;
    }

    public int getId() { return id; }
    public int getContaId() { return contaId; }
    public int getCategoriaId() { return categoriaId; }
    public String getTipo() { return tipo; }
    public double getValor() { return valor; }
    public String getData() { return data; }
    public String getDescricao() { return descricao; }
    public String getNomeConta() { return nomeConta; }
    public String getNomeCategoria() { return nomeCategoria; }
}