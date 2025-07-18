package com.datamonki.igris.academico.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.DiaSemana;

@Service
public interface DiaSemanaService {

	List<DiaSemana> getAll();

}
