package com.biblioteca.api.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import com.biblioteca.api.model.enums.StatusEmprestimo;
import com.biblioteca.api.model.enums.TipoRetirada;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;

import jakarta.persistence.*;


@Entity
public class Emprestimo {

    private static final BigDecimal MULTA_DIARIA = new BigDecimal("2.50");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataLocacao;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataPrevistaDevolucao;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataDevolucaoReal;

    private BigDecimal valorLocacao = BigDecimal.ZERO;
    private BigDecimal valorMulta = BigDecimal.ZERO;
    private Integer quantidadeRenovacoes = 0;

    @Enumerated(EnumType.STRING)
    private TipoRetirada tipoRetirada = TipoRetirada.RETIRADA_ONLINE;

    @Enumerated(EnumType.STRING)
    private StatusEmprestimo status = StatusEmprestimo.ATIVO;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    @JsonBackReference("usuario-emprestimos")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "exemplar_id")
    @JsonBackReference("exemplar-emprestimos")
    private Exemplar exemplar;

    public void registrarDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucaoReal = dataDevolucao;
        this.status = StatusEmprestimo.DEVOLVIDO;
        if (this.dataPrevistaDevolucao != null && dataDevolucao.isAfter(this.dataPrevistaDevolucao)) {
            long diasAtraso = ChronoUnit.DAYS.between(this.dataPrevistaDevolucao, dataDevolucao);
            this.valorMulta = MULTA_DIARIA.multiply(BigDecimal.valueOf(diasAtraso));
        }
    }

    public void renovar(int diasExtras) {
        this.dataPrevistaDevolucao = this.dataPrevistaDevolucao.plusDays(diasExtras);
        this.quantidadeRenovacoes++;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataLocacao() { return dataLocacao; }
    public void setDataLocacao(LocalDate dataLocacao) { this.dataLocacao = dataLocacao; }

    public LocalDate getDataPrevistaDevolucao() { return dataPrevistaDevolucao; }
    public void setDataPrevistaDevolucao(LocalDate dataPrevistaDevolucao) { this.dataPrevistaDevolucao = dataPrevistaDevolucao; }

    public LocalDate getDataDevolucaoReal() { return dataDevolucaoReal; }
    public void setDataDevolucaoReal(LocalDate dataDevolucaoReal) { this.dataDevolucaoReal = dataDevolucaoReal; }

    public BigDecimal getValorLocacao() { return valorLocacao; }
    public void setValorLocacao(BigDecimal valorLocacao) { this.valorLocacao = valorLocacao; }

    public BigDecimal getValorMulta() { return valorMulta; }
    public void setValorMulta(BigDecimal valorMulta) { this.valorMulta = valorMulta; }

    public Integer getQuantidadeRenovacoes() { return quantidadeRenovacoes; }
    public void setQuantidadeRenovacoes(Integer quantidadeRenovacoes) { this.quantidadeRenovacoes = quantidadeRenovacoes; }

    public TipoRetirada getTipoRetirada() { return tipoRetirada; }
    public void setTipoRetirada(TipoRetirada tipoRetirada) { this.tipoRetirada = tipoRetirada; }

    public StatusEmprestimo getStatus() { return status; }
    public void setStatus(StatusEmprestimo status) { this.status = status; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Exemplar getExemplar() { return exemplar; }
    public void setExemplar(Exemplar exemplar) { this.exemplar = exemplar; }
}
