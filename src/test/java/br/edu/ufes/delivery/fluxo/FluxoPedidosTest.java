package br.edu.ufes.delivery.fluxo;

import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.Pedido.Item;
import br.edu.ufes.delivery.pedido.Pedido.Produto;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido.Etapa;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static br.edu.ufes.delivery.pedido.Pedido.Modalidade.ENTREGA;
import static br.edu.ufes.delivery.pedido.Pedido.Modalidade.RETIRADA;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FluxoPedidosTest {
    private static final List<Item> CARRINHO = List.of(new Item(Produto.HAMBURGUER, 2));
    private static FluxoPedidos fluxo;

    @BeforeAll
    static void iniciarCamel() throws Exception {
        fluxo = new FluxoPedidos();
    }

    @AfterAll
    static void encerrarCamel() {
        if (fluxo != null) {
            fluxo.close();
        }
    }

    @ParameterizedTest
    @CsvSource({"3, 5.00, 55.00", "5, 9.00, 59.00", "3.0075, 5.02, 55.02"})
    void entregaAplicaARegraDeFreteEExecutaQuatroFiltros(String distancia, String frete, String total) {
        ResultadoPedido resultado = fluxo.processar(new Pedido(CARRINHO, ENTREGA, new BigDecimal(distancia)));

        assertTrue(resultado.aprovado());
        assertEquals(new BigDecimal("50.00"), resultado.subtotal());
        assertEquals(new BigDecimal(frete), resultado.frete());
        assertEquals(new BigDecimal(total), resultado.total());
        assertEquals(List.of("direct:validar", "direct:subtotal", "direct:frete", "direct:totalizar"),
                canais(resultado));
    }

    @Test
    void retiradaReutilizaOsCanaisComunsESomaProdutosDiferentes() {
        List<Item> itens = List.of(new Item(Produto.HAMBURGUER, 2), new Item(Produto.SUCO, 1));
        ResultadoPedido resultado = fluxo.processar(new Pedido(itens, RETIRADA, null));

        assertTrue(resultado.aprovado());
        assertEquals(new BigDecimal("58.00"), resultado.subtotal());
        assertEquals(new BigDecimal("0.00"), resultado.frete());
        assertEquals(new BigDecimal("58.00"), resultado.total());
        assertEquals(List.of("direct:validar", "direct:subtotal", "direct:totalizar"), canais(resultado));
    }

    @Test
    void pedidoSemItensParaNaValidacao() {
        ResultadoPedido resultado = fluxo.processar(new Pedido(List.of(), RETIRADA, null));
        assertRejeitadoNaValidacao(resultado);
    }

    @Test
    void entregaSemDistanciaPositivaParaNaValidacao() {
        assertRejeitadoNaValidacao(fluxo.processar(new Pedido(CARRINHO, ENTREGA, null)));
        assertRejeitadoNaValidacao(fluxo.processar(new Pedido(CARRINHO, ENTREGA, BigDecimal.ZERO)));
    }

    @Test
    void itemComQuantidadeInvalidaParaNaValidacao() {
        var itens = List.of(new Item(Produto.SUCO, 100));
        assertRejeitadoNaValidacao(fluxo.processar(new Pedido(itens, RETIRADA, null)));
    }

    private static void assertRejeitadoNaValidacao(ResultadoPedido resultado) {
        assertFalse(resultado.aprovado());
        assertNull(resultado.total());
        assertEquals(List.of("direct:validar"), canais(resultado));
    }

    private static List<String> canais(ResultadoPedido resultado) {
        return resultado.etapas().stream().map(Etapa::canal).toList();
    }
}
