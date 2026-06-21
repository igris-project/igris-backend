package com.datamonki.igris.common.feedback.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.feedback.*;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CategoriaFeedbackRepository categoriaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private void verificar(FeedbackDto feedbackDto) {
        List<String> messages = new ArrayList<>();

        if (feedbackDto.descricao() == null || feedbackDto.descricao().isBlank()) {
            messages.add("A descrição não pode estar vazia");
        } else if (feedbackDto.descricao().length() < 10 || feedbackDto.descricao().length() > 500) {
            messages.add("A descrição deve ter entre 10 e 500 caracteres");
        }

        if (feedbackDto.categoriaIds() == null || feedbackDto.categoriaIds().isEmpty()) {
            messages.add("Pelo menos uma categoria deve ser selecionada");
        } else {
            List<CategoriaFeedback> categorias = categoriaRepository.findAllById(feedbackDto.categoriaIds());
            if (categorias.size() != feedbackDto.categoriaIds().size()) {
                messages.add("Uma ou mais categorias não foram encontradas");
            }
        }

        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    private void verificarCategoria(CategoriaFeedbackDto categoriaDto) {
        List<String> messages = new ArrayList<>();

        if (categoriaDto.nome() == null || categoriaDto.nome().isBlank()) {
            messages.add("O nome da categoria não pode estar vazio");
        } else if (categoriaDto.nome().length() < 3 || categoriaDto.nome().length() > 100) {
            messages.add("O nome da categoria deve ter entre 3 e 100 caracteres");
        }

        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    private void verificarId(Integer id) {
        if (!feedbackRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possível encontrar feedback com o ID '" + id + "', verifique e tente novamente");
        }
    }

    @Override
    @Transactional
    public Feedback create(FeedbackDto feedbackDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        verificar(feedbackDto);

        Usuario usuario = usuarioRepository.findByLogin(usuarioLogado.getLogin()).get();
        List<CategoriaFeedback> categorias = categoriaRepository.findAllById(feedbackDto.categoriaIds());

        Feedback feedback = new Feedback();
        feedback.setDescricao(feedbackDto.descricao());
        feedback.setUsuario(usuario);
        feedback.setCategorias(categorias);

        feedbackRepository.save(feedback);

        return feedback;
    }

    @Override
    @Transactional
    public List<Feedback> getAll() {
        List<Feedback> feedbacks = feedbackRepository.findAll();
        // Força carregamento dos relacionamentos LAZY antes de fechar a sessão
        feedbacks.forEach(f -> {
            if (f.getUsuario() != null) f.getUsuario().getNome();
            if (f.getCategorias() != null) f.getCategorias().size();
        });
        return feedbacks;
    }

    @Override
    @Transactional
    public Feedback getById(Integer idFeedback) {
        verificarId(idFeedback);
        Feedback feedback = feedbackRepository.findById(idFeedback).get();
        // Força carregamento dos relacionamentos LAZY
        if (feedback.getUsuario() != null) feedback.getUsuario().getNome();
        if (feedback.getCategorias() != null) feedback.getCategorias().size();
        return feedback;
    }

    @Override
    @Transactional
    public Feedback update(Integer idFeedback, FeedbackDto feedbackDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        verificar(feedbackDto);
        verificarId(idFeedback);

        Usuario usuario = usuarioRepository.findByLogin(usuarioLogado.getLogin()).get();
        List<CategoriaFeedback> categorias = categoriaRepository.findAllById(feedbackDto.categoriaIds());

        Feedback feedback = feedbackRepository.findById(idFeedback).get();
        feedback.setDescricao(feedbackDto.descricao());
        feedback.setUsuario(usuario);
        feedback.setCategorias(categorias);

        feedbackRepository.save(feedback);

        return feedback;
    }

    @Override
    @Transactional
    public Feedback deleteById(Integer idFeedback) {
        verificarId(idFeedback);

        Feedback feedback = feedbackRepository.findById(idFeedback).get();
        feedbackRepository.deleteById(idFeedback);

        return feedback;
    }

    @Override
    @Transactional
    public List<Feedback> deleteAll() {
        List<Feedback> feedbacks = feedbackRepository.findAll();
        feedbackRepository.deleteAll();

        return feedbacks;
    }

    @Override
    public List<Feedback> getByIdUsuario(Long idUsuario) {
        return feedbackRepository.findByUsuarioId(idUsuario);
    }

    @Override
    public List<CategoriaFeedback> getAllCategorias() {
        return categoriaRepository.findAll();
    }

    @Override
    @Transactional
    public CategoriaFeedback createCategoria(CategoriaFeedbackDto categoriaDto) {
        verificarCategoria(categoriaDto);

        CategoriaFeedback categoria = new CategoriaFeedback();
        categoria.setNome(categoriaDto.nome());
        categoria.setDescricao(categoriaDto.descricao());

        categoriaRepository.save(categoria);

        return categoria;
    }
}