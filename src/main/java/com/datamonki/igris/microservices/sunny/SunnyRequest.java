// // com/datamonki/igris/microservices/sunny/SunnyRequest.java
// package com.datamonki.igris.microservices.sunny;

// import java.util.List;
// import java.util.stream.Collectors;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.http.ResponseEntity;
// import org.springframework.stereotype.Service;
// import org.springframework.web.client.RestTemplate;
// import org.springframework.web.reactive.function.client.WebClient;

// import com.datamonki.igris.academico.model.Disponibilidade;
// import com.datamonki.igris.academico.model.Matriz;
// import com.datamonki.igris.academico.model.Turma;
// import com.datamonki.igris.academico.service.DisponibilidadeService;
// import com.datamonki.igris.academico.service.MatrizService;
// import com.datamonki.igris.academico.service.TurmaService;
// import com.datamonki.igris.common.response.ApiResponse;
// import com.datamonki.igris.microservices.sunny.dto.SunnyGradeRequest;
// import com.datamonki.igris.microservices.sunny.dto.SunnyGradeResponse;
// import com.datamonki.igris.microservices.sunny.dto.SunnyDisponibilidade;
// import com.datamonki.igris.microservices.sunny.dto.SunnyMatriz;
// import com.datamonki.igris.microservices.sunny.dto.SunnyTurma;
// import com.datamonki.igris.microservices.sunny.dto.SunnyUsuarioDisciplina;
// import com.datamonki.igris.microservices.sunny.dto.SunnyDiaSemana;
// import com.datamonki.igris.microservices.sunny.dto.SunnyTurno;
// import com.datamonki.igris.microservices.sunny.dto.SunnyUsuario;
// import com.datamonki.igris.microservices.sunny.dto.SunnyInstituicao;
// import com.datamonki.igris.microservices.sunny.dto.GradeRequestDto;
// import com.datamonki.igris.microservices.sunny.dto.SunnyCurso;
// import com.datamonki.igris.microservices.sunny.dto.SunnyDisciplina;
// import com.datamonki.igris.usuario.model.UsuarioDisciplina;
// import com.datamonki.igris.usuario.service.UsuarioDisciplinaService;

// @Service
// public class SunnyRequest {

//         private WebClient webClient;
//         @Value("${microservice.sunny.url:http://localhost:8081/sunny}")
//         private String sunnyServiceUrl;

//         @Autowired
//         private RestTemplate restTemplate;

//         @Autowired
//         private DisponibilidadeService disponibilidadeService;

//         @Autowired
//         private MatrizService matrizService;

//         @Autowired
//         private TurmaService turmaService;

//         @Autowired
//         private UsuarioDisciplinaService usuarioDisciplinaService;

//         public SunnyGradeResponse generateGrade(Integer semestre, Integer ano, Integer idInstituicao) {
//                 // Busca dados necessários
//                 List<Disponibilidade> disponibilidades = disponibilidadeService
//                                 .getAllByAnoSemestreInstituicao(semestre, ano, idInstituicao);

//                 List<Matriz> matrizes = matrizService.getAll();
//                 List<Turma> turmas = turmaService.getAll()
//                                 .stream()
//                                 .filter(t -> t.getAno().equals(ano) &&
//                                                 t.getSemestre().equals(semestre) &&
//                                                 t.getInstituicao().getIdInstituicao().equals(idInstituicao))
//                                 .collect(Collectors.toList());

//                 List<UsuarioDisciplina> usuariosDisciplinas = usuarioDisciplinaService.getAll();

//                 // Converte para DTOs do microserviço
//                 List<SunnyDisponibilidade> sunnyDisponibilidades = convertDisponibilidades(disponibilidades);
//                 List<SunnyMatriz> sunnyMatrizes = convertMatrizes(matrizes);
//                 List<SunnyTurma> sunnyTurmas = convertTurmas(turmas);
//                 List<SunnyUsuarioDisciplina> sunnyUsuariosDisciplinas = convertUsuariosDisciplinas(usuariosDisciplinas);

//                 // Monta request
//                 SunnyGradeRequest request = new SunnyGradeRequest(
//                                 sunnyDisponibilidades,
//                                 sunnyMatrizes,
//                                 sunnyTurmas,
//                                 sunnyUsuariosDisciplinas);

//                 // Chama microserviço
//                 ResponseEntity<SunnyGradeResponse> response = restTemplate.postForEntity(
//                                 sunnyServiceUrl, request, SunnyGradeResponse.class);

//                 SunnyGradeRequest retorno = webClient.post()
//                                 .uri("/gerar-grade/")
//                                 .bodyValue(request) // Enviar o JSON correto
//                                 .retrieve()
//                                 .bodyToMono(SunnyGradeRequest.class)
//                                 .block();

//                 return ResponseEntity.ok(new ApiResponse("Retorno", retorno));

//                 return response.getBody();
//         }

//         private List<SunnyDisponibilidade> convertDisponibilidades(List<Disponibilidade> disponibilidades) {
//                 return disponibilidades.stream()
//                                 .map(d -> new SunnyDisponibilidade(
//                                                 d.getIdDisponibilidade(),
//                                                 d.getSemestre(),
//                                                 d.getAno(),
//                                                 new SunnyDiaSemana(d.getDiaSemana().getIdDiaSemana(),
//                                                                 d.getDiaSemana().getDescricao()),
//                                                 new SunnyTurno(d.getTurno().getId(), d.getTurno().getDescricao()),
//                                                 new SunnyUsuario(d.getUsuarioProfessor().getIdUsuario(),
//                                                                 d.getUsuarioProfessor().getNome(),
//                                                                 d.getUsuarioProfessor().getLogin()),
//                                                 new SunnyInstituicao(d.getInstituicao().getIdInstituicao(),
//                                                                 d.getInstituicao().getNome(),
//                                                                 d.getInstituicao().getAtivo())))
//                                 .collect(Collectors.toList());
//         }

//         private List<SunnyMatriz> convertMatrizes(List<Matriz> matrizes) {
//                 return matrizes.stream()
//                                 .map(m -> new SunnyMatriz(
//                                                 m.getIdMatriz().longValue(),
//                                                 new SunnyTurma(
//                                                                 m.getTurma().getIdTurma().longValue(),
//                                                                 m.getTurma().getNome(),
//                                                                 m.getTurma().getSemestre(),
//                                                                 m.getTurma().getAno(),
//                                                                 new SunnyCurso(m.getTurma().getCurso().getIdCurso(),
//                                                                                 m.getTurma().getCurso().getNome()),
//                                                                 new SunnyTurno(m.getTurma().getTurno().getId(),
//                                                                                 m.getTurma().getTurno()
//                                                                                                 .getDescricao())),
//                                                 new SunnyDisciplina(m.getDisciplina().getIdDisciplina(),
//                                                                 m.getDisciplina().getNome())))
//                                 .collect(Collectors.toList());
//         }

//         private List<SunnyTurma> convertTurmas(List<Turma> turmas) {
//                 return turmas.stream()
//                                 .map(t -> new SunnyTurma(
//                                                 t.getIdTurma().longValue(),
//                                                 t.getNome(),
//                                                 t.getSemestre(),
//                                                 t.getAno(),
//                                                 new SunnyCurso(t.getCurso().getIdCurso(), t.getCurso().getNome()),
//                                                 new SunnyTurno(t.getTurno().getId(), t.getTurno().getDescricao())))
//                                 .collect(Collectors.toList());
//         }

//         private List<SunnyUsuarioDisciplina> convertUsuariosDisciplinas(List<UsuarioDisciplina> usuariosDisciplinas) {
//                 return usuariosDisciplinas.stream()
//                                 .map(ud -> new SunnyUsuarioDisciplina(
//                                                 ud.getIdUsuarioDisciplina(),
//                                                 new SunnyUsuario(ud.getUsuario().getIdUsuario(),
//                                                                 ud.getUsuario().getNome(), ud.getUsuario().getLogin()),
//                                                 new SunnyDisciplina(ud.getDisciplina().getIdDisciplina(),
//                                                                 ud.getDisciplina().getNome())))
//                                 .collect(Collectors.toList());
//         }

// }