package br.edu.ufes.delivery.pedido;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public record Pedido(List<Item> itens, Modalidade modalidade, BigDecimal distanciaKm) {
    public Pedido {
        itens = List.copyOf(itens);
        Objects.requireNonNull(modalidade);
    }

    public enum Modalidade {
        ENTREGA("Entrega"),
        RETIRADA("Retirada");

        private final String descricao;

        Modalidade(String descricao) {
            this.descricao = descricao;
        }

        @Override
        public String toString() {
            return descricao;
        }
    }

    public enum Produto {
        HAMBURGUER("Hambúrguer da casa", "25.00"),
        SANDUICHE("Sanduíche vegetariano", "22.00"),
        BATATA("Batata frita", "12.00"),
        SUCO("Suco natural", "8.00");

        private final String nome;
        private final BigDecimal preco;

        Produto(String nome, String preco) {
            this.nome = nome;
            this.preco = new BigDecimal(preco);
        }

        public String nome() {
            return nome;
        }

        public BigDecimal preco() {
            return preco;
        }
    }

    public record Item(Produto produto, int quantidade) {
        public Item {
            Objects.requireNonNull(produto);
        }

        public BigDecimal valor() {
            return produto.preco().multiply(BigDecimal.valueOf(quantidade));
        }
    }
}
