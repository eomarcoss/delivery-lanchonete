package br.edu.ufes.delivery.pedido;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Pedido {
    private final List<Item> itens;
    private final Modalidade modalidade;
    private final BigDecimal distanciaKm;

    public Pedido(List<Item> itens, Modalidade modalidade, BigDecimal distanciaKm) {
        List<Item> copiaDosItens = new ArrayList<>();
        for (Item item : itens) {
            copiaDosItens.add(Objects.requireNonNull(item));
        }
        this.itens = Collections.unmodifiableList(copiaDosItens);
        this.modalidade = Objects.requireNonNull(modalidade);
        this.distanciaKm = distanciaKm;
    }

    public List<Item> getItens() {
        return itens;
    }

    public Modalidade getModalidade() {
        return modalidade;
    }

    public BigDecimal getDistanciaKm() {
        return distanciaKm;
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
        HAMBURGUER(1, "Hambúrguer da casa", "Pão, hambúrguer e molho da casa", "25.00"),
        SANDUICHE(2, "Sanduíche vegetariano", "Pão, vegetais e molho da casa", "22.00"),
        BATATA(3, "Batata frita", "Porção individual", "12.00"),
        SUCO(4, "Suco natural", "Copo de 300 ml", "8.00");

        private final int codigo;
        private final String nome;
        private final String descricao;
        private final BigDecimal preco;

        Produto(int codigo, String nome, String descricao, String preco) {
            this.codigo = codigo;
            this.nome = nome;
            this.descricao = descricao;
            this.preco = new BigDecimal(preco);
        }

        public int getCodigo() {
            return codigo;
        }

        public String getDescricao() {
            return descricao;
        }

        public String getNome() {
            return nome;
        }

        public BigDecimal getPreco() {
            return preco;
        }
    }

    public static final class Item {
        private final Produto produto;
        private final int quantidade;

        public Item(Produto produto, int quantidade) {
            this.produto = Objects.requireNonNull(produto);
            this.quantidade = quantidade;
        }

        public Produto getProduto() {
            return produto;
        }

        public int getQuantidade() {
            return quantidade;
        }

        public BigDecimal calcularValor() {
            return produto.getPreco().multiply(BigDecimal.valueOf(quantidade));
        }
    }
}
