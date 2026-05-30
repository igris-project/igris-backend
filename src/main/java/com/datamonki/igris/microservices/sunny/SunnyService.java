package com.datamonki.igris.microservices.sunny;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.Disponibilidade;
import com.datamonki.igris.academico.model.Matriz;
import com.datamonki.igris.academico.model.Turma;
import com.datamonki.igris.academico.repository.DisponibilidadeRepository;
import com.datamonki.igris.academico.repository.MatrizRepository;
import com.datamonki.igris.academico.repository.TurmaRepository;
import com.datamonki.igris.common.dynamicsetting.service.ConfigSistemaService;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.microservices.dto.GradeRequest;
import com.datamonki.igris.microservices.dto.GradeResponse;
import com.datamonki.igris.microservices.dto.ParametrosAlgoritmo;
import com.datamonki.igris.usuario.model.UsuarioDisciplina;
import com.datamonki.igris.usuario.repository.UsuarioDisciplinaRepository;

@Service
public class SunnyService {

	private static final Logger logger = LoggerFactory.getLogger(SunnyService.class);

	@Autowired
	private SunnyClient sunnyClient;
	@Autowired
	private DisponibilidadeRepository dispositivoRepository; // Corrigido para corresponder ao seu uso original
	@Autowired
	private DisponibilidadeRepository disponibilidadeRepository;
	@Autowired
	private MatrizRepository matrizRepository;
	@Autowired
	private TurmaRepository turmaRepository;
	@Autowired
	private UsuarioDisciplinaRepository usuarioDisciplinaRepository;
	@Autowired
	private CoordenacaoService coordenacaoService;
	@Autowired
	private ConfigSistemaService configSistemaService;

	/**
	 * Orquestra a busca de dados do coordenador e dispara a geração da grade no Sunny.
	 */
	public GradeResponse gerarGradeParaCoordenador(Integer ano, Integer semestre, Long idUsuario, Integer idInstituicao) {
		logger.info("Iniciando montagem de payload para geração de grade via Sunny. Coordenador ID: {}", idUsuario);

		// 1. Identifica a coordenação do usuário logado
		Coordenacao coordenacao = coordenacaoService.getCoordenacaoByIdUsuarioAndInstituicao(idUsuario, idInstituicao);
		Integer idCoordenacao = coordenacao.getIdCoordenacao();

		// 2. Monta o DTO de Request para o microserviço
		GradeRequest request = new GradeRequest();

		List<Disponibilidade> disponibilidades = disponibilidadeRepository
				.findDisponibilidadeByAnoSemestreInstituicaoCoordenacao(ano, semestre, idInstituicao, idCoordenacao);
		request.setDisponibilidades(disponibilidades);

		List<Turma> turmas = turmaRepository.findTurmasByCoordenacao(idCoordenacao);
		request.setTurmas(turmas);

		List<Matriz> matrizes = matrizRepository.findByCoordenacoesAnoSemestreInstituicao(
				List.of(idCoordenacao), ano, semestre, idInstituicao);
		request.setMatrizes(matrizes);

		List<UsuarioDisciplina> usuariosDisciplinas = usuarioDisciplinaRepository
				.findByCoordenacaoAndInstituicao(idCoordenacao, idInstituicao);
		request.setUsuariosDisciplinas(usuariosDisciplinas);

		// 3. Injeta as propriedades dinâmicas do algoritmo
		request.setParametrosAlgoritmo(obterParametrosAlgoritmo());

		// 4. Consome o Feign Client / WebClient (Sunny)
		return sunnyClient.gerarGrade(request);
	}

	/**
	 * Método privado isolado no serviço para ler os parâmetros "sunny.*" do banco de dados.
	 */
	private ParametrosAlgoritmo obterParametrosAlgoritmo() {
		Map<String, String> configsSunny = configSistemaService.getByPrefixo("sunny.");

		ParametrosAlgoritmo parametros = new ParametrosAlgoritmo();
		parametros.setTamanhoPopulacao(configsSunny.containsKey("sunny.tamanho_populacao") 
				? Integer.parseInt(configsSunny.get("sunny.tamanho_populacao")) : null);
		parametros.setNumeroGeracoes(configsSunny.containsKey("sunny.numero_geracoes") 
				? Integer.parseInt(configsSunny.get("sunny.numero_geracoes")) : null);
		parametros.setTaxaCrossover(configsSunny.containsKey("sunny.taxa_crossover") 
				? Double.parseDouble(configsSunny.get("sunny.taxa_crossover")) : null);
		parametros.setTaxaMutacao(configsSunny.containsKey("sunny.taxa_mutacao") 
				? Double.parseDouble(configsSunny.get("sunny.taxa_mutacao")) : null);
		parametros.setTaxaElitismo(configsSunny.containsKey("sunny.taxa_elitismo") 
				? Double.parseDouble(configsSunny.get("sunny.taxa_elitismo")) : null);
		parametros.setTamanhoTorneio(configsSunny.containsKey("sunny.tamanho_torneio") 
				? Integer.parseInt(configsSunny.get("sunny.tamanho_torneio")) : null);
		parametros.setPenalidadeConflito(configsSunny.containsKey("sunny.penalidade_conflito") 
				? Integer.parseInt(configsSunny.get("sunny.penalidade_conflito")) : null);
		parametros.setPontuacaoBase(configsSunny.containsKey("sunny.pontuacao_base") 
				? Integer.parseInt(configsSunny.get("sunny.pontuacao_base")) : null);
		parametros.setBonusDiversidade(configsSunny.containsKey("sunny.bonus_diversidade") 
				? Integer.parseInt(configsSunny.get("sunny.bonus_diversidade")) : null);

		return parametros;
	}
}