package com.datamonki.igris.common.feedback;

import java.util.List;

public interface FeedbackService {

    Feedback create(FeedbackDto feedbackDto);

    Feedback getById(Integer idFeedback);

    List<Feedback> getAll();

    Feedback update(Integer idFeedback, FeedbackDto feedbackDto);

    Feedback deleteById(Integer idFeedback);

    List<Feedback> deleteAll();

    List<Feedback> getByIdUsuario(Long idUsuario);

    // Métodos para categorias
    List<CategoriaFeedback> getAllCategorias();

    CategoriaFeedback createCategoria(CategoriaFeedbackDto categoriaDto);
}