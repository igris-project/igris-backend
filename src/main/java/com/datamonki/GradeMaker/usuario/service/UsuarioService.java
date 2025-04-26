package com.datamonki.GradeMaker.usuario.service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadPoolExecutor.AbortPolicy;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.datamonki.GradeMaker.common.exception.ValidationException;
import com.datamonki.GradeMaker.common.notification.model.EmailRecuperacao;
import com.datamonki.GradeMaker.common.notification.service.EnviarEmailService;
import com.datamonki.GradeMaker.common.notification.service.GeradorDeLinkService;
import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.instituicao.model.Instituicao;
import com.datamonki.GradeMaker.instituicao.repository.InstituicaoRepository;
import com.datamonki.GradeMaker.security.AuthController;
import com.datamonki.GradeMaker.usuario.dto.SenhaDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioOverViewDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioPerfilDto; 
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioTrocaSenhaDto;
import com.datamonki.GradeMaker.usuario.model.Perfil;
import com.datamonki.GradeMaker.usuario.model.Usuario;
import com.datamonki.GradeMaker.usuario.model.UsuarioPerfil;
import com.datamonki.GradeMaker.usuario.repository.PerfilRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioPerfilRepository;
import com.datamonki.GradeMaker.usuario.repository.UsuarioRepository;


@Service
public class UsuarioService {
	@Autowired
	private UsuarioRepository usuarioRepository;
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private EnviarEmailService emailService;
	
	@Autowired
	private GeradorDeLinkService geradorDeLinkService;
	
	@Autowired
    private CacheManager cacheManager;  // CacheManager para acessar o cache

	@Autowired
	private UsuarioPerfilRepository usuarioPerfilRepository;
	@Autowired
	private PerfilRepository perfilRepository;
	
	@Autowired
	private InstituicaoRepository instituicaoRepository;
	
	
	
	private void verificarUsuario(UsuarioDto usuarioDto) {
		List<String> messages = new ArrayList<>();
		if (usuarioDto.email().isBlank()) {
			messages.add("O campo  email está vazio");
		}else if (usuarioDto.password().isBlank()) {
			messages.add("O campo  password está vazio");
		}else if(usuarioRepository.findByEmail(usuarioDto.email()).isPresent()) {
			messages.add("Email já cadastrado");
		}else if(usuarioDto.password().length() < 5) {
			messages.add("A senha precisa ter mais de 5 caracateres");
		}	
		
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	
	}
	

	public ResponseEntity<ApiResponse> save (UsuarioDto usuarioDto){
		verificarUsuario(usuarioDto);
		String senhaCodificada = passwordEncoder.encode(usuarioDto.password());
		Usuario usuario = new Usuario();
		usuario.setEmail(usuarioDto.email());
		usuario.setNome(usuarioDto.nome());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);
		return ResponseEntity.ok(new ApiResponse("Usuário cadastrado com sucesso", usuario.getEmail()));
		
	}
	
	
	public ResponseEntity<ApiResponse> saveComPerfil (UsuarioDto usuarioDto, String nomePerfl, Integer idInstituicao){
		verificarUsuario(usuarioDto);
		String senhaCodificada = passwordEncoder.encode(usuarioDto.password());
		Usuario usuario = new Usuario();
		usuario.setEmail(usuarioDto.email());
		usuario.setNome(usuarioDto.nome());
		usuario.setSenha(senhaCodificada);
		usuarioRepository.save(usuario);
		
		
		Perfil perfil = perfilRepository.findByNome(nomePerfl)//IMPORTANTE definirá o que serpá 
		        .orElseThrow(() -> new RuntimeException("Perfil não encontrado"));

		Instituicao instituicao = instituicaoRepository.findById(idInstituicao)
				 .orElseThrow(() -> new RuntimeException("Instituicao não encontrada"));
		
		    UsuarioPerfil usuarioPerfil = new UsuarioPerfil();
		    usuarioPerfil.setUsuario(usuario);
		    usuarioPerfil.setPerfil(perfil);
		    usuarioPerfil.setInstituicao(instituicao);
		    usuarioPerfilRepository.save(usuarioPerfil);

		return ResponseEntity.ok(new ApiResponse("Usuário cadastrado com sucesso", usuario.getEmail()));
		
	}

	
	public ResponseEntity<ApiResponse> getAll() {
		
		List<Usuario> usuarios = usuarioRepository.findAll();
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todas os itens retornados", usuarios));
	}
	
	
	//Usuários simples que tem apenas informações padrão exibidas para controle
	public ResponseEntity<ApiResponse> getAllUsuariosSimples(){
		List <UsuarioOverViewDto> usuarios = usuarioRepository.findAll().stream()
										.map(usuario->new UsuarioOverViewDto(usuario)).
										collect(Collectors.toList());
		
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todos os itens retornados", usuarios));
	}
	
	
	public ResponseEntity<ApiResponse> getAllUsuariosProfessor(Integer idInstituicao){
		//Usuario usuarioLogado = AuthController.getAuthenticatedUser();	
		List <UsuarioOverViewDto> usuarios = usuarioRepository.findByPerfilNomeAndInstituicaoId("ACESSO_PROFESSOR", idInstituicao).stream()
				.map(usuario->new UsuarioOverViewDto(usuario)).
				collect(Collectors.toList());
		
		
		
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todos os itens retornados", usuarios));
	}
	
	
	public ResponseEntity<ApiResponse> getAllUsuariosCoordenador(Integer idInstituicao){
		//Usuario usuarioLogado = AuthController.getAuthenticatedUser();
		List <UsuarioOverViewDto> usuarios = usuarioRepository.findByPerfilNomeAndInstituicaoId("ACESSO_COORDENADOR", idInstituicao).stream()
				.map(usuario->new UsuarioOverViewDto(usuario)).
				collect(Collectors.toList());
		
		
		
		return ResponseEntity.ok(new ApiResponse("Sucesso! Todos os itens retornados", usuarios));
	}
	
	
	//Será exibido usado com o usuário autenticado que deseje mudar sua senha
	public ResponseEntity<ApiResponse> updateSenha(UsuarioTrocaSenhaDto dto) {

		
		UsuarioSecurityDto usuarioLogado = AuthController.getAuthenticatedUser();
		
		
		
	    if (!dto.senhaNova().equals(dto.senhaConfirmada())) {
	        throw new Error("As senhas estão diferentes");
	    }
	    	    
	  
	    String senhaArmazenadaNoBanco = usuarioLogado.getSenha(); 
	    
	    if (!passwordEncoder.matches(dto.senhaAntiga(), senhaArmazenadaNoBanco)) {
	        throw new Error("A senha antiga está incorreta");
	    }

	    String senhaCodificada = passwordEncoder.encode(dto.senhaNova());

	    usuarioRepository.updateSenha(usuarioLogado.getEmail(), senhaCodificada);

	    return ResponseEntity.ok(new ApiResponse("Senha alterada com sucesso", null));
	}
	
	public ResponseEntity<ApiResponse> esqueciSenha(String email){
		if(!usuarioRepository.existsByEmail(email)) {
			throw new Error("Email não cadastrado na base");
		}
		
		Usuario usuario = usuarioRepository.findByEmail(email).get();
		
		
		 UUID uuid = UUID.randomUUID();
		 String endPoint = "/public/usuarios/trocar-senha/";
		
		 String emailCodificado = Base64.getUrlEncoder().encodeToString(email.getBytes());
		 
		 String token = uuid.toString() + "-"+ emailCodificado;
		 
		 String linkRecuperacao = geradorDeLinkService.gerarLinkTrocaSenha( endPoint, token);
		
		 EmailRecuperacao emailRecuperacao = new EmailRecuperacao(email, usuario.getNome(), linkRecuperacao);
		 try {
			 emailService.enviarEmailRecuperacao(emailRecuperacao);
		 }catch(Exception ex) {
			 ResponseEntity.status(HttpStatus.BAD_REQUEST)
	            .body(new ApiResponse(ex.getMessage(), null));
		 }
		 
		 
		
		 return ResponseEntity.ok(new ApiResponse("Link com a troca de email enviado para: "+ email, null));
	}
	
	
	public ResponseEntity<ApiResponse> validarToken (String token, SenhaDto senhaDto){

		// Acessa o cache para verificar se o UUID está armazenado
	    Cache cache = cacheManager.getCache("uuidCache");
	    
	    // Verifica se o UUID está presente no cache
	    if (cache != null && cache.get(token) != null) {
	    	if(!senhaDto.senhaNova().equals(senhaDto.senhaConfirmada())) {
	    		throw new Error("As senhas diferem");
	    	}
	    		    	
	    	
	    	String[] partes = token.split("-");
		    String uuid = String.join("-", Arrays.copyOfRange(partes, 0, 5));
		    // A parte do email codificado é o resto
		    String emailCodificado = partes[5];
		    // Decodifica o email
		    String email = new String(Base64.getUrlDecoder().decode(emailCodificado));
	    	
		    String senhaCodificada = passwordEncoder.encode(senhaDto.senhaConfirmada());
		    
		    usuarioRepository.updateSenha(email, senhaCodificada);
		    
		  
		    
	        return ResponseEntity.ok(new ApiResponse("Senha alterada com sucesso!", null));
	    } else {
	        return ResponseEntity.status(400).body(new ApiResponse("UUID inválido ou expirado.", null));
	    }

	}
	

	
}
