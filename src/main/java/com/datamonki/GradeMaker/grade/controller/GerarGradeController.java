package com.datamonki.GradeMaker.grade.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datamonki.GradeMaker.common.response.ApiResponse;
import com.datamonki.GradeMaker.grade.service.GerarGradeJavaV1Service;
import com.datamonki.GradeMaker.grade.service.GerarGradeService;

@RestController
@RequestMapping("/gerar-grade")
public class GerarGradeController {
	
	@Autowired
	private GerarGradeService gerarGradeService;
	
	@Autowired
	private GerarGradeJavaV1Service gerarGradeJavaV1Service;
	
	@GetMapping("/genetico/v2")
	public ResponseEntity<ApiResponse> getByGradeGen2() {
	        return gerarGradeService.getByGradeGenV2();
	}
	

	@GetMapping("/genetico/v3")
	public ResponseEntity<ApiResponse> getByGradeGen3() {
	        return gerarGradeService.getByGradeGenV3();
	}

    @GetMapping("/java/v1")
	public ResponseEntity<ApiResponse> getByGradeJavaV1() {
	        return gerarGradeJavaV1Service.getByGradeJavaV1();
	}
	
}
