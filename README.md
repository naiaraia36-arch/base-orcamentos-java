# OrçaObra · Orçamentador de Remodelação

Aplicação local para montar um orçamento de obra: organize os materiais, estime a mão de obra e gere uma proposta em PDF para o cliente.

O projeto nasceu como um exercício meu de **Java e programação orientada a objetos**, com entrada pelo terminal. Nesta evolução, a mesma ideia virou uma aplicação web local, mantendo o cálculo em Java e acrescentando a interface em HTML, CSS e JavaScript.

![Interface do OrçaObra: materiais numa tabela paginada, com filtros e resumo do orçamento](docs/orcaobra-interface.jpg)

## O que dá para fazer

- Adicionar e editar materiais com loja, quantidade e preço unitário. A tabela mostra até oito itens por página, com pesquisa e filtro.
- Calcular a mão de obra por dias de trabalho, horas por dia e preço por hora.
- Guardar o perfil da empresa no navegador, sem login. NIF e telefone são opcionais.
- Baixar uma proposta A4 com os dados do cliente, materiais, mão de obra e total. O PDF inclui todos os materiais, mesmo quando a tabela está filtrada.

Os preços são **introduzidos manualmente**. Não há integração com catálogos de lojas. O perfil fica neste navegador; o orçamento aberto não é guardado após recarregar ou fechar a página. IVA e transporte não são calculados separadamente.

## Como experimentar

**Requisito:** JDK 17 ou superior. A versão web foi testada com Java 21.

1. Clone o repositório ou descarregue o ZIP em **Code → Download ZIP** e extraia.
2. No Windows, clique duas vezes em `iniciar.cmd`. Em macOS ou Linux, execute `sh iniciar.sh` na pasta do projeto.
3. Deixe o terminal aberto e acesse `http://127.0.0.1:8083`. Clique em **Preencher exemplo**: a casa de banho com 12 materiais totaliza **2 012,90 €**.

A versão web funciona localmente, sem Maven, sem base de dados e sem serviços externos. Para rodar a **versão original de terminal**, abra o projeto Ant no Apache NetBeans e execute a classe `orcamentador.Orcamentador`. Veja o [exemplo original no terminal](docs/orcamento-exemplo.svg).

## Como funciona

```mermaid
flowchart LR
    A["Formulário web"] --> B["Java valida e calcula"]
    B --> C["Tabela e resumo no navegador"]
    C --> D["Proposta em PDF"]
    E["Perfil local da empresa"] --> D
```

- [OrcamentoWeb.java](src/orcamentador/OrcamentoWeb.java): servidor HTTP local e ponto de entrada dos cálculos.
- [ItemOrcamento.java](src/orcamentador/ItemOrcamento.java) e [MaoDeObra.java](src/orcamentador/MaoDeObra.java): regras de materiais e de mão de obra.
- [Interface](web/index.html): campos, tabela, filtros e perfil local.
- [proposta-pdf.js](web/proposta-pdf.js): compõe a proposta A4 no navegador, usando jsPDF e as fontes incluídas em [`web/vendor`](web/vendor).

## Prévia da proposta

[Abra o PDF de exemplo](docs/orcamento-web-exemplo.pdf). Todas as imagens e o PDF usam dados fictícios.

![Proposta A4 com nome do cliente, empresa, materiais e total estimado](docs/orcaobra-pdf.jpg)

**Autora e idealizadora:** [Naiara Souza Santos](https://github.com/naiaraia36-arch)
