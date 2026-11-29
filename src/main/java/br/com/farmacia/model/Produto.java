package br.com.farmacia.model;

import java.util.Objects;

public class Produto {

    private final int id;
    private final String nome;
    private final double preco;
    private final boolean exigeReceita;

    public Produto(int id, String nome, double preco) {
        this(id, nome, preco, false);
    }

    public Produto(int id, String nome, double preco, boolean exigeReceita) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID do produto deve ser maior que zero.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (preco < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }

        this.id = id;
        this.nome = nome.trim();
        this.preco = preco;
        this.exigeReceita = exigeReceita;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getPreco() {
        return preco;
    }

    public boolean isExigeReceita() {
        return exigeReceita;
    }

    @Override
    public String toString() {
        String texto = String.format("#%d - %s (R$ %.2f)", id, nome, preco);
        if (exigeReceita) {
            return texto + " [Exige receita]";
        }
        return texto;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Produto produto)) {
            return false;
        }
        return id == produto.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
