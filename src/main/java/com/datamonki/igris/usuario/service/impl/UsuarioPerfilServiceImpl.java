package com.datamonki.igris.usuario.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.usuario.dto.UsuarioPerfilDto;
import com.datamonki.igris.usuario.model.Perfil;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;
import com.datamonki.igris.usuario.repository.PerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import com.datamonki.igris.usuario.service.UsuarioPerfilService;

import jakarta.transaction.Transactional;

@Service
public class UsuarioPerfilServiceImpl implements UsuarioPerfilService {

	private final UsuarioRepository usuarioRepository;
	private final PerfilRepository perfilRepository;
	private final InstituicaoRepository instituicaoRepository;
	private final UsuarioPerfilRepository usuarioPerfilRepository;

	@Autowired
	public UsuarioPerfilServiceImpl(UsuarioRepository usuarioRepository, PerfilRepository perfilRepository,
	                                InstituicaoRepository instituicaoRepository,
	                                UsuarioPerfilRepository usuarioPerfilRepository) {
		this.usuarioRepository = usuarioRepository;
		this.perfilRepository = perfilRepository;
		this.instituicaoRepository = instituicaoRepository;
		this.usuarioPerfilRepository = usuarioPerfilRepository;
	}

	/**
	 * Valida os dados do DTO e a existência das entidades referenciadas.
	 */
	private void verificarDtoEEntidades(UsuarioPerfilDto dto) {
	    List<String> messages = new ArrayList<>();

	    if (dto.login() == null || dto.login().isBlank()) {
	        messages.add("O campo login do usuário está vazio.");
	    }
	    if (dto.idPerfil() == null) {
	        messages.add("O campo idPerfil está vazio.");
	    }
	    if (dto.idInstituicao() == null) {
	        messages.add("O campo idInstituicao está vazio.");
	    }
	    // O campo email pode ser opcional dependendo da lógica, mas se presente, deve ser válido
	    if (dto.email() != null && dto.email().isBlank()) {
	        messages.add("O campo email não pode ser vazio se fornecido.");
	    }

	    // Verifica existência apenas se os campos básicos são válidos
	    if (messages.isEmpty()) {
	        if (usuarioRepository.findByLogin(dto.login()).isEmpty()) {
	            messages.add("Usuário com login '" + dto.login() + "' não cadastrado.");
	        }
	        if (perfilRepository.findById(dto.idPerfil()).isEmpty()) {
	            messages.add("Perfil com ID '" + dto.idPerfil() + "' não cadastrado.");
	        }
	        if (instituicaoRepository.findById(dto.idInstituicao()).isEmpty()) {
	            messages.add("Instituição com ID '" + dto.idInstituicao() + "' não encontrada.");
	        }
	    }

	    if (!messages.isEmpty()) {
	        throw new ValidationException(messages);
	    }
	}


	@Override
	@Transactional
	public UsuarioPerfil adicionarPerfilAoUsuario(UsuarioPerfilDto dto) {
	    verificarDtoEEntidades(dto); // Valida DTO e existência

	    Usuario usuario = usuarioRepository.findByLogin(dto.login()).get(); // Seguro pelo verificar
	    Perfil perfil = perfilRepository.findById(dto.idPerfil()).get();
	    Instituicao instituicao = instituicaoRepository.findById(dto.idInstituicao()).get();

	    Optional<UsuarioPerfil> existenteOpt = usuarioPerfilRepository.findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(
	        dto.login(), perfil.getNome(), dto.idInstituicao());

	    if (existenteOpt.isPresent()) {
	        throw new ValidationException(List.of("O usuário já possui este perfil nesta instituição."));
	    }

	    UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
	    usuarioPerfil.setUsuario(usuario);
	    usuarioPerfil.setPerfil(perfil);
	    usuarioPerfil.setInstituicao(instituicao);
	    usuarioPerfil.setEmailUsuario(dto.email() != null ? dto.email() : dto.login());
	    usuarioPerfil.setAtivo(true); // Assume que adicionar sempre ativa

	    return usuarioPerfilRepository.save(usuarioPerfil);
	}


	@Override
	@Transactional
    public String removerPerfilDoUsuario(UsuarioPerfilDto dto) {
		// A validação de DTO/Entidades pode ser menos rigorosa aqui,
		// pois a busca pelo vínculo já garante a existência se encontrado.
		// Apenas valida campos essenciais para a busca.
		if (dto.login() == null || dto.login().isBlank() || dto.idPerfil() == null || dto.idInstituicao() == null) {
		    throw new ValidationException(List.of("Login, ID do Perfil e ID da Instituição são obrigatórios para remover o perfil."));
		}

		Perfil perfil = perfilRepository.findById(dto.idPerfil())
		        .orElseThrow(() -> new IdNotFoundException("Perfil com ID '" + dto.idPerfil() + "' não encontrado."));

		UsuarioPerfil usuarioPerfil = usuarioPerfilRepository.findByUsuarioLoginAndPerfilNomeAndInstituicaoIdInstituicao(
			dto.login(), perfil.getNome(), dto.idInstituicao())
			.orElseThrow(() -> new IdNotFoundException(
			    "Vínculo não encontrado para o usuário '" + dto.login() + "' com perfil '" + perfil.getNome() + "' na instituição " + dto.idInstituicao()));

		usuarioPerfilRepository.delete(usuarioPerfil);
		return dto.login();
	}
}
