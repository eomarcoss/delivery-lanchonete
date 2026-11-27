package br.edu.ufes.delivery.fluxo;

import java.math.BigDecimal;
import java.math.RoundingMode;

final class Frete {
    private static final BigDecimal LIMITE_FIXO = new BigDecimal("3");
    private static final BigDecimal TARIFA_BASE = new BigDecimal("5.00");
    private static final BigDecimal TARIFA_POR_KM = new BigDecimal("2.00");

    private Frete() {
    }

    static Regra regraPara(BigDecimal distanciaKm) {
        return distanciaKm.compareTo(LIMITE_FIXO) <= 0 ? new TarifaFixa() : new TarifaPorDistancia();
    }

    interface Regra {
        BigDecimal calcular(BigDecimal distanciaKm);

        String nome();
    }

    private static final class TarifaFixa implements Regra {
        @Override
        public BigDecimal calcular(BigDecimal distanciaKm) {
            return TARIFA_BASE;
        }

        @Override
        public String nome() {
            return "tarifa fixa";
        }
    }

    private static final class TarifaPorDistancia implements Regra {
        @Override
        public BigDecimal calcular(BigDecimal distanciaKm) {
            return TARIFA_BASE.add(distanciaKm.subtract(LIMITE_FIXO).multiply(TARIFA_POR_KM))
                    .setScale(2, RoundingMode.HALF_UP);
        }

        @Override
        public String nome() {
            return "tarifa por distância";
        }
    }
}
