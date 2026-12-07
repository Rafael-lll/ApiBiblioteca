package com.biblioteca.api.bll.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.biblioteca.api.bll.IReservaService;
import com.biblioteca.api.dal.ExemplarRepository;
import com.biblioteca.api.dal.LivroRepository;
import com.biblioteca.api.dal.ReservaRepository;
import com.biblioteca.api.dal.UsuarioRepository;
import com.biblioteca.api.model.Livro;
import com.biblioteca.api.model.Reserva;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.StatusExemplar;
import com.biblioteca.api.model.enums.StatusReserva;

@Service
public class ReservaService implements IReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private LivroRepository livroRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Override
    public Reserva solicitarReserva(Long usuarioId, Long livroId) {
        long disponiveis = exemplarRepository.countByLivroIdAndStatus(livroId, StatusExemplar.DISPONIVEL);
        if (disponiveis > 0) {
            throw new IllegalStateException("Há exemplares disponíveis para locação imediata; não é necessário reservar.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado."));

        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setLivro(livro);
        reserva.setStatus(StatusReserva.AGUARDANDO);
        return reservaRepository.save(reserva);
    }

    @Override
    public List<Reserva> listarPorUsuario(Long usuarioId) {
        return reservaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    public List<Reserva> listarFilaDoLivro(Long livroId) {
        return reservaRepository.findByLivroIdAndStatusOrderByDataSolicitacaoAsc(livroId, StatusReserva.AGUARDANDO);
    }

    @Override
    public Reserva cancelarReserva(Long reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new IllegalArgumentException("Reserva não encontrada."));
        reserva.setStatus(StatusReserva.CANCELADA);
        return reservaRepository.save(reserva);
    }
}
