package com.datamonki.igris.instituicao.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.repository.CursoRepository;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.dto.CoordenadorCursoInstituicaoDto;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.CoordenadorCursoInstituicaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.instituicao.service.CoordenadorCursoInstituicaoService;
import com.datamonki.igris.usuario.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class CoordenadorCursoInstituicaoServiceImpl implements CoordenadorCursoInstituicaoService {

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

    /**
     * Verifica se as entidades referenciadas pelo DTO existem no banco.
     */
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
        // CORRIGIDO: Usa Long para verificar idUsuario
        if (!usuarioRepository.existsById(dto.idUsuario())) { 
            messages.add("Não há usuário registrado com o id: " + dto.idUsuario() + ". Verifique e tente novamente.");
        }
        if (dto.ativo() == null) {
            messages.add("O status 'ativo' não pode ser nulo.");
        }

        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }
    
    /**
     * Verifica se um vínculo com o ID especificado existe.
     */
     private void verificarIdVinculo(Integer id) {
         if (!coordenadorCursoInstituicaoRepository.existsById(id)) {
             throw new IdNotFoundException("Não foi possível encontrar o vínculo com o id: " + id);
         }
     }

    @Override
    @Transactional
    public CoordenadorCursoInstituicao createVinculo(CoordenadorCursoInstituicaoDto dto) {
        verificarRelacionamentos(dto);

        CoordenadorCursoInstituicao vinculo = new CoordenadorCursoInstituicao();
        vinculo.setCoordenacao(coordenacaoRepository.findById(dto.idCoordenacao()).get());
        vinculo.setCurso(cursoRepository.findById(dto.idCurso()).get());
        vinculo.setInstituicao(instituicaoRepository.findById(dto.idInstituicao()).get());
        vinculo.setUsuario(usuarioRepository.findById(dto.idUsuario()).get()); 
        vinculo.setAtivo(dto.ativo());

        return coordenadorCursoInstituicaoRepository.save(vinculo);
    }

    @Override
    @Transactional
    public List<CoordenadorCursoInstituicao> createAllVinculos(List<CoordenadorCursoInstituicaoDto> dtos) {
        List<CoordenadorCursoInstituicao> vinculos = new ArrayList<>();
        for (CoordenadorCursoInstituicaoDto dto : dtos) {
            vinculos.add(createVinculo(dto)); 
        }
        return vinculos;
    }

    @Override
    public List<CoordenadorCursoInstituicao> getAllVinculos() {
        return coordenadorCursoInstituicaoRepository.findAll();
    }

    @Override
    public List<CoordenadorCursoInstituicao> getVinculosByInstituicaoId(Integer idInstituicao) {
        if (!instituicaoRepository.existsById(idInstituicao)) {
             throw new IdNotFoundException("Instituição com o ID " + idInstituicao + " não encontrada");
        }
        return coordenadorCursoInstituicaoRepository.findByInstituicaoId(idInstituicao);
    }

    @Override
    public List<CoordenadorCursoInstituicao> getVinculosByUsuarioIdAndInstituicaoId(Long idUsuario, Integer idInstituicao) {
        if (!instituicaoRepository.existsById(idInstituicao)) {
             throw new IdNotFoundException("Instituição com o ID " + idInstituicao + " não encontrada");
        }
        if (!usuarioRepository.existsById(idUsuario)) {
             throw new IdNotFoundException("Usuário com o ID " + idUsuario + " não encontrado");
        }
        return coordenadorCursoInstituicaoRepository.findByUsuarioIdAndInstituicaoId(idUsuario, idInstituicao);
    }

    @Override
    @Transactional
    public CoordenadorCursoInstituicao deleteVinculoById(Integer id) {
         verificarIdVinculo(id);
         CoordenadorCursoInstituicao vinculo = coordenadorCursoInstituicaoRepository.findById(id).get();
         coordenadorCursoInstituicaoRepository.deleteById(id);
         return vinculo;
    }
}
