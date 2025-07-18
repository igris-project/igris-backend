package com.datamonki.igris.academico.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.Turno;
import com.datamonki.igris.academico.repository.TurnoRepository;
import com.datamonki.igris.academico.service.TurnoService;

@Service
public class TurnoServiceImpl implements TurnoService{
	
	@Autowired
	private TurnoRepository turnoRepository;
	
	
	public List<Turno> getAll(){
		List<Turno> turnos = turnoRepository.findAll();
		
		return turnos;
	}
}
