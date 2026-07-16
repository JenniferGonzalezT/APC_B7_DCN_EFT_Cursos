package com.duoc.inscripciones.controller;

import com.duoc.inscripciones.service.ComprobanteService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comprobantes")
public class InscripcionController {

    private final ComprobanteService comprobanteService;

    public InscripcionController(ComprobanteService comprobanteService) {
        this.comprobanteService = comprobanteService;
    }

    // GET /api/comprobantes/estudiante/{estudianteId}/curso/{cursoId}
    @GetMapping("/estudiante/{estudianteId}/curso/{cursoId}")
    public ResponseEntity<String> descargarComprobante(
            @PathVariable Long estudianteId, 
            @PathVariable Long cursoId) {
        
        try {
            String contenidoComprobante = comprobanteService.leerComprobanteDesdeS3(estudianteId, cursoId);
            return ResponseEntity.ok(contenidoComprobante);
        } catch (Exception e) {
            return ResponseEntity.status(404).body("Comprobante no encontrado en S3. Es posible que la inscripción aún esté en proceso o haya fallado.");
        }
    }
}
