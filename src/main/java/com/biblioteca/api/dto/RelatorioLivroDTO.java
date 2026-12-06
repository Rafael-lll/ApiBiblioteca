package com.biblioteca.api.dto;

public class RelatorioLivroDTO {

    private String titulo;
    private Long totalLocacoes;

    public RelatorioLivroDTO(String titulo, Long totalLocacoes) {
        this.titulo = titulo;
        this.totalLocacoes = totalLocacoes;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public Long getTotalLocacoes() { return totalLocacoes; }
    public void setTotalLocacoes(Long totalLocacoes) { this.totalLocacoes = totalLocacoes; }
}
