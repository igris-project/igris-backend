// com/datamonki/igris/academico/controller/GradeController.java
package com.datamonki.igris.microservices.sunny.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.datamonki.igris.common.response.ApiResponse;
import com.datamonki.igris.microservices.sunny.SunnyRequest;
import com.datamonki.igris.microservices.sunny.dto.GradeRequestDto;
import com.datamonki.igris.microservices.sunny.dto.SunnyGradeResponse;

@Controller
@RequestMapping("/grade")
public class GradeController {

    @Autowired
    private SunnyRequest sunnyRequest;

    @PostMapping("/gerar")
    public ResponseEntity<ApiResponse<SunnyGradeResponse>> gerarGrade(
            @RequestParam Integer semestre,
            @RequestParam Integer ano,
            @RequestParam Integer idInstituicao) {
        SunnyGradeResponse gradeResponse = sunnyRequest.generateGrade(semestre, ano, idInstituicao);
        
        ApiResponse<SunnyGradeResponse> response = new ApiResponse.Builder<SunnyGradeResponse>(
                HttpStatus.OK.value(), 
                "Grade gerada com sucesso"
            )
            .data(gradeResponse)
            .build();
        
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
    
    @PostMapping("/gerar-completa")
    public ResponseEntity<ApiResponse<SunnyGradeResponse>> gerarGradeCompleta(
            @RequestBody GradeRequestDto requestDto) {
        
        SunnyGradeResponse gradeResponse = sunnyRequest.generateGrade(
                requestDto.semestre(), 
                requestDto.ano(), 
                requestDto.idInstituicao()
        );
        
        ApiResponse<SunnyGradeResponse> response = new ApiResponse.Builder<SunnyGradeResponse>(
                HttpStatus.CREATED.value(), 
                "Grade completa gerada com sucesso"
            )
            .data(gradeResponse)
            .build();
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}