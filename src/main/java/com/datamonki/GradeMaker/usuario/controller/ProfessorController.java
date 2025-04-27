package com.datamonki.GradeMaker.usuario.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.security.AuthController;
import com.datamonki.GradeMaker.security.CustomUserDetailService;
import com.datamonki.GradeMaker.usuario.dto.UsuarioDto;
import com.datamonki.GradeMaker.usuario.dto.UsuarioSecurityDto;
import com.datamonki.GradeMaker.usuario.model.PerfilEnum;
import com.datamonki.GradeMaker.usuario.service.ProfessorService;
import com.datamonki.GradeMaker.usuario.service.UsuarioService;

@RestController
@RequestMapping("/professor")
public class ProfessorController {
	@Autowired
	private ProfessorService professorService;
	
	@Autowired
	private UsuarioService usuarioService;
	
    private static final Logger logger = LoggerFactory.getLogger(ProfessorController.class);
	
	private UsuarioSecurityDto usuarioLogado() {
        return CustomUserDetailService.getAuthenticatedUser();
    }
	
	@GetMapping("/{idInstituicao}")
	@PreAuthorize("hasRole('ACESSO_ADMIN')")
	public ResponseEntity<ApiResponse> getAllProfessorForAnyInstitution(@PathVariable Integer idInstituicao){
		return professorService.getAllUsuariosProfessor(idInstituicao);
	}
	
	
	@PreAuthorize("hasRole('ACESSO_ADMIN') or hasRole('ACESSO_COORDENADOR')")
	@GetMapping
	public ResponseEntity<ApiResponse> getAllProfessorForOwnInstitution(){
		UsuarioSecurityDto usuario = usuarioLogado();
		logger.info(usuario.getPerfilAtivo());
		return professorService.getAllUsuariosProfessor(usuario.getIdInstituicao());
	}
	

	@PreAuthorize("hasAnyAuthority('ACESSO_ADMIN','ACESSO_COORDENADOR')")
	@PostMapping
	public ResponseEntity<ApiResponse> saveProfessorForOwnInstitution(@RequestBody UsuarioDto usuarioDto){
		UsuarioSecurityDto usuario = usuarioLogado();
		
		return usuarioService.saveComPerfil(usuarioDto,PerfilEnum.ACESSO_PROFESSOR, usuario.getIdInstituicao());
	}
	
	
	
}
