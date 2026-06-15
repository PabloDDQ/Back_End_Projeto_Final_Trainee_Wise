package com.odontosys.dto.response;

import com.odontosys.model.Dentista;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class DentistaResponseDTO {

    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String cro;
    private LocalDateTime dataCriacao;
    private Boolean ativo;
    private List<EspecialidadeResponseDTO> especialidades;

    public DentistaResponseDTO() {
    }

    public static DentistaResponseDTO fromEntity(Dentista d) {
        DentistaResponseDTO dto = new DentistaResponseDTO();
        dto.setId(d.getId());
        dto.setNome(d.getNome());
        dto.setCpf(d.getCpf());
        dto.setEmail(d.getEmail());
        dto.setCro(d.getCro());
        dto.setDataCriacao(d.getDataCriacao());
        dto.setAtivo(d.getAtivo());
        if (d.getEspecialidades() != null) {
            dto.setEspecialidades(
                    d.getEspecialidades().stream()
                            .map(EspecialidadeResponseDTO::fromEntity)
                            .collect(Collectors.toList())
            );
        }
        return dto;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCro() {
        return cro;
    }

    public void setCro(String cro) {
        this.cro = cro;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public List<EspecialidadeResponseDTO> getEspecialidades() {
        return especialidades;
    }

    public void setEspecialidades(List<EspecialidadeResponseDTO> especialidades) {
        this.especialidades = especialidades;
    }
}
