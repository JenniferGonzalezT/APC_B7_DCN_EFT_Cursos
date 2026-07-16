package com.duoc.cursos.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.duoc.cursos.config.RabbitMQConfig;
import com.duoc.cursos.dto.InscripcionRequestDTO;
import com.duoc.cursos.repository.CursoRepository;

@Service
public class InscripcionProducer {

    private final CursoRepository cursoRepository;
    private final RabbitTemplate rabbitTemplate;

    public InscripcionProducer(CursoRepository cursoRepository,
                        RabbitTemplate rabbitTemplate) {
        this.cursoRepository = cursoRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Procesar inscripcion y enviarla a RabbitMQ
     */
    public void procesarInscripcion(InscripcionRequestDTO inscripcionRequestDTO) {
        // Validar existencia del curso
        cursoRepository.findById(inscripcionRequestDTO.getCursoId())
            .orElseThrow(() -> new RuntimeException("Curso no encontrado"));

        // Envio a la cola de RabbitMQ
        enviarAColaMQ(inscripcionRequestDTO);
    }

    /**
     * Método Productor para enviar a la cola MQ
     */
    private void enviarAColaMQ(InscripcionRequestDTO inscripcionRequestDTO) {
        System.out.println("====== PRODUCER: Iniciando envío a RabbitMQ ======");
        
        try {
            rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE, 
                RabbitMQConfig.ROUTING_KEY, 
                inscripcionRequestDTO
            );
            System.out.println("====== PRODUCER: Inscripcion encolada con éxito ======");

        } catch (Exception e) {
            System.err.println("====== PRODUCER: Error al enviar a RabbitMQ ======");
            e.printStackTrace();
        }
    }
}
