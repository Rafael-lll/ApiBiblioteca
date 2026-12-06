package com.biblioteca.api.model;

import java.util.ArrayList;
import java.util.List;

import com.biblioteca.api.model.enums.StatusExemplar;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

@Entity
public class Exemplar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String codigoPatrimonio;

    @Enumerated(EnumType.STRING)
    private StatusExemplar status = StatusExemplar.DISPONIVEL;

    @ManyToOne
    @JoinColumn(name = "livro_id")
    @JsonBackReference("livro-exemplares")
    private Livro livro;

    @OneToMany(mappedBy = "exemplar")
    @JsonManagedReference("exemplar-emprestimos")
    private List<Emprestimo> emprestimos = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigoPatrimonio() { return codigoPatrimonio; }
    public void setCodigoPatrimonio(String codigoPatrimonio) { this.codigoPatrimonio = codigoPatrimonio; }

    public StatusExemplar getStatus() { return status; }
    public void setStatus(StatusExemplar status) { this.status = status; }

    public Livro getLivro() { return livro; }
    public void setLivro(Livro livro) { this.livro = livro; }

    public List<Emprestimo> getEmprestimos() { return emprestimos; }
    public void setEmprestimos(List<Emprestimo> emprestimos) { this.emprestimos = emprestimos; }
}