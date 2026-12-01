package br.com.farmacia.strategy;

import br.com.farmacia.model.Cliente;

import java.util.Locale;

public class CalculoDescontoIdoso implements EstrategiaCalculo {

    public static final double PERCENTUAL_DESCONTO = 10.0;

    private final Cliente cliente;

    public CalculoDescontoIdoso(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("O cliente é obrigatório para o desconto de idoso.");
        }
        if (!cliente.isIdoso()) {
            throw new IllegalArgumentException(String.format(
                "O desconto de idoso é exclusivo para clientes com %d anos ou mais.",
                Cliente.IDADE_MINIMA_IDOSO
            ));
        }
        this.cliente = cliente;
    }

    public Cliente getCliente() {
        return cliente;
    }

    @Override
    public double calcularTotal(double subtotal) {
        if (subtotal < 0) {
            throw new IllegalArgumentException("O subtotal não pode ser negativo.");
        }
        return subtotal * (1 - PERCENTUAL_DESCONTO / 100);
    }

    @Override
    public String getDescricao() {
        return String.format(
            Locale.forLanguageTag("pt-BR"),
            "Desconto Idoso (%.0f%% para %d anos ou mais)",
            PERCENTUAL_DESCONTO,
            Cliente.IDADE_MINIMA_IDOSO
        );
    }
}
