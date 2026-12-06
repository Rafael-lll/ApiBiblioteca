package com.biblioteca.api.bll.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biblioteca.api.bll.IRelatorioService;
import com.biblioteca.api.dal.EmprestimoRepository;
import com.biblioteca.api.dal.UsuarioRepository;
import com.biblioteca.api.dto.RelatorioLivroDTO;
import com.biblioteca.api.model.Emprestimo;
import com.biblioteca.api.model.Usuario;
import com.biblioteca.api.model.enums.StatusEmprestimo;

@Service
public class RelatorioService implements IRelatorioService {

    @Autowired
    private EmprestimoRepository emprestimoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<RelatorioLivroDTO> livrosMaisAlugados() {
        List<Object[]> resultados = emprestimoRepository.buscarLivrosMaisAlugados();
        List<RelatorioLivroDTO> relatorio = new ArrayList<>();

        for (Object[] linha : resultados) {
            String titulo = (String) linha[0];
            Long total = ((Number) linha[1]).longValue();
            relatorio.add(new RelatorioLivroDTO(titulo, total));
        }
        return relatorio;
    }

    @Override
    public List<Usuario> usuariosAtivos() {
        return usuarioRepository.findByAtivoTrue();
    }

    @Override
    public List<Emprestimo> inadimplentes() {
        return emprestimoRepository
                .findByStatusAndDataPrevistaDevolucaoBefore(StatusEmprestimo.ATIVO, LocalDate.now());
    }

    @Override
    public List<Emprestimo> movimentacaoAcervo(LocalDate inicio, LocalDate fim) {
        return emprestimoRepository.findByDataLocacaoBetween(inicio, fim);
    }
}
