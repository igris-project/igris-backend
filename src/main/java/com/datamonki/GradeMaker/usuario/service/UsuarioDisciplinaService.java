package com.datamonki.GradeMaker.usuario.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.academico.repository.DisciplinaRepository;
import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.CustomUserDetailService;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.model.Usuario;
import com.datamonki.GradeMaker.usuario.model.UsuarioDisciplina;
import com.datamonki.GradeMaker.usuario.repository.UsuarioDisciplinaRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class UsuarioDisciplinaService {

    @Autowired
    private UsuarioDisciplinaRepository usuarioDisciplinaRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private DisciplinaRepository disciplinaRepository;

    private void verificarIdUsuarioDisciplina(Integer id) {
        if (!usuarioDisciplinaRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possível encontrar UsuarioDisciplina com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdUsuario(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possível encontrar usuário com o Id '" + id + "', verifique e tente novamente");
        }
    }

    private void verificarIdDisciplina(Integer id) {
        if (!disciplinaRepository.existsById(id)) {
            throw new IdNotFoundException("Não foi possível encontrar disciplina com o Id '" + id + "', verifique e tente novamente");
        }
    }

    @Transactional
    public ResponseEntity<ApiResponse> create(UsuarioDisciplinaDto dto) {
        verificarIdUsuario(dto.idUsuario());
        verificarIdDisciplina(dto.idDisciplina());

        UsuarioDisciplina usuarioDisciplina = new UsuarioDisciplina();
        usuarioDisciplina.setUsuario(usuarioRepository.findById(dto.idUsuario()).get());
        usuarioDisciplina.setDisciplina(disciplinaRepository.findById(dto.idDisciplina()).get());
        usuarioDisciplinaRepository.save(usuarioDisciplina);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relação usuário-disciplina criada com sucesso", usuarioDisciplina));
    }

    @Transactional
    public ResponseEntity<ApiResponse> createByUsuarioProfessor(UsuarioDisciplinaDto dto) {
    	UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        verificarIdDisciplina(dto.idDisciplina());

        UsuarioDisciplina usuarioDisciplina = new UsuarioDisciplina();
        usuarioDisciplina.setUsuario(usuarioRepository.findById(usuarioLogado.getId()).get());
        usuarioDisciplina.setDisciplina(disciplinaRepository.findById(dto.idDisciplina()).get());
        usuarioDisciplinaRepository.save(usuarioDisciplina);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relação usuário-disciplina criada com sucesso", usuarioDisciplina));
    }
    
    @Transactional
    public ResponseEntity<ApiResponse> createAllByUsuarioProfessor(List<UsuarioDisciplinaDto> dtos) {
    	UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        
    	List<UsuarioDisciplina> usuarioDisciplinas = new ArrayList<UsuarioDisciplina>();
        for (UsuarioDisciplinaDto dto : dtos) {
        verificarIdDisciplina(dto.idDisciplina());
        
        UsuarioDisciplina usuarioDisciplina = new UsuarioDisciplina();
        usuarioDisciplina.setUsuario(usuarioRepository.findById(usuarioLogado.getId()).get());
        usuarioDisciplina.setDisciplina(disciplinaRepository.findById(dto.idDisciplina()).get());
        usuarioDisciplinas.add(usuarioDisciplina);
        }
        usuarioDisciplinaRepository.saveAll(usuarioDisciplinas);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relação usuário-disciplina criada com sucesso", usuarioLogado.getNome()));     
    }
    
    
    public ResponseEntity<ApiResponse> getAll() {
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Lista de relações usuário-disciplina", lista));
    }

    public ResponseEntity<ApiResponse> getById(Integer id) {
        verificarIdUsuarioDisciplina(id);
        UsuarioDisciplina ud = usuarioDisciplinaRepository.findById(id).get();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relação usuário-disciplina com o id '" + id + "' encontrada com sucesso", ud));
    }

    public ResponseEntity<ApiResponse> findByUsuarioId(Integer idUsuario) {
        verificarIdUsuario(idUsuario);
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findByUsuarioIdUsuario(idUsuario);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relações usuário-disciplina do usuário id '" + idUsuario + "' encontradas com sucesso", lista));
    }



    public ResponseEntity<ApiResponse> deleteAll() {
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findAll();
        usuarioDisciplinaRepository.deleteAll();
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as relações usuário-disciplina foram deletadas com sucesso", lista));
    }

    
    public ResponseEntity<ApiResponse> deleteById(Integer id) {
        verificarIdUsuarioDisciplina(id);
        UsuarioDisciplina ud = usuarioDisciplinaRepository.findById(id).get();
        usuarioDisciplinaRepository.deleteById(id);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Relação usuário-disciplina com o id '" + id + "' foi deletada com sucesso", ud));
    }

    public ResponseEntity<ApiResponse> deleteByUsuarioId(Integer idUsuario) {
        verificarIdUsuario(idUsuario);
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findByUsuarioIdUsuario(idUsuario);
        usuarioDisciplinaRepository.deleteAll(lista);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as relações do usuário com id '" + idUsuario + "' foram deletadas com sucesso", lista));
    }

    public ResponseEntity<ApiResponse> deleteByDisciplinaId(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        // Criar método no repository para buscar por idDisciplina se necessário
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findByDisciplinaIdDisciplina(idDisciplina);
        usuarioDisciplinaRepository.deleteAll(lista);
        return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse("Todas as relações da disciplina com id '" + idDisciplina + "' foram deletadas com sucesso", lista));
    }
    
   
    
    
    
}
