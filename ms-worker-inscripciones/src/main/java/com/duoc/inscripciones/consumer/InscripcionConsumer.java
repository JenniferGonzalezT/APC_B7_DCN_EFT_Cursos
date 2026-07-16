package com.duoc.inscripciones.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.duoc.inscripciones.config.RabbitMQConfig;
import com.duoc.inscripciones.dto.InscripcionDTO;
import com.duoc.inscripciones.model.Inscripcion;
import com.duoc.inscripciones.repository.InscripcionRepository;
import com.duoc.inscripciones.service.ComprobanteService;

@Component
public class InscripcionConsumer {
    
    private final InscripcionRepository inscripcionRepository;
    private final ComprobanteService comprobanteService;

    public InscripcionConsumer(InscripcionRepository inscripcionRepository,
                               ComprobanteService comprobanteService
    ) {
        this.inscripcionRepository = inscripcionRepository;
        this.comprobanteService = comprobanteService;
    }

    @RabbitListener(queues = RabbitMQConfig.COLA_PRINCIPAL)
    public void consumirInscripcion(InscripcionDTO inscripcionDTO) throws Exception {
        System.out.println("====== CONSUMER: Mensaje recibido desde la Cola ======");

        try {
            Inscripcion nuevaInscripcion = new Inscripcion();
            nuevaInscripcion.setEstudianteId(inscripcionDTO.getEstudianteId());
            nuevaInscripcion.setCursoId(inscripcionDTO.getCursoId());

            // 1. Guardamos en la base de datos del microservicio (Oracle)
            nuevaInscripcion = inscripcionRepository.save(nuevaInscripcion);
            System.out.println("====== CONSUMER: Inscripción guardada exitosamente en BD ======");

            // 2. Generamos el comprobante en EFS y lo subimos a S3
            comprobanteService.generarYSubirComprobante(nuevaInscripcion);

        } catch (Exception e) {
            System.err.println("ERROR procesando la inscripción: " + e.getMessage());
            System.err.println("Reenviando mensaje a la Cola de Errores...");
            throw e; 
        }
    }
}
