package br.edu.ufes.delivery.fluxo;

import br.edu.ufes.delivery.pedido.Moeda;
import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido.Etapa;
import java.math.BigDecimal;

final class FiltrosPedido {
    private FiltrosPedido() {
    }

    static void validar(EstadoPedido estado) {
        Pedido pedido = estado.pedido;
        estado.erro = erroDeValidacao(pedido);
        String entrada = pedido.modalidade() + " · linhas do pedido: " + pedido.itens().size();
        String saida = estado.erro == null ? "Pedido válido" : estado.erro;
        estado.etapas.add(new Etapa(FluxoPedidos.VALIDAR, "Validar pedido", entrada, saida));
    }

    static void calcularSubtotal(EstadoPedido estado) {
        estado.subtotal = estado.pedido.itens().stream()
                .map(Pedido.Item::valor)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int quantidade = estado.pedido.itens().stream().mapToInt(Pedido.Item::quantidade).sum();
        estado.etapas.add(new Etapa(FluxoPedidos.SUBTOTAL, "Calcular subtotal",
                quantidade + " unidade(s)", Moeda.formatar(estado.subtotal)));
    }

    static void calcularFrete(EstadoPedido estado) {
        BigDecimal distancia = estado.pedido.distanciaKm();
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
        if (pedido.itens().isEmpty()) {
            return "Adicione pelo menos um item ao pedido.";
        }
        if (pedido.itens().stream().anyMatch(item -> item.quantidade() < 1 || item.quantidade() > 99)) {
            return "A quantidade de cada item deve estar entre 1 e 99.";
        }
        if (pedido.modalidade() == Pedido.Modalidade.ENTREGA
                && (pedido.distanciaKm() == null || pedido.distanciaKm().signum() <= 0)) {
            return "Informe uma distância maior que zero para a entrega.";
        }
        return null;
    }
}
