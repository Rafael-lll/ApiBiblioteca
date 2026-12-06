package com.biblioteca.api.bll;

import java.util.List;

import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.enums.TipoRetirada;

public interface IEmprestimoService {
    Emprestimo solicitarLocacao(Long usuarioId, Long livroId, TipoRetirada tipoRetirada);
    Emprestimo renovarEmprestimo(Long emprestimoId);
    Emprestimo registrarDevolucao(Long emprestimoId);
    List<Emprestimo> listarTodos();
    List<Emprestimo> listarPorUsuario(Long usuarioId);
}
