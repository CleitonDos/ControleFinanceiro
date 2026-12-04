package controlefinanceiro.modelo;

public class Conta {
    private int id;
    private String nome;
    private String tipo;
    private double saldoInicial;
    private double saldoAtual;

    public Conta() {} // Necessário para o filtro

    public Conta(int id, String nome, String tipo, double saldoInicial, double saldoAtual) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
        this.saldoInicial = saldoInicial;
        this.saldoAtual = saldoAtual;
    }

    public Conta(String nome, String tipo, double saldoInicial) {
        this.nome = nome;
        this.tipo = tipo;
        this.saldoInicial = saldoInicial;
        this.saldoAtual = saldoInicial;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getTipo() { return tipo; }
    public double getSaldoInicial() { return saldoInicial; }
    public double getSaldoAtual() { return saldoAtual; }
    public void setSaldoAtual(double saldoAtual) { this.saldoAtual = saldoAtual; }

    @Override
    public String toString() { return nome; }
}