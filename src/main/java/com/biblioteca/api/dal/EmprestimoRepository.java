package com.biblioteca.api.dal;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.enums.StatusEmprestimo;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    List<Emprestimo> findByUsuarioId(Long usuarioId);
    List<Emprestimo> findByStatus(StatusEmprestimo status);
    List<Emprestimo> findByStatusAndDataPrevistaDevolucao(StatusEmprestimo status, LocalDate data);
    List<Emprestimo> findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo status, LocalDate data);
    List<Emprestimo> findByDataLocacaoBetween(LocalDate inicio, LocalDate fim);

    @Query("SELECT e.exemplar.livro.titulo, COUNT(e) FROM Emprestimo e " +
           "GROUP BY e.exemplar.livro.id, e.exemplar.livro.titulo " +
           "ORDER BY COUNT(e) DESC")
    List<Object[]> buscarLivrosMaisAlugados();
}
