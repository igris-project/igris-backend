package com.datamonki.igris.common.feedback;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.common.response.ApiResponse;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_INSTITUICAO', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR')")
    public ResponseEntity<Object> create(@RequestBody FeedbackDto feedbackDto) {
        Feedback feedback = feedbackService.create(feedbackDto);

        ApiResponse<Feedback> response = ApiResponse.success("Feedback criado com sucesso", feedback);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getById(@PathVariable Integer id) {
        Feedback feedback = feedbackService.getById(id);
        ApiResponse<Feedback> response = ApiResponse.success("Feedback encontrado com sucesso", feedback);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getAll() {
        List<Feedback> feedbacks = feedbackService.getAll();
        ApiResponse<List<Feedback>> response = ApiResponse.success("Feedbacks encontrados com sucesso", feedbacks);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> deleteById(@PathVariable Integer id) {
        Feedback feedback = feedbackService.deleteById(id);

        ApiResponse<Feedback> response = ApiResponse.success("Feedback deletado com sucesso", feedback);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER')")
    public ResponseEntity<Object> deleteAll() {
        List<Feedback> feedbacks = feedbackService.deleteAll();
        ApiResponse<List<Feedback>> response = ApiResponse.success("Feedbacks deletados com sucesso", feedbacks);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> update(@PathVariable Integer id, @RequestBody FeedbackDto feedbackDto) {
        Feedback feedback = feedbackService.update(id, feedbackDto);

        ApiResponse<Feedback> response = ApiResponse.success("Feedback atualizado com sucesso", feedback);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @GetMapping("/usuario/{idUsuario}")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR')")
    public ResponseEntity<Object> getByIdUsuario(@PathVariable Long idUsuario) {
        List<Feedback> feedbacks = feedbackService.getByIdUsuario(idUsuario);
        ApiResponse<List<Feedback>> response = ApiResponse.success("Feedbacks encontrados com sucesso", feedbacks);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Endpoints para categorias
    @GetMapping("/categorias")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER', 'ACESSO_COORDENADOR', 'ACESSO_PROFESSOR')")
    public ResponseEntity<Object> getAllCategorias() {
        List<CategoriaFeedback> categorias = feedbackService.getAllCategorias();

        ApiResponse<List<CategoriaFeedback>> response = ApiResponse.success("Categorias encontradas com sucesso", categorias);

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/categorias")
    @PreAuthorize("hasAnyAuthority('ACESSO_MASTER')")
    public ResponseEntity<Object> createCategoria(@RequestBody CategoriaFeedbackDto categoriaDto) {
        CategoriaFeedback categoria = feedbackService.createCategoria(categoriaDto);
        ApiResponse<CategoriaFeedback> response = ApiResponse.success("Categoria criada com sucesso", categoria);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}