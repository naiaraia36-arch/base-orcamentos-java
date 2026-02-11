
package orcamentador;

import java.util.ArrayList;
import java.util.List;

    public class Orcamento {
          private List<ItemOrcamento> itens;
    private MaoDeObra maoDeObra;

    public Orcamento(List<ItemOrcamento> itens, MaoDeObra maoDeObra) {
        this.itens = new ArrayList<>();
        this.maoDeObra = maoDeObra;
    }

   
     public void adicionarItem(Produto produto, int quantidade) {
        itens.add(new ItemOrcamento(quantidade));
    }
      public double totalMateriais() {
        double total = 0;
        for (ItemOrcamento item : itens) {
            total += item.subTotal();
        }
        return total;
    }
       public double totalGeral() {
        return totalMateriais() + maoDeObra.calcularCustoTotal();
    }
 public String detalhes() {
        String texto = "\nOrçamento de Material\n-------------------------";

        for (ItemOrcamento item : itens) {
            
            texto += "\nQuantidade: " + item.getQuantidade();
            texto += "\nSubtotal: " + item.subTotal()+ " €\n";
        }
    
        texto += "\n===================================";
        texto += "\nMão de Obra";
        texto += "\n-------------------------";
        texto += "\nCusto Total: " + maoDeObra.calcularCustoTotal() + " €";
        texto += "\n===================================";
        texto += "\nTOTAL GERAL: " + totalGeral() + " €";

        return texto;
    }

    
   

    public MaoDeObra getMaoDeObra() {
        return maoDeObra;
    }

    public void setMaoDeObra(MaoDeObra maoDeObra) {
        this.maoDeObra = maoDeObra;
    }

    public List<ItemOrcamento> getItens() {
        return itens;
    }

    public void setItens(List<ItemOrcamento> itens) {
        this.itens = itens;
    }

   
    
  
    
}
