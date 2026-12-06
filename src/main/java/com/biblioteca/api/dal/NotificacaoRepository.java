package com.biblioteca.api.dal;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.biblioteca.api.model.Notificacao;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {
    List<Notificacao> findByUsuarioIdOrderByDataEnvioDesc(Long usuarioId);
    List<Notificacao> findByUsuarioIdAndLidaFalseOrderByDataEnvioDesc(Long usuarioId);
}
