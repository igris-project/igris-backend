package com.datamonki.igris.academico.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.DiaSemana;
import com.datamonki.igris.academico.repository.DiaSemanaRepository;
import com.datamonki.igris.academico.service.DiaSemanaService;

@Service
public class DiaSemanaServiceImpl implements DiaSemanaService {

	@Autowired
	private DiaSemanaRepository repository;

	@Override
	public List<DiaSemana> getAll() {
		List<DiaSemana> lista = repository.findAll();
		return lista;
	}

}
