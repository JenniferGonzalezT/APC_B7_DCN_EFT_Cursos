package com.duoc.inscripciones.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "INSCRIPCIONES")
@Data
public class Inscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "estudiante_id", nullable = false)
    private Long estudianteId;

    @Column(name = "curso_id", nullable = false)
    private Long cursoId;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @PrePersist
    public void setFechaActual() {
        if(this.fecha == null) {
            this.fecha = LocalDateTime.now();
        }
    }
}
