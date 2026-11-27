package br.edu.ufes.delivery.fluxo;

import br.edu.ufes.delivery.pedido.Pedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido;
import br.edu.ufes.delivery.pedido.ResultadoPedido.Etapa;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

final class EstadoPedido {
    final Pedido pedido;
    final List<Etapa> etapas = new ArrayList<>();
    BigDecimal subtotal;
    BigDecimal frete = new BigDecimal("0.00");
    BigDecimal total;
    String erro;

    EstadoPedido(Pedido pedido) {
        this.pedido = pedido;
    }

    ResultadoPedido resultado() {
        return new ResultadoPedido(subtotal, frete, total, erro, etapas);
    }
}
