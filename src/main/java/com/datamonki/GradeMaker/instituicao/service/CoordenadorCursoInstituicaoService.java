package com.datamonki.GradeMaker.instituicao.service;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.GradeMaker.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.GradeMaker.instituicao.repository.CoordenadorCursoInstituicaoRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;
import com.datamonki.GradeMaker.instituicao.repository.CoordenacaoRepository;
import com.datamonki.GradeMaker.academico.repository.CursoRepository;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;
import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.exception.ValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class CoordenadorCursoInstituicaoService {

    @Autowired
    private CoordenadorCursoInstituicaoRepository coordenadorCursoInstituicaoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CoordenacaoRepository coordenacaoRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private InstituicaoRepository instituicaoRepository;

    // Método para verificar se o coordenador existe
    private void verificarCoordenador(Integer idCoordenador) {
        if (!usuarioRepository.existsById(idCoordenador)) {
            throw new IdNotFoundException("Não há coordenador registrado com o id: " + idCoordenador + ". Verifique e tente novamente.");
        }
    }

    // Método para verificar se a coordenação, curso e instituição existem
    private void verificarRelacionamentos(CoordenadorCursoInstituicaoDto dto) {
        List<String> messages = new ArrayList<>();

        if (!coordenacaoRepository.existsById(dto.idCoordenacao())) {
            messages.add("Não há coordenação registrada com o id: " + dto.idCoordenacao() + ". Verifique e tente novamente.");
        }
        if (!cursoRepository.existsById(dto.idCurso())) {
            messages.add("Não há curso registrado com o id: " + dto.idCurso() + ". Verifique e tente novamente.");
        }
        if (!instituicaoRepository.existsById(dto.idInstituicao())) {
            messages.add("Não há instituição registrada com o id: " + dto.idInstituicao() + ". Verifique e tente novamente.");
        }
        if (!usuarioRepository.existsById(dto.idUsuario())) {
            messages.add("Não há coordenador registrado com o id: " + dto.idUsuario() + ". Verifique e tente novamente.");
        }

        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    @Transactional
    public ResponseEntity<ApiResponse> save(CoordenadorCursoInstituicaoDto dto) {
        // Verifica os relacionamentos e a existência dos dados
        verificarRelacionamentos(dto);

        CoordenadorCursoInstituicao coordenadorCursoInstituicao = new CoordenadorCursoInstituicao();
        coordenadorCursoInstituicao.setCoordenacao(coordenacaoRepository.findById(dto.idCoordenacao()).get());
        coordenadorCursoInstituicao.setCurso(cursoRepository.findById(dto.idCurso()).get());
        coordenadorCursoInstituicao.setInstituicao(instituicaoRepository.findById(dto.idInstituicao()).get());
        coordenadorCursoInstituicao.setUsuarioCoordenador(usuarioRepository.findById(dto.idUsuario()).get());
        coordenadorCursoInstituicao.setAtivo(dto.ativo());

        coordenadorCursoInstituicaoRepository.save(coordenadorCursoInstituicao);

        return ResponseEntity.ok(new ApiResponse("Coordenador de curso em instituição cadastrado com sucesso!", dto));
    }

    @Transactional
    public ResponseEntity<ApiResponse> saveAll(List<CoordenadorCursoInstituicaoDto> dtos) {
        List<CoordenadorCursoInstituicao> coordenadores = new ArrayList<>();
        for (CoordenadorCursoInstituicaoDto dto : dtos) {
            verificarRelacionamentos(dto);
            CoordenadorCursoInstituicao coordenadorCursoInstituicao = new CoordenadorCursoInstituicao();
            coordenadorCursoInstituicao.setCoordenacao(coordenacaoRepository.findById(dto.idCoordenacao()).get());
            coordenadorCursoInstituicao.setCurso(cursoRepository.findById(dto.idCurso()).get());
            coordenadorCursoInstituicao.setInstituicao(instituicaoRepository.findById(dto.idInstituicao()).get());
            coordenadorCursoInstituicao.setUsuarioCoordenador(usuarioRepository.findById(dto.idUsuario()).get());
            coordenadorCursoInstituicao.setAtivo(dto.ativo());
            coordenadores.add(coordenadorCursoInstituicao);
        }
        coordenadorCursoInstituicaoRepository.saveAll(coordenadores);

        return ResponseEntity.ok(new ApiResponse("Coordenadores de cursos em instituições cadastrados com sucesso!", coordenadores));
    }

    public ResponseEntity<ApiResponse> getAll() {
        List<CoordenadorCursoInstituicao> coordenadores = coordenadorCursoInstituicaoRepository.findAll();
        return ResponseEntity.ok(new ApiResponse("Sucesso! Todos os coordenadores de cursos em instituições retornados.", coordenadores));
    }

    public ResponseEntity<ApiResponse> getByInstituicaoId(Integer instituicaoId) {
        List<CoordenadorCursoInstituicao> coordenadores = coordenadorCursoInstituicaoRepository.findByInstituicaoId(instituicaoId);
        return ResponseEntity.ok(new ApiResponse("Sucesso! Coordenadores de cursos na instituição retornados.", coordenadores));
    }

    @Transactional
    public ResponseEntity<ApiResponse> deleteById(Integer id) {
        coordenadorCursoInstituicaoRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse("Coordenador de curso em instituição deletado com sucesso!", null));
    }
}
