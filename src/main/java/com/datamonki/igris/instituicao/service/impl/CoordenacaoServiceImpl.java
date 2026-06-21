package com.datamonki.igris.instituicao.service.impl;

import java.util.ArrayList;
import java.util.List;

import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.dto.CoordenacaoComResponsaveisDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.model.CoordenacaoVinculo;
import com.datamonki.igris.instituicao.model.CoordenadorCursoInstituicao;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.CoordenacaoVinculoRepository;
import com.datamonki.igris.instituicao.repository.CoordenadorCursoInstituicaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.instituicao.service.CoordenacaoService;
import com.datamonki.igris.usuario.dto.UsuarioOverViewDto;

import jakarta.transaction.Transactional;

@Service
public class CoordenacaoServiceImpl implements CoordenacaoService {

	@Autowired
	private CoordenacaoRepository coordenacaoRepository;

	@Autowired
	private InstituicaoRepository instituicaoRepository;

	@Autowired
	private CoordenadorCursoInstituicaoRepository coordenadorCursoInstituicaoRepository;

	@Autowired
	private CoordenacaoVinculoRepository coordenacaoVinculoRepository;

	/**
	 * Valida os dados do DTO de Coordenação.
	 */
	private void verificarDto(CoordenacaoDto coordenacaoDto) {
		List<String> messages = new ArrayList<>();
		if (coordenacaoDto.nome().isBlank()) {
			messages.add("A coluna nome está vazia");
		} else if (coordenacaoDto.nome().length() < 3 || coordenacaoDto.nome().length() > 255) {
			messages.add("A coluna nome deve estar entre 3 a 255 caracteres");
		}
		if (coordenacaoDto.ativo() == null) {
		    messages.add("O status 'ativo' não pode ser nulo.");
		}
		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}

	/**
	 * Verifica se uma Coordenação com o ID especificado existe.
	 */
	private void verificarIdCoordenacao(Integer id) {
		if (!coordenacaoRepository.existsById(id)) {
			throw new IdNotFoundException(
					"Não foi possível encontrar a coordenação com o Id '" + id + "', verifique e tente novamente");
		}
	}
	
	/**
	 * Verifica se uma Instituição com o ID especificado existe.
	 */
	private void verificarIdInstituicao(Integer idInstituicao) {
	    if (!instituicaoRepository.existsById(idInstituicao)) {
	        throw new IdNotFoundException("Instituição com o ID " + idInstituicao + " não encontrada");
	    }
	}


	@Override
	@Transactional
	public Coordenacao createCoordenacao(CoordenacaoDto coordenacaoDto) {
		verificarDto(coordenacaoDto);
		Coordenacao coordenacao = new Coordenacao();
		coordenacao.setNome(coordenacaoDto.nome());
		coordenacao.setAtivo(coordenacaoDto.ativo());
		return coordenacaoRepository.save(coordenacao);
	}

	@Override
	public List<Coordenacao> getAllCoordenacoes() {
		return coordenacaoRepository.findAll();
	}

	@Override
	public List<CoordenacaoComResponsaveisDto> getAllCoordenacoesComResponsaveis(Integer idInstituicao) {
		verificarIdInstituicao(idInstituicao);
		
		// Apenas as coordenações vinculadas a esta instituição
		List<Coordenacao> coordenacoes = coordenacaoRepository.findCoordenacoesByInstituicao(idInstituicao);
		
		// Busca todos os responsáveis (CoordenadorCursoInstituicao) da instituição
		List<CoordenadorCursoInstituicao> responsaveis = coordenadorCursoInstituicaoRepository.findByInstituicaoId(idInstituicao);
		
		// Agrupa
		return coordenacoes.stream().map(c -> {
			List<UsuarioOverViewDto> coordenadores = responsaveis.stream()
				.filter(r -> r.getCoordenacao().getIdCoordenacao().equals(c.getIdCoordenacao()))
				.map(r -> new UsuarioOverViewDto(r.getUsuario()))
				.collect(Collectors.toMap(UsuarioOverViewDto::id, u -> u, (u1, u2) -> u1))
				.values().stream().collect(Collectors.toList());
				
			return new CoordenacaoComResponsaveisDto(c, coordenadores);
		}).collect(Collectors.toList());
	}

	@Override
	public Coordenacao getCoordenacaoById(Integer idCoordenacao) {
		verificarIdCoordenacao(idCoordenacao);
		return coordenacaoRepository.findById(idCoordenacao).get();
	}

	@Override
	@Transactional
	public Coordenacao updateCoordenacao(Integer idCoordenacao, CoordenacaoDto coordenacaoDto) {
		verificarDto(coordenacaoDto);
		Coordenacao coordenacao = getCoordenacaoById(idCoordenacao);
		coordenacao.setNome(coordenacaoDto.nome());
		coordenacao.setAtivo(coordenacaoDto.ativo());
		return coordenacaoRepository.save(coordenacao);
	}

	@Override
	@Transactional
	public void vincularCoordenacaoAInstituicao(Integer idCoordenacao, Integer idInstituicao) {
		verificarIdCoordenacao(idCoordenacao);
		verificarIdInstituicao(idInstituicao);
		// Verifica se já existe algum vínculo para evitar duplicidade
		boolean jaVinculado = coordenacaoVinculoRepository.existsByCoordenacaoIdAndInstituicaoId(idCoordenacao, idInstituicao);
		if (!jaVinculado) {
			Instituicao inst = instituicaoRepository.findById(idInstituicao)
				.orElseThrow(() -> new IdNotFoundException("Instituição não encontrada: " + idInstituicao));
			Coordenacao coord = coordenacaoRepository.findById(idCoordenacao)
				.orElseThrow(() -> new IdNotFoundException("Coordenação não encontrada: " + idCoordenacao));
			CoordenacaoVinculo vinculo = new CoordenacaoVinculo();
			vinculo.setInstituicao(inst);
			vinculo.setCoordenacao(coord);
			vinculo.setUsuario(null);  // sem professor atribuído, é só o vínculo institucional
			vinculo.setPrioridade(0);
			coordenacaoVinculoRepository.save(vinculo);
		}
	}

	@Override
	@Transactional
	public Coordenacao deleteCoordenacaoById(Integer idCoordenacao) {
		Coordenacao coordenacao = getCoordenacaoById(idCoordenacao);
		coordenacaoRepository.deleteById(idCoordenacao);
		return coordenacao;
	}

	@Override
	public Coordenacao getCoordenacaoByIdUsuarioAndInstituicao(Long idUsuario, Integer idInstituicao) {
		return coordenacaoRepository.findCoordenacaoByIdUsuarioAndInstituicao(idUsuario, idInstituicao)
				.orElseThrow(() -> new IdNotFoundException(
						String.format("Nenhuma coordenação encontrada para o usuário %d na instituição %d", idUsuario,
								idInstituicao)));
	}
}
