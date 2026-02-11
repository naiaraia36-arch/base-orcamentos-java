package orcamentador;

public class ItemOrcamento {
    private Produto produto;
    private int quantidade;

    public ItemOrcamento(Produto produto, int quantidade) {
        this.produto = produto;
        this.quantidade = quantidade;
    }

    ItemOrcamento(int quantidade) {
    }

    public double subTotal() {
        return produto.getPreco() * quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    @Override
    public String toString() {
        return produto.getNome() +
                " | Quantidade: " + quantidade +
                " | Subtotal: € " + subTotal();
    }
}

