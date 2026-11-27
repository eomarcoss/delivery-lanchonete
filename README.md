# Delivery da lanchonete

Projeto de Sistemas de Software, UFES, 2026-2. Tema 4 — **Pipes and Filters**.

Aplicativo de demonstração que calcula o valor de pedidos de uma lanchonete para entrega ou retirada. O aplicativo Swing reúne cardápio, montagem do pedido, cotação e histórico da sessão. O resultado exibe os totais e a entrada e a saída de cada filtro.

## Como rodar pelo terminal

**Para compilar:** use o [JDK 21](https://adoptium.net/temurin/releases/?version=21) e o [Apache Maven 3.9](https://maven.apache.org/download.cgi). Configure `JAVA_HOME` para o JDK 21 e adicione os diretórios `bin` do JDK e do Maven ao `PATH`. Em um novo terminal, confirme as versões.

```text
java -version
mvn -version
```

Em `mvn -version`, a versão do Java deve ser 21. A primeira compilação precisa de acesso ao Maven Central para baixar as dependências.

Na pasta que contém `pom.xml`, rode:

```text
mvn clean verify
java -jar target/delivery-lanchonete.jar
```

O Maven executa os testes e gera o JAR com as dependências. **Para rodar o JAR já gerado** em outro computador, copie apenas `delivery-lanchonete.jar` e execute `java -jar delivery-lanchonete.jar` com Java 21 em uma sessão gráfica. Esse passo funciona offline e dispensa Maven e IDE.

Para executar os exemplos no terminal, inclusive em uma máquina sem ambiente gráfico:

```text
java -jar target/delivery-lanchonete.jar --demo
```

### NetBeans ou IntelliJ IDEA

No NetBeans, escolha **File → Open Project** e selecione a pasta do projeto. No IntelliJ IDEA, abra `pom.xml` como projeto. Configure o JDK 21 e execute a classe `br.edu.ufes.delivery.Aplicacao`.

## Demonstração

Em **Gerenciar pedidos**, selecione **Hambúrguer da casa**, informe a quantidade **2** e clique em **Adicionar item**. O subtotal será **R$ 50,00**.

- **Recalcular cotação** executa os filtros e mostra o resultado na tela. A cotação fica fora do histórico.
- **Processar pedido** executa o mesmo fluxo e registra o pedido aprovado. Use **Limpar** para montar outro pedido.
- Em **Histórico**, selecione uma linha para visualizar as etapas percorridas. A **Visão geral** reúne os totais e a lista de pedidos registrados. Os dados da sessão duram até fechar o aplicativo.

| Cenário | Frete | Total | Etapas |
| --- | ---: | ---: | --- |
| Entrega a 3 km | R$ 5,00 | R$ 55,00 | Validação, subtotal, frete e totalização |
| Entrega a 5 km | R$ 9,00 | R$ 59,00 | Validação, subtotal, frete e totalização |
| Retirada | R$ 0,00 | R$ 50,00 | Validação, subtotal e totalização |
| Carrinho vazio | — | — | A validação rejeita o pedido |

A tarifa de entrega é R$ 5,00 até 3 km. Acima de 3 km, soma-se R$ 2,00 por quilômetro excedente. Valores monetários usam `BigDecimal`, com arredondamento do frete para centavos.

## Arquitetura

O Camel roda no mesmo processo que o Swing. Cada canal `direct:` entrega o objeto do pedido ao filtro conectado. Os canais são síncronos e cada filtro tem um consumidor. A composição das rotas está em `FluxoPedidos.java` e as operações de cada filtro estão em `FiltrosPedido.java`.

```mermaid
flowchart LR
  E["direct:entrega"] --> V["direct:validar"]
  R["direct:retirada"] --> V
  V -->|Válido| S["direct:subtotal"]
  V -->|Inválido| X["Retorna erro"]
  S -->|Entrega| F["direct:frete"]
  S -->|Retirada| T["direct:totalizar"]
  F --> T
  T --> O["Resumo do pedido"]
```

O diagrama reúne as duas rotas para mostrar a reutilização. Na implementação, cada rota lista explicitamente quais canais chama. Elas compartilham as mesmas etapas de validação, subtotal e totalização. O pedido inválido retorna com uma mensagem antes dos cálculos.

**Strategy** é o padrão de projeto usado dentro do filtro de frete. `TarifaFixa` e `TarifaPorDistancia` implementam a mesma interface, `Frete.Regra`. A distância define a estratégia aplicada e o filtro usa a mesma chamada `calcular` com as duas regras.

- `pedido/` contém os tipos do pedido, dos produtos e do resultado.
- `fluxo/` contém as rotas Camel, os quatro filtros e as regras de frete.
- `ui/` contém a janela Swing.
- `src/test/` verifica o resultado e os canais percorridos nas duas rotas.

Veja o [roteiro da sessão técnica](docs/roteiro.md) para reproduzir a prova de conceito.

Referência técnica: [componente Direct do Apache Camel](https://camel.apache.org/components/4.18.x/direct-component.html).
