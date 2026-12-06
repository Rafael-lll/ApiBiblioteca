package com.biblioteca.api.bll.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.biblioteca.api.bll.IEmprestimoService;
import com.biblioteca.api.bll.INotificacaoService;
import com.biblioteca.api.dal.EmprestimoRepository;
import com.biblioteca.api.dal.ExemplarRepository;
import com.biblioteca.api.dal.ReservaRepository;
import com.biblioteca.api.dal.UsuarioRepository;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Exemplar;
import com.biblioteca.api.model.Reserva;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.StatusEmprestimo;
import com.biblioteca.api.model.enums.StatusExemplar;
import com.biblioteca.api.model.enums.StatusReserva;
import com.biblioteca.api.model.enums.TipoNotificacao;
import com.biblioteca.api.model.enums.TipoRetirada;

@Service
public class EmprestimoService implements IEmprestimoService {

    private static final int PRAZO_PADRAO_DIAS = 7;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private ExemplarRepository exemplarRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private INotificacaoService notificacaoService;

    @Override
    @Transactional
    public Emprestimo solicitarLocacao(Long usuarioId, Long livroId, TipoRetirada tipoRetirada) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        Exemplar exemplar = exemplarRepository
                .findFirstByLivroIdAndStatus(livroId, StatusExemplar.DISPONIVEL)
                .orElseThrow(() -> new IllegalStateException("Nenhum exemplar disponível. Solicite uma reserva."));

        exemplar.setStatus(StatusExemplar.ALUGADO);
        exemplarRepository.save(exemplar);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setUsuario(usuario);
        emprestimo.setExemplar(exemplar);
        emprestimo.setDataLocacao(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(PRAZO_PADRAO_DIAS));
        emprestimo.setValorLocacao(exemplar.getLivro().getValorLocacao());
        emprestimo.setTipoRetirada(tipoRetirada != null ? tipoRetirada : TipoRetirada.RETIRADA_ONLINE);
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        Emprestimo salvo = emprestimoRepository.save(emprestimo);

        notificacaoService.enviar(
                usuario,
                "Locação confirmada",
                "Você alugou '" + exemplar.getLivro().getTitulo() + "'. Devolução até " + salvo.getDataPrevistaDevolucao(),
                TipoNotificacao.CONFIRMACAO_LOCACAO);

        return salvo;
    }

    @Override
    @Transactional
    public Emprestimo renovarEmprestimo(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));

        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new IllegalStateException("Apenas empréstimos ativos podem ser renovados.");
        }

        Long livroId = emprestimo.getExemplar().getLivro().getId();
        boolean temReservaPendente = reservaRepository.existsByLivroIdAndStatus(livroId, StatusReserva.AGUARDANDO);
        if (temReservaPendente) {
            throw new IllegalStateException("Renovação bloqueada: existem reservas pendentes para este livro.");
        }

        emprestimo.renovar(PRAZO_PADRAO_DIAS);
        return emprestimoRepository.save(emprestimo);
    }

    @Override
    @Transactional
    public Emprestimo registrarDevolucao(Long emprestimoId) {
        Emprestimo emprestimo = emprestimoRepository.findById(emprestimoId)
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new IllegalStateException("Este empréstimo já foi devolvido.");
        }

        emprestimo.registrarDevolucao(LocalDate.now());
        Exemplar exemplar = emprestimo.getExemplar();
        Long livroId = exemplar.getLivro().getId();

        Optional<Reserva> proximaReserva = reservaRepository
                .findFirstByLivroIdAndStatusOrderByDataSolicitacaoAsc(livroId, StatusReserva.AGUARDANDO);

        if (proximaReserva.isPresent()) {
            Reserva reserva = proximaReserva.get();
            reserva.setStatus(StatusReserva.DISPONIVEL);
            reservaRepository.save(reserva);

            exemplar.setStatus(StatusExemplar.RESERVADO);
            notificacaoService.enviar(
                    reserva.getUsuario(),
                    "Livro reservado disponível!",
                    "O livro '" + exemplar.getLivro().getTitulo() + "' foi devolvido e está disponível para você.",
                    TipoNotificacao.RESERVA_DISPONIVEL);
        } else {
            exemplar.setStatus(StatusExemplar.DISPONIVEL);
        }

        exemplarRepository.save(exemplar);
        return emprestimoRepository.save(emprestimo);
    }

    @Override
    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAll();
    }

    @Override
    public List<Emprestimo> listarPorUsuario(Long usuarioId) {
        return emprestimoRepository.findByUsuarioId(usuarioId);
    }
}