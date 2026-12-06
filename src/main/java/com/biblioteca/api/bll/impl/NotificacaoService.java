package com.biblioteca.api.bll.impl;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import com.biblioteca.api.bll.INotificacaoService;
import com.biblioteca.api.dal.EmprestimoRepository;
import com.biblioteca.api.dal.NotificacaoRepository;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Notificacao;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.StatusEmprestimo;
import com.biblioteca.api.model.enums.TipoNotificacao;

@Service
public class NotificacaoService implements INotificacaoService {

    @Autowired
    private NotificacaoRepository notificacaoRepository;

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Override
    public Notificacao enviar(Usuario usuario, String titulo, String mensagem, TipoNotificacao tipo) {
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(usuario);
        notificacao.setTitulo(titulo);
        notificacao.setMensagem(mensagem);
        notificacao.setTipo(tipo);
        notificacao.setLida(false);
        return notificacaoRepository.save(notificacao);
    }

    @Override
    public List<Notificacao> listarPorUsuario(Long usuarioId) {
        return notificacaoRepository.findByUsuarioIdOrderByDataEnvioDesc(usuarioId);
    }

    @Override
    public Notificacao marcarComoLida(Long notificacaoId) {
        Notificacao notificacao = notificacaoRepository.findById(notificacaoId)
                .orElseThrow(() -> new IllegalArgumentException("Notificação não encontrada."));
        notificacao.setLida(true);
        return notificacaoRepository.save(notificacao);
    }

    @Override
    @Scheduled(cron = "0 0 8 * * *")
    public void verificarAlertasAutomaticos() {
        LocalDate hoje = LocalDate.now();
        LocalDate emDoisDias = hoje.plusDays(2);

        List<Emprestimo> proximos = emprestimoRepository
                .findByStatusAndDataPrevistaDevolucao(StatusEmprestimo.ATIVO, emDoisDias);
        for (Emprestimo emp : proximos) {
            enviar(emp.getUsuario(),
                    "Devolução próxima",
                    "O livro '" + emp.getExemplar().getLivro().getTitulo() + "' vence em " + emp.getDataPrevistaDevolucao(),
                    TipoNotificacao.PROXIMIDADE_DEVOLUCAO);
        }

        List<Emprestimo> atrasados = emprestimoRepository
                .findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo.ATIVO, hoje);
        for (Emprestimo emp : atrasados) {
            emp.setStatus(StatusEmprestimo.ATRASADO);
            emprestimoRepository.save(emp);
            enviar(emp.getUsuario(),
                    "Empréstimo em atraso",
                    "O livro '" + emp.getExemplar().getLivro().getTitulo() + "' está atrasado e sujeito a multa diária.",
                    TipoNotificacao.ATRASO);
        }
    }
}