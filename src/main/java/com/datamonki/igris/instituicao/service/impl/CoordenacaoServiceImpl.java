package com.datamonki.igris.instituicao.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.dto.CoordenacaoDto;
import com.datamonki.igris.instituicao.model.Coordenacao;
import com.datamonki.igris.instituicao.repository.CoordenacaoRepository;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository; // Adicionado para validação
import com.datamonki.igris.instituicao.service.CoordenacaoService;

import jakarta.transaction.Transactional;

@Service
public class CoordenacaoServiceImpl implements CoordenacaoService {

	@Autowired
	private CoordenacaoRepository coordenacaoRepository;

	@Autowired
	private InstituicaoRepository instituicaoRepository; 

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
	public Coordenacao createCoordenacao(CoordenacaoDto coordenacaoDto, Integer idInstituicao) {
		verificarDto(coordenacaoDto);
		verificarIdInstituicao(idInstituicao); // Valida a instituição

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
	public Coordenacao getCoordenacaoById(Integer idCoordenacao) {
		verificarIdCoordenacao(idCoordenacao);
		return coordenacaoRepository.findById(idCoordenacao).get();
	}

	@Override
	@Transactional
	public Coordenacao updateCoordenacao(Integer idCoordenacao, CoordenacaoDto coordenacaoDto, Integer idInstituicao) {
		verificarDto(coordenacaoDto);
		verificarIdInstituicao(idInstituicao);
		
		// Busca a coordenação existente
		Coordenacao coordenacao = getCoordenacaoById(idCoordenacao); 

		coordenacao.setNome(coordenacaoDto.nome());
		coordenacao.setAtivo(coordenacaoDto.ativo());

		return coordenacaoRepository.save(coordenacao);
	}

	@Override
	@Transactional
	public Coordenacao deleteCoordenacaoById(Integer idCoordenacao) {
		Coordenacao coordenacao = getCoordenacaoById(idCoordenacao);
		coordenacaoRepository.deleteById(idCoordenacao);
		return coordenacao;
	}

	@Override
	@Transactional
	public List<Coordenacao> deleteAllCoordenacoes() {
		List<Coordenacao> coordenacoes = coordenacaoRepository.findAll();
		coordenacaoRepository.deleteAll();
		return coordenacoes;
	}

	@Override
	public Coordenacao getCoordenacaoByIdUsuarioAndInstituicao(Long idUsuario, Integer idInstituicao) {
		return coordenacaoRepository.findCoordenacaoByIdUsuarioAndInstituicao(idUsuario, idInstituicao)
				.orElseThrow(() -> new IdNotFoundException(
						String.format("Nenhuma coordenação encontrada para o usuário %d na instituição %d", idUsuario,
								idInstituicao)));
	}
}
