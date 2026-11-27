package br.edu.ufes.delivery.fluxo;

import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import org.apache.camel.CamelContext;
import org.apache.camel.Exchange;
import org.apache.camel.ProducerTemplate;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.impl.DefaultCamelContext;

public final class FluxoPedidos implements AutoCloseable {
    private static final String ENTREGA = "direct:entrega";
    private static final String RETIRADA = "direct:retirada";
    static final String VALIDAR = "direct:validar";
    static final String SUBTOTAL = "direct:subtotal";
    static final String FRETE = "direct:frete";
    static final String TOTALIZAR = "direct:totalizar";

    private final CamelContext camel = new DefaultCamelContext();
    private final ProducerTemplate produtor;

    public FluxoPedidos() throws Exception {
        try {
            camel.addRoutes(new Rotas());
            camel.start();
            produtor = camel.createProducerTemplate();
        } catch (Exception falha) {
            try {
                camel.stop();
            } catch (Exception falhaAoEncerrar) {
                falha.addSuppressed(falhaAoEncerrar);
            }
            throw falha;
        }
    }

    public ResultadoPedido processar(Pedido pedido) {
        String entrada = switch (pedido.modalidade()) {
            case ENTREGA -> ENTREGA;
            case RETIRADA -> RETIRADA;
        };
        EstadoPedido estado = produtor.requestBody(entrada, new EstadoPedido(pedido), EstadoPedido.class);
        return estado.resultado();
    }

    @Override
    public void close() {
        try {
            produtor.stop();
        } finally {
            camel.stop();
        }
    }

    private static EstadoPedido estado(Exchange exchange) {
        return exchange.getMessage().getBody(EstadoPedido.class);
    }

    private static final class Rotas extends RouteBuilder {
        @Override
        public void configure() {
            from(ENTREGA).routeId("pedido-entrega")
                    .to(VALIDAR)
                    .filter(exchange -> estado(exchange).erro == null)
                        .to(SUBTOTAL)
                        .to(FRETE)
                        .to(TOTALIZAR)
                    .end();

            from(RETIRADA).routeId("pedido-retirada")
                    .to(VALIDAR)
                    .filter(exchange -> estado(exchange).erro == null)
                        .to(SUBTOTAL)
                        .to(TOTALIZAR)
                    .end();

            from(VALIDAR).routeId("filtro-validar")
                    .process(exchange -> FiltrosPedido.validar(estado(exchange)));
            from(SUBTOTAL).routeId("filtro-subtotal")
                    .process(exchange -> FiltrosPedido.calcularSubtotal(estado(exchange)));
            from(FRETE).routeId("filtro-frete")
                    .process(exchange -> FiltrosPedido.calcularFrete(estado(exchange)));
            from(TOTALIZAR).routeId("filtro-totalizar")
                    .process(exchange -> FiltrosPedido.totalizar(estado(exchange)));
        }
    }
}
