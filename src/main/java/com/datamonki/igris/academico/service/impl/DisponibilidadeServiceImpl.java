package com.datamonki.igris.academico.service.impl;

import java.util.ArrayList;
import java.util.List;

import com.datamonki.igris.grade.repository.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.dto.DisponibilidadeDto;
import com.datamonki.igris.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.repository.DiaSemanaRepository;
import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.TurnoRepository;
import com.datamonki.igris.academico.service.DisponibilidadeService;
import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class DisponibilidadeServiceImpl implements DisponibilidadeService {

    @Autowired
    private DisponibilidadeRepository disponibilidadeRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private InstituicaoRepository instituicaoRepository;

    @Autowired
    private TurnoRepository turnoRepository;

    @Autowired
    private DiaSemanaRepository diaSemanaRepository;

    @Autowired
    private GradeRepository gradeRepository;

    // Verifica se o ID do usuário existe
    private void verificarUsuarioId(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new IdNotFoundException(
                    "Não há usuário registrado com o id: " + id + " verifique e tente novamente");
        }
    }

    // Validação para Coordenador
    private void verificarDisponibilidadeCompleta(DisponibilidadeDto disponibilidadeDto, Integer idInstituicao) {
        List<String> messages = new ArrayList<>();

        if (!usuarioRepository.existsById(disponibilidadeDto.idUsuario())) {
            messages.add("Não há usuário registrado com o id: " + disponibilidadeDto.idUsuario()
                    + ". Verifique e tente novamente.");
        }
        if (!turnoRepository.existsById(disponibilidadeDto.idTurno())) {
            messages.add("Não há turno registrado com o id: " + disponibilidadeDto.idTurno()
                    + ". Verifique e tente novamente.");
        }
        if (!diaSemanaRepository.existsById(disponibilidadeDto.idDiaSemana())) {
            messages.add("Não há dia da semana registrado com o id: " + disponibilidadeDto.idDiaSemana()
                    + ". Verifique e tente novamente.");
        }
        if (disponibilidadeRepository.verifyRepeticao(disponibilidadeDto.idUsuario(), disponibilidadeDto.idDiaSemana(),
                disponibilidadeDto.idTurno(), disponibilidadeDto.semestre(), disponibilidadeDto.ano(), idInstituicao)) {
            messages.add("Disponibilidade já registrada.");
        }
        if (disponibilidadeDto.semestre() < 1 || disponibilidadeDto.semestre() > 2) {
            messages.add("Só são permitidos primeiro e segundo semestre.");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    // Validação para Professor
    private void verificarDisponibilidadeLimitada(DisponibilidadeLimitadaDto disponibilidadeDto, Integer idInstituicao,
                                                  Long idUsuario) {
        List<String> messages = new ArrayList<>();

        if (!turnoRepository.existsById(disponibilidadeDto.idTurno())) {
            messages.add("Não há turno registrado com o id: " + disponibilidadeDto.idTurno()
                    + ". Verifique e tente novamente.");
        }
        if (!diaSemanaRepository.existsById(disponibilidadeDto.idDiaSemana())) {
            messages.add("Não há dia da semana registrado com o id: " + disponibilidadeDto.idDiaSemana()
                    + ". Verifique e tente novamente.");
        }
        if (disponibilidadeRepository.verifyRepeticao(idUsuario, disponibilidadeDto.idDiaSemana(),
                disponibilidadeDto.idTurno(), disponibilidadeDto.semestre(), disponibilidadeDto.ano(), idInstituicao)) {
            messages.add("Disponibilidade já registrada.");
        }
        if (gradeRepository.existeGradeComDisponibilidadeProfessor(disponibilidadeDto.ano(), disponibilidadeDto.semestre(), idInstituicao, idUsuario)) {
            messages.add("Disponibilidade já alocada na grade");
        }

        if (disponibilidadeDto.semestre() < 1 || disponibilidadeDto.semestre() > 2) {
            messages.add("Só são permitidos primeiro e segundo semestre.");
        }
        if (!messages.isEmpty()) {
            throw new ValidationException(messages);
        }
    }

    @Override
    @Transactional
    public Disponibilidade createDisponibilidadeProfessor(DisponibilidadeLimitadaDto disponibilidadeDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        Integer idInstituicao = usuarioLogado.getIdInstituicao();
        Long idUsuario = (long) usuarioLogado.getId(); // Converte para Long

        verificarDisponibilidadeLimitada(disponibilidadeDto, idInstituicao, idUsuario);

        Disponibilidade disponibilidade = new Disponibilidade();
        disponibilidade.setUsuario(usuarioRepository.findById(idUsuario).get());
        disponibilidade.setDiaSemana(diaSemanaRepository.findById(disponibilidadeDto.idDiaSemana()).get());
        disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
        disponibilidade.setSemestre(disponibilidadeDto.semestre());
        disponibilidade.setAno(disponibilidadeDto.ano());
        disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());

        return disponibilidadeRepository.save(disponibilidade);
    }

    @Override
    @Transactional
    public List<Disponibilidade> createAllDisponibilidadesProfessor(List<DisponibilidadeLimitadaDto> disponibilidadesDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        List<Disponibilidade> disponibilidades = new ArrayList<>();
        Integer idInstituicao = usuarioLogado.getIdInstituicao();
        Long idUsuario = (long) usuarioLogado.getId();

        if (disponibilidadesDto.isEmpty()) {
            return disponibilidades; // Retorna lista vazia se nada foi enviado
        }

        Integer anoRef = disponibilidadesDto.get(0).ano();
        Integer semestreRef = disponibilidadesDto.get(0).semestre();

        // Valida consistência
        boolean consistente = disponibilidadesDto.stream()
                .allMatch(d -> d.ano().equals(anoRef) && d.semestre().equals(semestreRef));
        if (!consistente) {
            throw new IllegalArgumentException("Todos os itens devem ter o mesmo ano e semestre.");
        }

        // Remove as disponibilidades anteriores
        disponibilidadeRepository.deleteByUsuarioIdAndInstituicaoIdAndAnoAndSemestre(idUsuario, idInstituicao, anoRef, semestreRef);

        for (DisponibilidadeLimitadaDto dto : disponibilidadesDto) {
            // Verifica se a disponibilidade já não está duplicada na *própria lista*
            verificarDisponibilidadeLimitada(dto, idInstituicao, idUsuario);

            Disponibilidade disponibilidade = new Disponibilidade();
            disponibilidade.setUsuario(usuarioRepository.findById(idUsuario).get());
            disponibilidade.setDiaSemana(diaSemanaRepository.findById(dto.idDiaSemana()).get());
            disponibilidade.setTurno(turnoRepository.findById(dto.idTurno()).get());
            disponibilidade.setSemestre(dto.semestre());
            disponibilidade.setAno(dto.ano());
            disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
            disponibilidades.add(disponibilidade);
        }
        return disponibilidadeRepository.saveAll(disponibilidades);
    }

    @Override
    @Transactional
    public Disponibilidade createDisponibilidadeCoordenador(DisponibilidadeDto disponibilidadeDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        Integer idInstituicao = usuarioLogado.getIdInstituicao();

        verificarDisponibilidadeCompleta(disponibilidadeDto, idInstituicao);

        Disponibilidade disponibilidade = new Disponibilidade();
        disponibilidade.setUsuario(usuarioRepository.findById(disponibilidadeDto.idUsuario()).get());
        disponibilidade.setDiaSemana(diaSemanaRepository.findById(disponibilidadeDto.idDiaSemana()).get());
        disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
        disponibilidade.setSemestre(disponibilidadeDto.semestre());
        disponibilidade.setAno(disponibilidadeDto.ano());
        disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());

        return disponibilidadeRepository.save(disponibilidade);
    }

    @Override
    @Transactional
    public List<Disponibilidade> createAllDisponibilidadesCoordenador(List<DisponibilidadeDto> disponibilidadesDto) {
        UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
        List<Disponibilidade> disponibilidades = new ArrayList<>();
        Integer idInstituicao = usuarioLogado.getIdInstituicao();

        if (disponibilidadesDto.isEmpty()) {
            return disponibilidades; // Retorna lista vazia se nada foi enviado
        }

        Long idUsuarioRef = disponibilidadesDto.get(0).idUsuario();
        Integer anoRef = disponibilidadesDto.get(0).ano();
        Integer semestreRef = disponibilidadesDto.get(0).semestre();

        boolean consistente = disponibilidadesDto.stream().allMatch(
                d -> d.idUsuario().equals(idUsuarioRef) && d.ano().equals(anoRef) && d.semestre().equals(semestreRef));
        if (!consistente) {
            throw new IllegalArgumentException("Todos os itens devem ter o mesmo idUsuario, ano e semestre.");
        }

        disponibilidadeRepository.deleteByUsuarioIdAndInstituicaoIdAndAnoAndSemestre(idUsuarioRef, idInstituicao, anoRef, semestreRef);

        disponibilidadeRepository.flush();

        for (DisponibilidadeDto dto : disponibilidadesDto) {
            verificarDisponibilidadeCompleta(dto, idInstituicao);

            Disponibilidade disponibilidade = new Disponibilidade();
            disponibilidade.setUsuario(usuarioRepository.findById(dto.idUsuario()).get());
            disponibilidade.setDiaSemana(diaSemanaRepository.findById(dto.idDiaSemana()).get());
            disponibilidade.setTurno(turnoRepository.findById(dto.idTurno()).get());
            disponibilidade.setSemestre(dto.semestre());
            disponibilidade.setAno(dto.ano());
            disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
            disponibilidades.add(disponibilidade);
        }

        return disponibilidadeRepository.saveAll(disponibilidades);
    }

    @Override
    public List<Disponibilidade> getAllByUsuarioIdAnoSemestreInstituicao(Long idUsuario, Integer semestre,
                                                                         Integer ano, Integer idInstituicao) {
        return disponibilidadeRepository
                .findDisponibilidadeByUsuarioIdAnoSemestreInstituicao(idUsuario, ano, semestre, idInstituicao);
    }

    @Override
    public List<Disponibilidade> getAllByAnoSemestreInstituicao(Integer semestre, Integer ano, Integer idInstituicao) {
        return disponibilidadeRepository
                .findDisponibilidadeByAnoSemestreInstituicao(ano, semestre, idInstituicao);
    }

    @Override
    public List<Disponibilidade> getAllByAnoSemestreInstituicaoCoordenacao(Integer semestre, Integer ano,
                                                                           Integer idInstituicao, Integer idCoordenacao) {
        return disponibilidadeRepository
                .findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(ano, semestre, idInstituicao, idCoordenacao);
    }

    @Override
    public List<Disponibilidade> getAllDisponibilidades() {
        return disponibilidadeRepository.findAll();
    }

    @Override
    public List<Disponibilidade> getDisponibilidadesByUsuarioId(Long idUsuario) {
        return disponibilidadeRepository.findByUsuarioId(idUsuario);
    }

    @Override
    @Transactional
    public List<Disponibilidade> deleteDisponibilidadesByUsuarioId(Long idUsuario) {
        verificarUsuarioId(idUsuario);
        if (disponibilidadeRepository.verifyDisponibilidadeUsuario(idUsuario)) {
            List<Disponibilidade> disponibilidades = disponibilidadeRepository.findByUsuarioId(idUsuario);
            disponibilidadeRepository.deleteByUsuarioId(idUsuario);
            return disponibilidades;
        }
        return new ArrayList<>(); // Retorna lista vazia se não havia nada
    }

    @Override
    @Transactional
    public List<Disponibilidade> deleteDisponibilidadesByUsuarioIdAnoSemestre(Long idUsuario, Integer semestre, Integer ano) {
        verificarUsuarioId(idUsuario);

        if (disponibilidadeRepository.verifyDisponibilidadeUsuario(idUsuario)) {
            List<Disponibilidade> disponibilidades = disponibilidadeRepository.findByUsuarioIdAndAnoAndSemestre(idUsuario, ano, semestre);
            disponibilidadeRepository.deleteByUsuarioIdAndAnoAndSemestre(idUsuario, ano, semestre);

            disponibilidadeRepository.flush();
            return disponibilidades;
        }
        return new ArrayList<>();
    }

}