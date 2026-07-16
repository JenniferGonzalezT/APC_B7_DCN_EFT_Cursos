package com.duoc.inscripciones.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.duoc.inscripciones.model.Inscripcion;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
}
