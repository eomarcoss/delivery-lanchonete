package br.edu.ufes.delivery.fluxo;

import br.edu.ufes.delivery.pedido.Moeda;
import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.Pedido.Item;
import br.edu.ufes.delivery.pedido.ResultadoPedido.Etapa;
import java.math.BigDecimal;

final class FiltrosPedido {
    private FiltrosPedido() {
    }

    static void validar(EstadoPedido estado) {
        Pedido pedido = estado.pedido;
        estado.erro = erroDeValidacao(pedido);
        String entrada = pedido.getModalidade() + " · linhas do pedido: " + pedido.getItens().size();
        String saida = estado.erro == null ? "Pedido válido" : estado.erro;
        estado.etapas.add(new Etapa(FluxoPedidos.VALIDAR, "Validar pedido", entrada, saida));
    }

    static void calcularSubtotal(EstadoPedido estado) {
        BigDecimal subtotal = BigDecimal.ZERO;
        int quantidade = 0;
        for (Item item : estado.pedido.getItens()) {
            subtotal = subtotal.add(item.calcularValor());
            quantidade += item.getQuantidade();
        }
        estado.subtotal = subtotal;
        estado.etapas.add(new Etapa(FluxoPedidos.SUBTOTAL, "Calcular subtotal",
                quantidade + " unidade(s)", Moeda.formatar(estado.subtotal)));
    }

    static void calcularFrete(EstadoPedido estado) {
        BigDecimal distancia = estado.pedido.getDistanciaKm();
        Frete.Regra regra = Frete.regraPara(distancia);
        estado.frete = regra.calcular(distancia);
        String entrada = distancia.stripTrailingZeros().toPlainString().replace('.', ',') + " km";
        estado.etapas.add(new Etapa(FluxoPedidos.FRETE, "Calcular frete",
                entrada, Moeda.formatar(estado.frete) + " · " + regra.nome()));
    }

    static void totalizar(EstadoPedido estado) {
        estado.total = estado.subtotal.add(estado.frete);
        String entrada = Moeda.formatar(estado.subtotal) + " + " + Moeda.formatar(estado.frete);
        estado.etapas.add(new Etapa(FluxoPedidos.TOTALIZAR, "Totalizar pedido",
                entrada, Moeda.formatar(estado.total)));
    }

    private static String erroDeValidacao(Pedido pedido) {
        if (pedido.getItens().isEmpty()) {
            return "Adicione pelo menos um item ao pedido.";
        }
        for (Item item : pedido.getItens()) {
            int quantidade = item.getQuantidade();
            if (quantidade < 1 || quantidade > 99) {
                return "A quantidade de cada item deve estar entre 1 e 99.";
            }
        }
        if (pedido.getModalidade() == Pedido.Modalidade.ENTREGA
                && (pedido.getDistanciaKm() == null || pedido.getDistanciaKm().signum() <= 0)) {
            return "Informe uma distância maior que zero para a entrega.";
        }
        return null;
    }
}
