package orcamentador;

import java.util.Scanner;

public class Orcamentador {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ItemOrcamento[] itens = new ItemOrcamento[100];
        int totalProdutos = 0;

        MaoDeObra maoDeObra = null;
        int opcao;

        do {
            System.out.println("\n=== MENU ORÇAMENTO ===");
            System.out.println("1 - Adicionar produto");
            System.out.println("2 - Definir mão de obra");
            System.out.println("3 - Ver orçamento");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");
            opcao = sc.nextInt();
            sc.nextLine();

            switch (opcao) {

                case 1:
                    if (totalProdutos >= itens.length) {
                        System.out.println("Limite de produtos atingido!");
                        break;
                    }

                    System.out.print("Nome do produto: ");
                    String nome = sc.nextLine();

                    System.out.print("Loja: ");
                    String loja = sc.nextLine();

                    System.out.print("Preço: ");
                    double preco = sc.nextDouble();

                    System.out.print("Quantidade: ");
                    int quantidade = sc.nextInt();
                    sc.nextLine();

                    Produto produto = new Produto(nome, loja, preco);
                    ItemOrcamento item = new ItemOrcamento(produto, quantidade);

                    itens[totalProdutos] = item;
                    totalProdutos++;

                    System.out.println("Produto adicionado com sucesso!");
                    break;

                case 2:
                    System.out.print("Horas por dia: ");
                    int horasDia = sc.nextInt();

                    System.out.print("Dias por semana: ");
                    int diasSemana = sc.nextInt();

                    System.out.print("Duração da obra (dias): ");
                    int duracaoDias = sc.nextInt();

                    System.out.print("Valor por hora: ");
                    double valorHora = sc.nextDouble();

                    maoDeObra = new MaoDeObra(horasDia, diasSemana, duracaoDias, valorHora);

                    System.out.println("Mão de obra cadastrada!");
                    break;

                case 3:
                    if (totalProdutos == 0) {
                        System.out.println("Nenhum produto cadastrado!");
                        break;
                    }

                    double subtotalProdutos = 0;

                    System.out.println("\nProdutos no orçamento:");
                    for (int i = 0; i < totalProdutos; i++) {
                        System.out.println("- " + itens[i]);
                        subtotalProdutos += itens[i].subTotal();
                    }

                    System.out.println("Subtotal de todos os produtos: € " + subtotalProdutos);

                    if (maoDeObra != null) {
                        System.out.println(maoDeObra.calcularResumo());
                        double total = subtotalProdutos + maoDeObra.calcularCustoTotal();
                        System.out.println("Valor total do orçamento: € " + total);
                    } else {
                        System.out.println("Mão de obra ainda não definida!");
                    }
                    break;

                case 0:
                    System.out.println("Encerrando sistema!");
                    break;

                default:
                    System.out.println("Opção inválida!");
            }

        } while (opcao != 0);

                sc.close();
    }
}