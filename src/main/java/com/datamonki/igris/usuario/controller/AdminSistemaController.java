package com.datamonki.igris.usuario.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import com.datamonki.igris.common.dynamicsetting.dto.ConfigSistemaDto;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistemaEnum;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;

@Controller
@PreAuthorize("hasAuthority('ACESSO_ADMIN')")
@RequestMapping("/adm-sistema")
public class AdminSistemaController {
	
	@Autowired
	ConfigSistemaService configSistemaService;
	
	
	@GetMapping("/configs")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getConfiguracoes(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		Map<String, Object> configuracoes = configSistemaService.getAllTipado();
		ApiResponse<Map<String, Object>> response = ApiResponse
				.success("Configuraçõesencontrados com sucesso", configuracoes);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	@PutMapping("/configs")
	public ResponseEntity<ApiResponse<String>> updateConfiguracao(
	        @RequestBody ConfigSistemaDto dto,
	        @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

	    ConfigSistemaEnum config = ConfigSistemaEnum.encontrarEnumPorChave(dto.chave());

	    configSistemaService.update(config, dto.valor());

	    ApiResponse<String> response = ApiResponse
	            .success("Configuração atualizada com sucesso", dto.chave());

	    return ResponseEntity.ok(response);
	}
	
	

}
