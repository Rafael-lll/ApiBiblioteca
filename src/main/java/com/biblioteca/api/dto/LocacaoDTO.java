package com.biblioteca.api.dto;

import com.biblioteca.api.model.enums.TipoRetirada;

public class LocacaoDTO {
    private Long usuarioId;
    private Long livroId;
    private TipoRetirada tipoRetirada;

    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }

    public Long getLivroId() { return livroId; }
    public void setLivroId(Long livroId) { this.livroId = livroId; }

    public TipoRetirada getTipoRetirada() { return tipoRetirada; }
    public void setTipoRetirada(TipoRetirada tipoRetirada) { this.tipoRetirada = tipoRetirada; }
}
