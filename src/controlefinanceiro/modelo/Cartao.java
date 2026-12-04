package controlefinanceiro.modelo;

public class Cartao {
    private int id;
    private int contaId;
    private String nome;
    private double limiteTotal;
    private int diaFechamento;
    private int diaVencimento;

    public Cartao() {} // Necessário para o filtro

    public Cartao(int id, int contaId, String nome, double limiteTotal, int diaFechamento, int diaVencimento) {
        this.id = id;
        this.contaId = contaId;
        this.nome = nome;
        this.limiteTotal = limiteTotal;
        this.diaFechamento = diaFechamento;
        this.diaVencimento = diaVencimento;
    }

    public Cartao(int contaId, String nome, double limiteTotal, int diaFechamento, int diaVencimento) {
        this.contaId = contaId;
        this.nome = nome;
        this.limiteTotal = limiteTotal;
        this.diaFechamento = diaFechamento;
        this.diaVencimento = diaVencimento;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getContaId() { return contaId; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getLimiteTotal() { return limiteTotal; }
    public int getDiaFechamento() { return diaFechamento; }
    public int getDiaVencimento() { return diaVencimento; }

    @Override
    public String toString() { return nome; }
}