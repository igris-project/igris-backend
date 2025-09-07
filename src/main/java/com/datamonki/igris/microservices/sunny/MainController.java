package com.datamonki.igris.microservices.sunny;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.microservices.sunny.dto.GradeRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeResponse;
import com.datamonki.igris.security.CustomUserDetailService;
import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;

@RestController
@RequestMapping("/sunny")
public class MainController {

	private final SunnyClient sunnyClient;

	@Autowired
	private DisponibilidadeRepository disponibilidadeRepository;
	@Autowired
	private MatrizRepository matrizRepository;
	@Autowired
	private TurmaRepository turmaRepository;
	@Autowired
	private UsuarioDisciplinaRepository usuarioDisciplinaRepository;

	public MainController(SunnyClient sunnyClient) {
		this.sunnyClient = sunnyClient;
	}

	@PostMapping("/gerar-grade")
	public ResponseEntity<GradeResponse> gerarGrade(){
		UsuarioSecurityDto usuarioLogado = CustomUserDetailService.getAuthenticatedUser();
		GradeRequest request = new GradeRequest();
		request.setLoginUsuarioAlvo(usuarioLogado.getLogin());
		request.setDisponibilidades(disponibilidadeRepository.findDisponibilidadeByAnoSemestreInstituicao(2025, 1, 2));
		request.setTurmas(turmaRepository.findAll());
		request.setMatrizes(matrizRepository.findAll());
		request.setUsuariosDisciplinas(usuarioDisciplinaRepository.findAll());
		GradeResponse resposta = sunnyClient.gerarGrade(request);
		return ResponseEntity.ok(resposta);
	}
	
    @GetMapping("/home")
    public ResponseEntity<String> sunnyHome() {
        // Chama o endpoint /sunny do microservice Sunny
        String resposta = sunnyClient.getHome();
        return ResponseEntity.ok(resposta);
    }
}