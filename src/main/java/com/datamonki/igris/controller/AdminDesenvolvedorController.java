package com.datamonki.igris.controller;

import java.util.Map;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.datamonki.igris.usuario.service.UsuarioService;
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.dto.UsuarioComEmailDto;

import com.datamonki.igris.common.dynamicsetting.dto.ConfigSistemaDto;
import com.datamonki.igris.common.dynamicsetting.model.ConfigSistemaEnum;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;
import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.dto.UsuarioGeralDto;
import com.datamonki.igris.usuario.dto.CreateUsuarioMasterDto;
import com.datamonki.igris.usuario.dto.SincronizarPerfisDto;
import com.datamonki.igris.usuario.model.PerfilEnum;

import com.datamonki.igris.instituicao.service.InstituicaoService;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.dto.InstituicaoDto;

import com.datamonki.igris.academico.service.DisciplinaService;
import com.datamonki.igris.academico.model.Disciplina;
import com.datamonki.igris.academico.dto.DisciplinaDto;

import com.datamonki.igris.academico.service.CursoService;
import com.datamonki.igris.academico.model.Curso;
import com.datamonki.igris.academico.dto.CursoDto;

import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.dto.CoordenacaoDto;

@RestController
@PreAuthorize("hasAuthority('ACESSO_MASTER')")
@RequestMapping("/adm-desenvolvedor")
public class AdminDesenvolvedorController {
	
	@Autowired
	private ConfigSistemaService configSistemaService;
    
    @Autowired
    private InstituicaoService instituicaoService;
    
    @Autowired
    private DisciplinaService disciplinaService;
    
    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private CursoService cursoService;

    @Autowired
    private CoordenacaoService coordenacaoService;
	
	@GetMapping("/configs")
	public ResponseEntity<ApiResponse<Map<String, Object>>> getConfiguracoes(
			@AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {
		
		Map<String, Object> configuracoes = configSistemaService.getAllTipado();
		ApiResponse<Map<String, Object>> response = ApiResponse
				.success("Configurações encontrados com sucesso", configuracoes);
		return ResponseEntity.status(HttpStatus.OK).body(response);
	}
	
	@PutMapping("/configs")
	public ResponseEntity<ApiResponse<String>> updateConfiguracao(
	        @RequestBody ConfigSistemaDto dto,
	        @AuthenticationPrincipal UsuarioSecurityDto usuarioLogado) {

	    ConfigSistemaEnum config = ConfigSistemaEnum.encontrarEnumPorChave(dto.chave());
	    configSistemaService.update(config, dto.valor());
	    ApiResponse<String> response = ApiResponse.success("Configuração atualizada com sucesso", dto.chave());
	    return ResponseEntity.ok(response);
	}
    
    // =========== Disciplina ===========
    @PostMapping("/disciplina")
    public ResponseEntity<ApiResponse<Disciplina>> createDisciplina(@RequestBody DisciplinaDto dto) {
        Disciplina disciplina = disciplinaService.createDisciplina(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Disciplina criada com sucesso", disciplina));
    }

    @PutMapping("/disciplina/{id}")
    public ResponseEntity<ApiResponse<Disciplina>> updateDisciplina(@PathVariable Integer id, @RequestBody DisciplinaDto dto) {
        Disciplina disciplina = disciplinaService.updateDisciplina(id, dto);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Disciplina atualizada com sucesso", disciplina));
    }

    @DeleteMapping("/disciplina/{id}")
    public ResponseEntity<ApiResponse<Disciplina>> deleteDisciplina(@PathVariable Integer id) {
        Disciplina disciplina = disciplinaService.deleteDisciplinaById(id);
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("Disciplina deletada com sucesso", disciplina));
    }
    
    // =========== Instituição ===========
    @GetMapping("/instituicao")
    public ResponseEntity<ApiResponse<List<Instituicao>>> getAllInstituicoes() {
        List<Instituicao> instituicoes = instituicaoService.getAllInstituicoes();
        return ResponseEntity.ok(ApiResponse.success("Instituições recuperadas com sucesso", instituicoes));
    }

    @PostMapping("/instituicao")
    public ResponseEntity<ApiResponse<Instituicao>> createInstituicao(@RequestBody InstituicaoDto dto) {
        Instituicao instituicao = instituicaoService.createInstituicao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Instituição criada com sucesso", instituicao));
    }

    @PutMapping("/instituicao/{id}")
    public ResponseEntity<ApiResponse<Instituicao>> updateInstituicao(@PathVariable Integer id, @RequestBody InstituicaoDto dto) {
        Instituicao instituicao = instituicaoService.updateInstituicao(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Instituição atualizada com sucesso", instituicao));
    }

    @DeleteMapping("/instituicao/{id}")
    public ResponseEntity<ApiResponse<Instituicao>> deleteInstituicao(@PathVariable Integer id) {
        Instituicao instituicao = instituicaoService.deleteInstituicaoById(id);
        return ResponseEntity.ok(ApiResponse.success("Instituição deletada com sucesso", instituicao));
    }

    // =========== Usuários Gerais ===========
    @GetMapping("/usuarios")
    public ResponseEntity<ApiResponse<List<Usuario>>> getAllUsuarios() {
        List<Usuario> usuarios = usuarioService.getAllUsuarios();
        return ResponseEntity.ok(ApiResponse.success("Usuários recuperados com sucesso", usuarios));
    }
    
    @DeleteMapping("/usuarios/{id}")
    public ResponseEntity<ApiResponse<Usuario>> deleteUsuario(@PathVariable Long id) {
        Usuario usuario = usuarioService.deleteUsuarioById(id);
        return ResponseEntity.ok(ApiResponse.success("Usuário deletado com sucesso", usuario));
    }

    @GetMapping("/instituicao/{id}/usuarios")
    public ResponseEntity<ApiResponse<Map<String, List<UsuarioGeralDto>>>> getUsuariosPorInstituicao(@PathVariable Integer id) {
        Map<String, List<UsuarioGeralDto>> agrupados = usuarioService.getUsuariosAgrupadosPorInstituicao(id);
        return ResponseEntity.ok(ApiResponse.success("Usuários agrupados recuperados com sucesso", agrupados));
    }

    @PostMapping("/instituicao/{id}/usuarios")
    public ResponseEntity<ApiResponse<Usuario>> createUsuarioMaster(@PathVariable Integer id, @RequestBody CreateUsuarioMasterDto dto) {
        // Cria o DTO com a senha fixa
        UsuarioComEmailDto usuarioDto = new UsuarioComEmailDto(
                dto.login(), dto.nome(), dto.apelido(), "mudar123", dto.email()
        );
        PerfilEnum perfilEnum = PerfilEnum.valueOf(dto.perfil());
        
        Usuario usuario = usuarioService.createUsuarioComPerfil(usuarioDto, perfilEnum, id);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Usuário criado com sucesso", usuario));
    }

    @PutMapping("/instituicao/{id}/usuarios/{idUsuario}/perfis")
    public ResponseEntity<ApiResponse<Void>> sincronizarPerfis(
            @PathVariable Integer id,
            @PathVariable Long idUsuario,
            @RequestBody SincronizarPerfisDto dto) {
        usuarioService.sincronizarPerfisUsuario(idUsuario, id, dto.perfis());
        return ResponseEntity.ok(ApiResponse.success("Perfis sincronizados com sucesso", null));
    }

    // =========== Curso (Catálogo Global) ===========
    @GetMapping("/cursos")
    public ResponseEntity<ApiResponse<List<Curso>>> getAllCursos() {
        List<Curso> cursos = cursoService.getAllCursos();
        return ResponseEntity.ok(ApiResponse.success("Cursos recuperados", cursos));
    }

    @PostMapping("/cursos")
    public ResponseEntity<ApiResponse<Curso>> createCurso(@RequestBody CursoDto dto) {
        Curso curso = cursoService.createCurso(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Curso criado com sucesso", curso));
    }

    @PutMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<Curso>> updateCurso(@PathVariable Integer id, @RequestBody CursoDto dto) {
        Curso curso = cursoService.updateCurso(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Curso atualizado com sucesso", curso));
    }

    @DeleteMapping("/cursos/{id}")
    public ResponseEntity<ApiResponse<Curso>> deleteCurso(@PathVariable Integer id) {
        Curso curso = cursoService.deleteCursoById(id);
        return ResponseEntity.ok(ApiResponse.success("Curso deletado com sucesso", curso));
    }

    // =========== Coordenação (Catálogo Global) ===========
    @GetMapping("/coordenacoes")
    public ResponseEntity<ApiResponse<List<Coordenacao>>> getAllCoordenacoes() {
        List<Coordenacao> coordenacoes = coordenacaoService.getAllCoordenacoes();
        return ResponseEntity.ok(ApiResponse.success("Coordenações recuperadas", coordenacoes));
    }

    @PostMapping("/coordenacoes")
    public ResponseEntity<ApiResponse<Coordenacao>> createCoordenacao(@RequestBody CoordenacaoDto dto) {
        Coordenacao coordenacao = coordenacaoService.createCoordenacao(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Coordenação criada com sucesso", coordenacao));
    }

    @PutMapping("/coordenacoes/{id}")
    public ResponseEntity<ApiResponse<Coordenacao>> updateCoordenacao(@PathVariable Integer id, @RequestBody CoordenacaoDto dto) {
        Coordenacao coordenacao = coordenacaoService.updateCoordenacao(id, dto);
        return ResponseEntity.ok(ApiResponse.success("Coordenação atualizada com sucesso", coordenacao));
    }

    @DeleteMapping("/coordenacoes/{id}")
    public ResponseEntity<ApiResponse<Coordenacao>> deleteCoordenacao(@PathVariable Integer id) {
        Coordenacao coordenacao = coordenacaoService.deleteCoordenacaoById(id);
        return ResponseEntity.ok(ApiResponse.success("Coordenação deletada com sucesso", coordenacao));
    }

}
