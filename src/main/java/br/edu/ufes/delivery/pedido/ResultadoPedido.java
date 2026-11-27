package br.edu.ufes.delivery.pedido;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class ResultadoPedido {
    private final BigDecimal subtotal;
    private final BigDecimal frete;
    private final BigDecimal total;
    private final String erro;
    private final List<Etapa> etapas;

    public ResultadoPedido(BigDecimal subtotal, BigDecimal frete, BigDecimal total,
            String erro, List<Etapa> etapas) {
        this.subtotal = subtotal;
        this.frete = frete;
        this.total = total;
        this.erro = erro;

        List<Etapa> copiaDasEtapas = new ArrayList<>();
        for (Etapa etapa : etapas) {
            copiaDasEtapas.add(Objects.requireNonNull(etapa));
        }
        this.etapas = Collections.unmodifiableList(copiaDasEtapas);
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getFrete() {
        return frete;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public String getErro() {
        return erro;
    }

    public List<Etapa> getEtapas() {
        return etapas;
    }

    public boolean aprovado() {
        return erro == null;
    }

    public static final class Etapa {
        private final String canal;
        private final String filtro;
        private final String entrada;
        private final String saida;

        public Etapa(String canal, String filtro, String entrada, String saida) {
            this.canal = canal;
            this.filtro = filtro;
            this.entrada = entrada;
            this.saida = saida;
        }

        public String getCanal() {
            return canal;
        }

        public String getFiltro() {
            return filtro;
        }

        public String getEntrada() {
            return entrada;
        }

        public String getSaida() {
            return saida;
        }
    }
}
