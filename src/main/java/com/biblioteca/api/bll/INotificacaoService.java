package com.biblioteca.api.bll;

import java.util.List;

import com.biblioteca.api.model.Notificacao;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.TipoNotificacao;


public interface INotificacaoService {
    Notificacao enviar(Usuario usuario, String titulo, String mensagem, TipoNotificacao tipo);
    List<Notificacao> listarPorUsuario(Long usuarioId);
    Notificacao marcarComoLida(Long notificacaoId);
    void verificarAlertasAutomaticos();
}