package com.odontosys.dto.response;

import com.odontosys.model.Especialidade;

public class EspecialidadeResponseDTO {

    private Long id;
    private String nome;

    public EspecialidadeResponseDTO() {}

    public static EspecialidadeResponseDTO fromEntity(Especialidade e) {
        EspecialidadeResponseDTO dto = new EspecialidadeResponseDTO();
        dto.setId(e.getId());
        dto.setNome(e.getNome());
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
}
