package orcamentador;

import java.util.List;

public class Loja {
    private String nome;
    private String listaProduto;
    private double precobase;
    
    
   private List<Produto> produtos;
   
   public void adicionarProduto(Produto produto){
       produtos.add(produto);
     
   }
    public List<Produto> getProdutos() {
        return produtos;
    }

}
