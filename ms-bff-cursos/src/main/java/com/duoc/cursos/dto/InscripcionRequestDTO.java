package com.duoc.cursos.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InscripcionRequestDTO {

    @NotNull(message = "El id de estudiante no puede ser nulo.")
    private Long estudianteId;

    @NotNull(message = "El id del curso no puede ser nulo.")
    private Long cursoId;
}
