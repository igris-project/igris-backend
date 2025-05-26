package com.datamonki.GradeMaker.academico.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.academico.dto.DisponibilidadeDto;
import com.datamonki.GradeMaker.academico.dto.DisponibilidadeLimitadaDto;
import com.datamonki.GradeMaker.academico.model.Disponibilidade;
import com.datamonki.GradeMaker.academico.repository.DiaSemanaRepository;
import com.datamonki.GradeMaker.academico.repository.DisciplinaRepository;
import com.datamonki.GradeMaker.academico.repository.DisponibilidadeRepository;
import com.datamonki.GradeMaker.academico.repository.TurnoRepository;
import com.datamonki.GradeMaker.common.exception.IdNotFoundException;
import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;
import com.datamonki.GradeMaker.security.CustomUserDetailService;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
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
	private void verificar(DisponibilidadeDto disponibilidadeDto, Integer idInstituicao) {
	    List<String> messages = new ArrayList<>();

	    // Verificar se o professor existe
	    if (!usuarioRepository.existsById(disponibilidadeDto.usuarioId())) {
	        messages.add("Não há professor registrado com o id: " + disponibilidadeDto.usuarioId() + ". Verifique e tente novamente.");
	    }

	    // Verificar se o turno existe
	    if (!turnoRepository.existsById(disponibilidadeDto.idTurno())) {
	        messages.add("Não há turno registrado com o id: " + disponibilidadeDto.idTurno() + ". Verifique e tente novamente.");
	    }

	    // Verificar se o dia da semana existe
	    if (!diaSemanaRepository.existsById(disponibilidadeDto.idDiaSemana())) {
	        messages.add("Não há dia da semana registrado com o id: " + disponibilidadeDto.idDiaSemana() + ". Verifique e tente novamente.");
	    }

	    // Verificar se a disponibilidade já está registrada
	    if (disponibilidadeRepository.verifyRepeticao(disponibilidadeDto.usuarioId(), 
	            disponibilidadeDto.idDiaSemana(), disponibilidadeDto.idTurno(), 
	            disponibilidadeDto.semestre(), disponibilidadeDto.ano(), 
	            idInstituicao)) {
	        messages.add("Disponibilidade já registrada.");
	    }

	    // Verificar se o semestre é válido
	    if (disponibilidadeDto.semestre() < 1 || disponibilidadeDto.semestre() > 2) {
	        messages.add("Só são permitidos primeiro e segundo semestre.");
	    }

	    // Se houver mensagens, lançar exceção
	    if (!messages.isEmpty()) {
	        throw new ValidationException(messages);
	    }
	}
	
	
	//Verificar se os atributos passados estão corretos e se os ids de fato existem no banco
	private void verificarProf(DisponibilidadeLimitadaDto disponibilidadeDto, Integer idInstituicao, Integer usuarioId) {
	    List<String> messages = new ArrayList<>();

	    // Verificar se o turno existe
	    if (!turnoRepository.existsById(disponibilidadeDto.idTurno())) {
	        messages.add("Não há turno registrado com o id: " + disponibilidadeDto.idTurno() + ". Verifique e tente novamente.");
	    }

	    // Verificar se o dia da semana existe
	    if (!diaSemanaRepository.existsById(disponibilidadeDto.idDiaSemana())) {
	        messages.add("Não há dia da semana registrado com o id: " + disponibilidadeDto.idDiaSemana() + ". Verifique e tente novamente.");
	    }

	    // Verificar se a disponibilidade já está registrada
	    if (disponibilidadeRepository.verifyRepeticao(usuarioId, 
	            disponibilidadeDto.idDiaSemana(), disponibilidadeDto.idTurno(), 
	            disponibilidadeDto.semestre(), disponibilidadeDto.ano(), 
	            idInstituicao)) {
	        messages.add("Disponibilidade já registrada.");
	    }

	    // Verificar se o semestre é válido
	    if (disponibilidadeDto.semestre() < 1 || disponibilidadeDto.semestre() > 2) {
	        messages.add("Só são permitidos primeiro e segundo semestre.");
	    }

	    // Se houver mensagens, lançar exceção
	    if (!messages.isEmpty()) {
	        throw new ValidationException(messages);
	    }
	}
	
	
	@Transactional
	public ResponseEntity<ApiResponse> saveByProfessor(DisponibilidadeLimitadaDto disponibilidadeDto){
		
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
		verificarProf(disponibilidadeDto, idInstituicao, usuarioLogado.getId());		
		
		
		Disponibilidade disponibilidade = new Disponibilidade();

		disponibilidade.setUsuarioProfessor(usuarioRepository.findByLogin(usuarioLogado.getLogin()).get()); 
		disponibilidade.setDiaSemana(diaSemanaRepository.findById(disponibilidadeDto.idDiaSemana()).get());
		disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
		disponibilidade.setSemestre(disponibilidadeDto.semestre());
		disponibilidade.setAno(disponibilidadeDto.ano());
		disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
		disponibilidadeRepository.save(disponibilidade);
	
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidade));
	}

	
	@Transactional
	public ResponseEntity<ApiResponse> saveAllByProfessor(List<DisponibilidadeLimitadaDto> disponibilidadesDto){
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		
		
		List<Disponibilidade> disponibilidades = new ArrayList<Disponibilidade>();
		
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
		
		for (DisponibilidadeLimitadaDto dto: disponibilidadesDto) {
			
			verificarProf(dto, idInstituicao, usuarioLogado.getId());
			
			Disponibilidade disponibilidade = new Disponibilidade();
			disponibilidade.setUsuarioProfessor(usuarioRepository.findByLogin(usuarioLogado.getLogin()).get());
			disponibilidade.setDiaSemana(diaSemanaRepository.findById(dto.idDiaSemana()).get());
			disponibilidade.setTurno(turnoRepository.findById(dto.idTurno()).get());
			disponibilidade.setSemestre(dto.semestre());
			disponibilidade.setAno(dto.ano());
			disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
			disponibilidades.add(disponibilidade);
		}
		disponibilidadeRepository.saveAll(disponibilidades);
		
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidades));
	}
	
	
	
	@Transactional
	public ResponseEntity<ApiResponse> saveByCoordenador(DisponibilidadeDto disponibilidadeDto){
		
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
		verificar(disponibilidadeDto, idInstituicao);		
		
		
		Disponibilidade disponibilidade = new Disponibilidade();
		disponibilidade.setUsuarioProfessor(usuarioRepository.findById(disponibilidadeDto.usuarioId()).get()); 
		disponibilidade.setDiaSemana(diaSemanaRepository.findById(disponibilidadeDto.idDiaSemana()).get());
		disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
		disponibilidade.setTurno(turnoRepository.findById(disponibilidadeDto.idTurno()).get());
		disponibilidade.setSemestre(disponibilidadeDto.semestre());
		disponibilidade.setAno(disponibilidadeDto.ano());
		disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
		disponibilidadeRepository.save(disponibilidade);
	
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidade));
	}

	
	@Transactional
	public ResponseEntity<ApiResponse> saveAllByCoordenador(List<DisponibilidadeDto> disponibilidadesDto){
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		
		
		List<Disponibilidade> disponibilidades = new ArrayList<Disponibilidade>();
		
		Integer idInstituicao = usuarioLogado.getIdInstituicao();
		
		for (DisponibilidadeDto dto: disponibilidadesDto) {
			
			verificar(dto, idInstituicao);
			
			Disponibilidade disponibilidade = new Disponibilidade();
			disponibilidade.setUsuarioProfessor(usuarioRepository.findById(dto.usuarioId()).get());
			disponibilidade.setDiaSemana(diaSemanaRepository.findById(dto.idDiaSemana()).get());
			disponibilidade.setTurno(turnoRepository.findById(dto.idTurno()).get());
			disponibilidade.setSemestre(dto.semestre());
			disponibilidade.setAno(dto.ano());
			disponibilidade.setInstituicao(instituicaoRepository.findById(idInstituicao).get());
			disponibilidades.add(disponibilidade);
		}
		disponibilidadeRepository.saveAll(disponibilidades);
		
		return ResponseEntity.ok(new ApiResponse("Disponibilidade cadastrada com sucesso", disponibilidades));
	}
		
	 
	public ResponseEntity<ApiResponse> getAllByIdProfessorAnoSemestreInstituicao(Integer idProfessor, Integer semestre, Integer ano, Integer idInstituicao){
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findDisponibilidadeByProfessorIdAnoSemestreInstituicao(
				idProfessor,ano, semestre, idInstituicao);
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todas as disponibilidades retornadas.", disponibilidades));
	}
	
	public ResponseEntity<ApiResponse> getAllByAnoSemestreInstituicao(Integer semestre, Integer ano, Integer idInstituicao){
		List<Disponibilidade> disponibilidades = disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(
				ano, semestre, idInstituicao);
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todas as disponibilidades retornadas.", disponibilidades));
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