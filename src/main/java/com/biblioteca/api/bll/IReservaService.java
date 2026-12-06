package com.biblioteca.api.bll;

import java.util.List;

import com.biblioteca.api.model.Reserva;

public interface IReservaService {
    Reserva solicitarReserva(Long usuarioId, Long livroId);
    List<Reserva> listarPorUsuario(Long usuarioId);
    List<Reserva> listarFilaDoLivro(Long livroId);
    Reserva cancelarReserva(Long reservaId);
}
