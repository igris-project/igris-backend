package com.datamonki.GradeMaker.academico.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.academico.dto.DisponibilidadeDto;
import com.datamonki.GradeMaker.academico.model.Disponibilidade;
import com.datamonki.GradeMaker.academico.repository.DiaSemanaRepository;
import com.datamonki.GradeMaker.academico.repository.DisciplinaRepository;
import com.datamonki.GradeMaker.academico.repository.DisponibilidadeRepository;
import com.datamonki.GradeMaker.academico.repository.TurnoRepository;
import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;

import jakarta.transaction.Transactional;

@Service
public class DisponibilidadeService {
	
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
	
	private void verificarProfessorId(Integer id) {
		if(!usuarioRepository.existsById(id)) {
			throw new IdNotFoundException("Não há professor registrado com o id: "+ id + " verifique e tente novamente");
		}
	}
	
	//Verificar se os atributos passados estão corretos e se os ids de fato existem no banco
	private void verificar(DisponibilidadeDto disponibilidadeDto) {
		List<String> messages = new ArrayList<String>();

		if(!usuarioRepository.existsByLogin(disponibilidadeDto.usuarioEmail())){
			messages.add("Não há professor registrado com o email:"+ disponibilidadeDto.usuarioEmail() + " verifique e tente novamente");
		}
		else if(!instituicaoRepository.existsById(disponibilidadeDto.idInstituicao())) {
			messages.add("Não há disciplina registrada com o id:"+ disponibilidadeDto.idInstituicao() + " verifique e tente novamente");
		}
		else if(!turnoRepository.existsById(disponibilidadeDto.idTurno())) {
			messages.add("Não há turno registrado com o id:"+ disponibilidadeDto.idTurno() + " verifique e tente novamente");
		}
		else if(!diaSemanaRepository.existsById(disponibilidadeDto.idDiaSemana())) {
			messages.add("Não há dia da semana registrado com o id:"+ disponibilidadeDto.idDiaSemana() + " verifique e tente novamente");
		}
		else if(disponibilidadeRepository.verifyRepeticao(disponibilidadeDto.usuarioEmail(), disponibilidadeDto.idDiaSemana(), 
				disponibilidadeDto.idTurno(), disponibilidadeDto.semestre(), disponibilidadeDto.ano(), disponibilidadeDto.idInstituicao())) {
			messages.add("Disponibilidade já registrada");
		}
		else if(disponibilidadeDto.semestre() < 1 || disponibilidadeDto.semestre() > 2) {
			messages.add("Só são permitidos primeiro e segundo semestre.");
		}
		
		if(!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}


	@Transactional
	public ResponseEntity<ApiResponse> save(DisponibilidadeDto disponibilidadeDto){
		verificar(disponibilidadeDto);
		
		
		
		
		Disponibilidade disponibilidade = new Disponibilidade();
		disponibilidade.setUsuarioProfessor(usuarioRepository.findByLogin(disponibilidadeDto.usuarioEmail()).get()); 
		disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
		disponibilidade.setSemestre(disponibilidadeDto.semestre());
		disponibilidade.setAno(disponibilidadeDto.ano());
		disponibilidade.setInstituicao(instituicaoRepository.findById(disponibilidadeDto.idInstituicao()).get());
		disponibilidadeRepository.save(disponibilidade);
	
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidade));
	}

	@Transactional
	public ResponseEntity<ApiResponse> saveAll(List<DisponibilidadeDto> disponibilidadesDto){
		List<Disponibilidade> disponibilidades = new ArrayList<Disponibilidade>();
		
		for (DisponibilidadeDto dto: disponibilidadesDto) {
			verificar(dto);
			Disponibilidade disponibilidade = new Disponibilidade();
			disponibilidade.setUsuarioProfessor(usuarioRepository.findByLogin(dto.usuarioEmail()).get());
			disponibilidade.setDiaSemana(diaSemanaRepository.findById(dto.idDiaSemana()).get());
			disponibilidade.setTurno(turnoRepository.findById(dto.idTurno()).get());
			disponibilidade.setSemestre(dto.semestre());
			disponibilidade.setAno(dto.ano());
			disponibilidade.setInstituicao(instituicaoRepository.findById(dto.idInstituicao()).get());
			disponibilidades.add(disponibilidade);
		}
		disponibilidadeRepository.saveAll(disponibilidades);
		
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidades));
	}
	
	
	public ResponseEntity<ApiResponse> getAll(){
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findAll();
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todas as disponibilidades retornadas.", disponibilidades));
	}
	
	public ResponseEntity<ApiResponse> getByIdProfessor(Integer idProfessor){
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findByIdProfessor(idProfessor);
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todas as disponibilidades retornadas.", disponibilidades));
	}
	
	public ResponseEntity<ApiResponse> deleteByIdProfessor(Integer idProfessor){
		verificarProfessorId(idProfessor);
		if (disponibilidadeRepository.verifyDisponibilidadeProfessor(idProfessor)){
			disponibilidadeRepository.deleteByIdProfessor(idProfessor);

			return ResponseEntity.ok(new ApiResponse("Disponibilidades deletadas com sucesso", null));
		}

		return ResponseEntity.ok(new ApiResponse("Sem disponibilidades cadastradas", null));
	}
	
	public ResponseEntity<ApiResponse> deleteByIdProfessorAnoSemestre(Integer idProfessor, Integer semestre, Integer ano){
		verificarProfessorId(idProfessor);
		
		if (disponibilidadeRepository.verifyDisponibilidadeProfessor(idProfessor)){
			disponibilidadeRepository.deleteByIdProfessorAnoSem(idProfessor, ano, semestre);

			return ResponseEntity.ok(new ApiResponse("Disponibilidades deletadas com sucesso", null));
		}

		return ResponseEntity.ok(new ApiResponse("Sem disponibilidades cadastradas", null));
	}

	public ResponseEntity<ApiResponse> deleteAll(){
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findAll();
		disponibilidadeRepository.deleteAll();
		return ResponseEntity.ok(new ApiResponse("Disponibilidades deletadas com sucesso", disponibilidades));
	}	
	
}