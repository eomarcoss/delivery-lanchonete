package br.edu.ufes.delivery.pedido;

import java.math.BigDecimal;
import java.util.List;

public record ResultadoPedido(
        BigDecimal subtotal, BigDecimal frete, BigDecimal total, String erro, List<Etapa> etapas) {

    public ResultadoPedido {
        etapas = List.copyOf(etapas);
    }

    public boolean aprovado() {
        return erro == null;
    }

    public record Etapa(String canal, String filtro, String entrada, String saida) {
    }
}
