package com.datamonki.igris.academico.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.datamonki.igris.academico.model.Turno;

@Service
public interface TurnoService {
	
	List<Turno> getAll();
	
}
