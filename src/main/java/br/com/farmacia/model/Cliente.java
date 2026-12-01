package br.com.farmacia.model;

import java.util.Objects;

public class Cliente {

    public static final int IDADE_MINIMA_IDOSO = 60;

    private final int id;
    private final String nome;
    private final String cpf;
    private final int idade;

    public Cliente(int id, String nome, String cpf, int idade) {
        if (id <= 0) {
            throw new IllegalArgumentException("O ID do cliente deve ser maior que zero.");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("O CPF do cliente é obrigatório.");
        }
        if (idade < 0) {
            throw new IllegalArgumentException("A idade do cliente não pode ser negativa.");
        }

        this.id = id;
        this.nome = nome.trim();
        this.cpf = cpf.trim();
        this.idade = idade;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public int getIdade() {
        return idade;
    }

    public boolean isIdoso() {
        return idade >= IDADE_MINIMA_IDOSO;
    }

    @Override
    public String toString() {
        return String.format("#%d - %s (CPF: %s, %d anos)", id, nome, cpf, idade);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente cliente)) {
            return false;
        }
        return id == cliente.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
