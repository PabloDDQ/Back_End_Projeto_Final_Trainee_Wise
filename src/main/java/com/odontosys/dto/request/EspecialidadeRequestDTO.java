package com.odontosys.dto.request;

import jakarta.validation.constraints.NotBlank;

public class EspecialidadeRequestDTO {

    @NotBlank(message = "Nome é obrigatório")
    private String nome;

    public EspecialidadeRequestDTO() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
