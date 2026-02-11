package orcamentador;

public class Produto {
    private String nome;
    private String loja;
    private double preco;

    public Produto(String nome, String loja, double preco) {
        this.nome = nome;
        this.loja = loja;
        this.preco = preco;
    }

    public String getNome() {
        return nome;
    }

    public String getLoja() {
        return loja;
    }

    public double getPreco() {
        return preco;
    }

    @Override
    public String toString() {
        return nome + " (" + loja + ") - € " + preco;
    }
}
