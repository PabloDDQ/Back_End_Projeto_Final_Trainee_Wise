package com.odontosys.dto.response;

public class TokenResponseDTO {

    private String token;
    private String tipo;
    private Long usuarioId;
    private String nome;
    private String email;
    private String perfil;

    public TokenResponseDTO() {
    }

    public TokenResponseDTO(String token, String tipo, Long usuarioId, String nome, String email, String perfil) {
        this.token = token;
        this.tipo = tipo;
        this.usuarioId = usuarioId;
        this.nome = nome;
        this.email = email;
        this.perfil = perfil;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPerfil() {
        return perfil;
    }

    public void setPerfil(String perfil) {
        this.perfil = perfil;
    }
}
