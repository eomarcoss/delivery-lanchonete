# Sessão técnica — Pipes and Filters

Tema 4. Laboratório 3, 1º de dezembro de 2026. A distribuição abaixo soma 35 minutos. Dividam as falas e a demonstração entre os integrantes.

| Parte | Tempo | O que mostrar |
| --- | ---: | --- |
| Conceitos | 6 min | Filtros, canais e mensagens. Mostrem a estrutura e a ordem de execução. |
| Estudo de caso | 4 min | Como a lanchonete calcula o valor do pedido para entrega e retirada. |
| Diagramas | 6 min | Arquitetura de referência e os canais compartilhados na implementação. |
| Decisão técnica | 4 min | Como o padrão Strategy permite trocar a fórmula de frete dentro de um filtro. |
| Prova de conceito | 10 min | Executem os cenários abaixo no Swing e mostrem as rotas em `FluxoPedidos.java`. |
| Perguntas | 5 min | Relacionem composição, responsabilidades e dependências aos conteúdos da disciplina. |

## Prova de conceito

1. Em um terminal, executem `java -jar target/delivery-lanchonete.jar`. A compilação pode ser feita antes da sessão com `mvn clean verify`.
2. Adicionem dois hambúrgueres ao carrinho e processem uma entrega a 3 km. Mostrem os quatro canais e a formação do total de R$ 55,00.
3. Alterem a distância para 5 km e cliquem em **Processar pedido**. Mostrem a mudança da estratégia de frete e o total de R$ 59,00.
4. Mantenham o carrinho, escolham retirada e cliquem em **Processar pedido**. Mostrem os três canais compartilhados e o total de R$ 50,00.
5. Mostrem que o **Histórico** guarda os pedidos confirmados e permite rever as etapas. Em seguida, limpem o carrinho e processem novamente. Mostrem que a validação produz a mensagem de erro e encerra essa execução antes dos cálculos.
6. Abram `FluxoPedidos.java` e comparem os canais da tabela com os `direct:` das rotas. Se precisarem repetir os cenários sem interface gráfica, usem `java -jar target/delivery-lanchonete.jar --demo`.

## Pontos para discussão

- A rota conhece a ordem das etapas. O código de cada filtro só conhece os dados necessários para o seu trabalho.
- A modalidade determina a composição da rota. A distância determina qual fórmula o filtro de frete executa.
- O canal `direct:` liga etapas dentro do mesmo contexto do Camel. O transporte é síncrono, adequado ao retorno imediato do cálculo na tela.
- Na sessão técnica, a captura da tabela em cada cenário serve para relacionar a execução aos diagramas.
