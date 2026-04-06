package com.datamonki.igris.usuario.service.impl;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.repository.DisciplinaRepository;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioDisciplinaDto;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.UsuarioDisciplinaService;

import jakarta.transaction.Transactional;

@Service
public class UsuarioDisciplinaServiceImpl implements UsuarioDisciplinaService {

    private final UsuarioDisciplinaRepository usuarioDisciplinaRepository;
    private final UsuarioRepository usuarioRepository;
    private final DisciplinaRepository disciplinaRepository;

    @Autowired
    public UsuarioDisciplinaServiceImpl(UsuarioDisciplinaRepository usuarioDisciplinaRepository,
                                        UsuarioRepository usuarioRepository,
                                        DisciplinaRepository disciplinaRepository) {
        this.usuarioDisciplinaRepository = usuarioDisciplinaRepository;
        this.usuarioRepository = usuarioRepository;
        this.disciplinaRepository = disciplinaRepository;
    }

    /**
     * Verifica se um vínculo UsuarioDisciplina existe pelo ID.
     * @param id O ID do vínculo (Integer).
     * @throws IdNotFoundException Se o vínculo não for encontrado.
     */
    private void verificarIdUsuarioDisciplina(Integer id) {
        if (id == null || !usuarioDisciplinaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possível encontrar Vínculo Usuário-Disciplina com o Id '" + id + "'.");
        }
    }

    /**
     * Verifica se um Usuário existe pelo ID.
     * @param id O ID do usuário (Long).
     * @throws IdNotFoundException Se o usuário não for encontrado.
     */
    private void verificarIdUsuario(Long id) {
        if (id == null || !usuarioRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possível encontrar usuário com o Id '" + id + "'.");
        }
    }

    /**
     * Verifica se uma Disciplina existe pelo ID.
     * @param id O ID da disciplina (Integer).
     * @throws IdNotFoundException Se a disciplina não for encontrada.
     */
    private void verificarIdDisciplina(Integer id) {
        if (id == null || !disciplinaRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não foi possível encontrar disciplina com o Id '" + id + "'.");
        }
    }

    /**
     * Valida se a combinação usuário + disciplina já existe no banco.
     * @param idUsuario ID do usuário (Long).
     * @param idDisciplina ID da disciplina (Integer).
     * @throws ValidationException Se o vínculo já existir.
     */
    private void verificarDuplicidadeBanco(Long idUsuario, Integer idDisciplina) {
        Optional<UsuarioDisciplina> existente = usuarioDisciplinaRepository.findByUsuarioIdUsuarioAndDisciplinaIdDisciplina(idUsuario, idDisciplina);
        if (existente.isPresent()) {
            throw new ValidationException(List.of("Este vínculo entre usuário ("+idUsuario+") e disciplina ("+idDisciplina+") já existe."));
        }
    }

    @Override
    @Transactional
    public UsuarioDisciplina createVinculo(UsuarioDisciplinaDto dto) {
        verificarIdUsuario(dto.idUsuario());
        verificarIdDisciplina(dto.idDisciplina());
        verificarDuplicidadeBanco(dto.idUsuario(), dto.idDisciplina());

        UsuarioDisciplina usuarioDisciplina = new UsuarioDisciplina();
        usuarioDisciplina.setUsuario(usuarioRepository.getReferenceById(dto.idUsuario()));
        usuarioDisciplina.setDisciplina(disciplinaRepository.getReferenceById(dto.idDisciplina()));
        return usuarioDisciplinaRepository.save(usuarioDisciplina);
    }

    @Override
    @Transactional
    public UsuarioDisciplina createVinculoByProfessorLogado(UsuarioDisciplinaDto dto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        Long idUsuarioLogado = usuarioLogado.getId();
        Integer idDisciplina = dto.idDisciplina();

        verificarIdUsuario(idUsuarioLogado);
        verificarIdDisciplina(idDisciplina);
        verificarDuplicidadeBanco(idUsuarioLogado, idDisciplina);

        UsuarioDisciplina usuarioDisciplina = new UsuarioDisciplina();
        usuarioDisciplina.setUsuario(usuarioRepository.getReferenceById(idUsuarioLogado));
        usuarioDisciplina.setDisciplina(disciplinaRepository.getReferenceById(idDisciplina));
        return usuarioDisciplinaRepository.save(usuarioDisciplina);
    }

    @Override
    @Transactional
    public List<UsuarioDisciplina> createAllVinculosByProfessorLogado(List<UsuarioDisciplinaDto> dtos) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        Long idUsuarioLogado = usuarioLogado.getId();
        verificarIdUsuario(idUsuarioLogado);

        // 1. Deleta todos os vínculos anteriores deste usuário
        deleteVinculosByUsuarioId(idUsuarioLogado);

        // 2. Cria os novos vínculos
        List<UsuarioDisciplina> novosVinculos = new ArrayList<>();
        List<String> erros = new ArrayList<>();
        Set<Integer> disciplinasNaLista = new HashSet<>();

        Usuario usuarioRef = usuarioRepository.getReferenceById(idUsuarioLogado);

        for (UsuarioDisciplinaDto dto : dtos) {
            Integer idDisciplina = dto.idDisciplina();

            if (idDisciplina == null || !disciplinasNaLista.add(idDisciplina)) {
                 erros.add("Disciplina com ID " + idDisciplina + " duplicada ou nula na lista fornecida.");
                 continue;
            }

            try {
                verificarIdDisciplina(idDisciplina);

                UsuarioDisciplina vinculo = new UsuarioDisciplina();
                vinculo.setUsuario(usuarioRef);
                vinculo.setDisciplina(disciplinaRepository.getReferenceById(idDisciplina));
                novosVinculos.add(vinculo);

            } catch (IdNotFoundException e) {
                erros.add(e.getMessage());
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidationException(erros);
        }

        return usuarioDisciplinaRepository.saveAll(novosVinculos);
    }
    
    @Override
    @Transactional
    public List<UsuarioDisciplina> createAllVinculosByCoordenador(List<UsuarioDisciplinaDto> dtos) {
        if (dtos == null || dtos.isEmpty()) {
            return new ArrayList<>();
        }

        // Pega o ID do usuário do primeiro item (assume que todos são do mesmo usuário)
        Long idUsuario = dtos.get(0).idUsuario();
        verificarIdUsuario(idUsuario);

        // 1. Deleta todos os vínculos anteriores deste usuário
        deleteVinculosByUsuarioId(idUsuario);

        // 2. Cria os novos vínculos
        List<UsuarioDisciplina> novosVinculos = new ArrayList<>();
        List<String> erros = new ArrayList<>();
        Set<Integer> disciplinasNaLista = new HashSet<>();

        Usuario usuarioRef = usuarioRepository.getReferenceById(idUsuario);

        for (UsuarioDisciplinaDto dto : dtos) {
            if (!idUsuario.equals(dto.idUsuario())) {
                erros.add("Inconsistência: A lista contém IDs de usuários diferentes. Apenas um usuário ("+idUsuario+") pode ser atualizado por vez.");
                throw new ValidationException(erros);
            }

            Integer idDisciplina = dto.idDisciplina();

            if (idDisciplina == null || !disciplinasNaLista.add(idDisciplina)) {
                 erros.add("Disciplina com ID " + idDisciplina + " duplicada ou nula na lista fornecida.");
                 continue;
            }

            try {
                verificarIdDisciplina(idDisciplina);

                UsuarioDisciplina vinculo = new UsuarioDisciplina();
                vinculo.setUsuario(usuarioRef);
                vinculo.setDisciplina(disciplinaRepository.getReferenceById(idDisciplina));
                novosVinculos.add(vinculo);

            } catch (IdNotFoundException e) {
                erros.add(e.getMessage());
            }
        }

        if (!erros.isEmpty()) {
            throw new ValidationException(erros);
        }

        return usuarioDisciplinaRepository.saveAll(novosVinculos);
    }


    @Override
    public List<UsuarioDisciplina> getAllVinculos() {
        return usuarioDisciplinaRepository.findAll();
    }

    @Override
    public UsuarioDisciplina getVinculoById(Integer id) {
        verificarIdUsuarioDisciplina(id);
        return usuarioDisciplinaRepository.findById(id).get();
    }

    @Override
    public List<UsuarioDisciplina> getVinculosByUsuarioId(Long idUsuario) {
        verificarIdUsuario(idUsuario);
        return usuarioDisciplinaRepository.findByUsuarioIdUsuario(idUsuario);
    }

    @Override
    @Transactional
    public List<UsuarioDisciplina> deleteAllVinculos() {
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findAll();
        if (!lista.isEmpty()) {
            usuarioDisciplinaRepository.deleteAll();
            usuarioDisciplinaRepository.flush();
        }
        return lista;
    }

    @Override
    @Transactional
    public UsuarioDisciplina deleteVinculoById(Integer id) {
        UsuarioDisciplina ud = getVinculoById(id);
        usuarioDisciplinaRepository.deleteById(id);
        usuarioDisciplinaRepository.flush();
        return ud;
    }

    @Override
    @Transactional
    public List<UsuarioDisciplina> deleteVinculosByUsuarioId(Long idUsuario) {
        verificarIdUsuario(idUsuario);
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findByUsuarioIdUsuario(idUsuario);
        if (!lista.isEmpty()) {
            usuarioDisciplinaRepository.deleteAll(lista);
            usuarioDisciplinaRepository.flush(); 
        }
        return lista;
    }

    @Override
    @Transactional
    public List<UsuarioDisciplina> deleteVinculosByDisciplinaId(Integer idDisciplina) {
        verificarIdDisciplina(idDisciplina);
        List<UsuarioDisciplina> lista = usuarioDisciplinaRepository.findByDisciplinaIdDisciplina(idDisciplina);
         if (!lista.isEmpty()) {
            usuarioDisciplinaRepository.deleteAll(lista);
            usuarioDisciplinaRepository.flush();
        }
        return lista;
    }

    @Override
    @Transactional
    public void deleteVinculoByUsuarioIdAndDisciplinaId(Long idUsuario, Integer idDisciplina) {
        verificarIdUsuario(idUsuario);
        verificarIdDisciplina(idDisciplina);
        Optional<UsuarioDisciplina> vinculoOpt = usuarioDisciplinaRepository.findByUsuarioIdUsuarioAndDisciplinaIdDisciplina(idUsuario, idDisciplina);
        if (vinculoOpt.isPresent()) {
            usuarioDisciplinaRepository.delete(vinculoOpt.get());
            usuarioDisciplinaRepository.flush();
        }
    }
}