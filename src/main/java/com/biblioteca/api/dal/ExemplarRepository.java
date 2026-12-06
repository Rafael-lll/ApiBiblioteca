package com.biblioteca.api.dal;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.api.model.Exemplar;
import com.biblioteca.api.model.enums.StatusExemplar;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {
    List<Exemplar> findByLivroId(Long livroId);
    Optional<Exemplar> findFirstByLivroIdAndStatus(Long livroId, StatusExemplar status);
    Optional<Exemplar> findByCodigoPatrimonio(String codigoPatrimonio);
    long countByLivroIdAndStatus(Long livroId, StatusExemplar status);
}
