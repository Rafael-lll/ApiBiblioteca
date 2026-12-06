package com.biblioteca.api.dal;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.api.model.Reserva;
import com.biblioteca.api.model.enums.StatusReserva;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByUsuarioId(Long usuarioId);
    List<Reserva> findByLivroIdAndStatusOrderByDataSolicitacaoAsc(Long livroId, StatusReserva status);
    Optional<Reserva> findFirstByLivroIdAndStatusOrderByDataSolicitacaoAsc(Long livroId, StatusReserva status);
    boolean existsByLivroIdAndStatus(Long livroId, StatusReserva status);
}
