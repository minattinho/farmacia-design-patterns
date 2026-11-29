package br.com.farmacia.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Receita {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String nomeMedico;
    private final String crm;
    private final LocalDate data;

    public Receita(String nomeMedico, String crm, LocalDate data) {
        if (nomeMedico == null || nomeMedico.isBlank()) {
            throw new IllegalArgumentException("O nome do médico é obrigatório.");
        }
        if (crm == null || crm.isBlank() || !possuiNumero(crm)) {
            throw new IllegalArgumentException("O CRM do médico é obrigatório e deve conter números.");
        }
        if (data == null) {
            throw new IllegalArgumentException("A data da receita é obrigatória.");
        }
        if (data.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da receita não pode ser futura.");
        }

        this.nomeMedico = nomeMedico.trim();
        this.crm = crm.trim();
        this.data = data;
    }

    private boolean possuiNumero(String texto) {
        for (char c : texto.toCharArray()) {
            if (Character.isDigit(c)) {
                return true;
            }
        }
        return false;
    }

    public String getNomeMedico() {
        return nomeMedico;
    }

    public String getCrm() {
        return crm;
    }

    public LocalDate getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Médico: " + nomeMedico + " | CRM: " + crm + " | Data: " + data.format(FORMATO_DATA);
    }
}
