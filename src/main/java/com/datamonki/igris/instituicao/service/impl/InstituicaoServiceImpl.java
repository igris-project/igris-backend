package com.datamonki.igris.instituicao.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.common.exception.IdNotFoundException;
import com.datamonki.igris.common.exception.ValidationException;
import com.datamonki.igris.instituicao.dto.InstituicaoDto;
import com.datamonki.igris.instituicao.model.Instituicao;
import com.datamonki.igris.instituicao.repository.InstituicaoRepository;
import com.datamonki.igris.instituicao.service.InstituicaoService;

import jakarta.transaction.Transactional;

@Service
public class InstituicaoServiceImpl implements InstituicaoService {

	private final InstituicaoRepository instituicaoRepository;

	@Autowired
	public InstituicaoServiceImpl(InstituicaoRepository instituicaoRepository) {
		this.instituicaoRepository = instituicaoRepository;
	}


	/**
	 * Valida os dados do DTO de Instituição.
	 * @param instituicaoDto O DTO a ser validado.
	 * @throws ValidationException Se houver erros de validação.
	 */
	private void verificarDto(InstituicaoDto instituicaoDto) {
		List<String> messages = new ArrayList<>();
		if (instituicaoDto.nome() == null || instituicaoDto.nome().isBlank()) {
			messages.add("O nome da instituição não pode ser vazio.");
		} else if (instituicaoDto.nome().length() < 3 || instituicaoDto.nome().length() > 255) {
			messages.add("O nome da instituição deve ter entre 3 e 255 caracteres.");
		}
        if (instituicaoDto.ativo() == null) {
             messages.add("O status 'ativo' da instituição não pode ser nulo.");
        }

		if (!messages.isEmpty()) {
			throw new ValidationException(messages);
		}
	}

	/**
	 * Verifica se uma instituição com o ID especificado existe.
	 * @param id O ID da instituição.
	 * @throws IdNotFoundException Se a instituição não for encontrada.
	 */
	private void verificarId(Integer id) {
		if (id == null || !instituicaoRepository.existsById(id)) {
			throw new IdNotFoundException(
					"Não foi possível encontrar a instituição com o Id '" + id + "'.");
		}
	}

	@Override
	@Transactional
	public Instituicao createInstituicao(InstituicaoDto instituicaoDto) {
		verificarDto(instituicaoDto);
		Instituicao instituicao = new Instituicao();
		instituicao.setNome(instituicaoDto.nome());
		instituicao.setAtivo(true);
		return instituicaoRepository.save(instituicao);
	}

	@Override
	public List<Instituicao> getAllInstituicoes() {
		return instituicaoRepository.findAll();
	}

	@Override
	public Instituicao getInstituicaoById(Integer idInstituicao) {
		verificarId(idInstituicao);
		return instituicaoRepository.findById(idInstituicao).get();
	}

	@Override
	@Transactional
	public Instituicao updateInstituicao(Integer idInstituicao, InstituicaoDto instituicaoDto) {
		verificarDto(instituicaoDto);

		Instituicao instituicao = getInstituicaoById(idInstituicao); // Reutiliza getById que já faz a verificação do ID
		instituicao.setNome(instituicaoDto.nome());
        instituicao.setAtivo(instituicaoDto.ativo());

		return instituicaoRepository.save(instituicao);
	}

	@Override
	@Transactional // Adicionado Transactional
	public Instituicao deleteInstituicaoById(Integer idInstituicao) {
		Instituicao instituicao = getInstituicaoById(idInstituicao);
		instituicaoRepository.deleteById(idInstituicao);
		return instituicao;
	}

	@Override
	@Transactional // Adicionado Transactional
	public List<Instituicao> deleteAllInstituicoes() {
		List<Instituicao> instituicoes = instituicaoRepository.findAll();
		if (!instituicoes.isEmpty()) {
		    instituicaoRepository.deleteAll();
		}
		return instituicoes;
	}
}

