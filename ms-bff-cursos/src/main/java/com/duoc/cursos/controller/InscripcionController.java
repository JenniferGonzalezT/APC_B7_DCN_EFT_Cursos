package com.duoc.cursos.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.duoc.cursos.dto.InscripcionRequestDTO;
import com.duoc.cursos.producer.InscripcionProducer;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {
    
    private final InscripcionProducer inscripcionProducer;

    public InscripcionController(InscripcionProducer inscripcionProducer) {
        this.inscripcionProducer = inscripcionProducer;
    }

    // POST /api/inscripciones - Generar inscripción
    @PostMapping
    public ResponseEntity<String> generarInscripcion(@Valid @RequestBody InscripcionRequestDTO request) {
        inscripcionProducer.procesarInscripcion(request);
        
        return ResponseEntity.ok("Procesando inscripción para estudiante id: "
            + request.getEstudianteId()
            + " en el curso id: "
            + request.getCursoId()
        );
    }
}
