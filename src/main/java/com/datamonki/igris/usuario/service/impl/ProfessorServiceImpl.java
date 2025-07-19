package com.datamonki.igris.usuario.service.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.security.AuthController;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;
import com.datamonki.igris.usuario.model.PerfilEnum;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.ProfessorService;

@Service
public class ProfessorServiceImpl implements ProfessorService {
	@Autowired
	private UsuarioRepository usuarioRepository;
	private static final Logger logger = LoggerFactory.getLogger(ProfessorServiceImpl.class);

	@Override
	public List<UsuarioOverViewDto> getAllUsuariosProfessor(Integer idInstituicao) {
		// Logando a entrada do método e o parâmetro recebido
		logger.info("Iniciando a busca de usuários com perfil 'ACESSO_PROFESSOR' para a instituição com id: {}",
				idInstituicao);

		// Executando a consulta e registrando a quantidade de usuários encontrados
		List<UsuarioOverViewDto> usuarios = usuarioRepository
				.findByPerfilNomeAndInstituicaoId(PerfilEnum.ACESSO_PROFESSOR.getNome(), idInstituicao).stream()
				.map(usuario -> new UsuarioOverViewDto(usuario)).collect(Collectors.toList());

		// Logando a quantidade de usuários encontrados
		logger.info("Número de usuários com o perfil 'ACESSO_PROFESSOR' encontrados: {}", usuarios.size());

		// Logando os detalhes dos usuários encontrados (por exemplo, os nomes)
		if (usuarios.isEmpty()) {
			logger.warn("Nenhum usuário com perfil 'ACESSO_PROFESSOR' encontrado para a instituição com id: {}",
					idInstituicao);
		} else {
			usuarios.forEach(usuario -> logger.debug("Usuário encontrado: {}", usuario.nome()));
		}

		return usuarios;
	}
}
