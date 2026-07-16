package com.duoc.cursos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.duoc.cursos.model.Curso;
import com.duoc.cursos.repository.CursoRepository;

@Service
public class CursoService {
    
    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    // Crear curso
    public Curso crearCurso(Curso curso) {
        return cursoRepository.save(curso);
    }

    // Listar cursos
    public List<Curso> listarCursos() {
        return cursoRepository.findAll();
    }

    // Eliminar un curso
    public void eliminarCurso(Long id) {
        cursoRepository.deleteById(id);
    }
}
