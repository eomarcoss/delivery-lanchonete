package br.edu.ufes.delivery;

import br.edu.ufes.delivery.fluxo.FluxoPedidos;
import br.edu.ufes.delivery.pedido.Moeda;
import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.Pedido.Item;
import br.edu.ufes.delivery.pedido.Pedido.Produto;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import java.math.BigDecimal;
import java.util.List;

import static br.edu.ufes.delivery.pedido.Pedido.Modalidade.ENTREGA;
import static br.edu.ufes.delivery.pedido.Pedido.Modalidade.RETIRADA;

final class Demonstracao {
    private Demonstracao() {
    }

    static void executar(FluxoPedidos fluxo) {
        List<Item> carrinho = List.of(new Item(Produto.HAMBURGUER, 2));
        mostrar(fluxo, "Entrega a 3 km", new Pedido(carrinho, ENTREGA, new BigDecimal("3")));
        mostrar(fluxo, "Entrega a 5 km", new Pedido(carrinho, ENTREGA, new BigDecimal("5")));
        mostrar(fluxo, "Retirada", new Pedido(carrinho, RETIRADA, null));
        mostrar(fluxo, "Carrinho vazio", new Pedido(List.of(), RETIRADA, null));
    }

    private static void mostrar(FluxoPedidos fluxo, String titulo, Pedido pedido) {
        ResultadoPedido resultado = fluxo.processar(pedido);
        System.out.println(titulo);
        for (ResultadoPedido.Etapa etapa : resultado.etapas()) {
            System.out.printf("  %-17s %s: %s -> %s%n",
                    etapa.canal(), etapa.filtro(), etapa.entrada(), etapa.saida());
        }
        if (resultado.aprovado()) {
            System.out.println("  Total " + Moeda.formatar(resultado.total()));
        }
        System.out.println();
    }
}
