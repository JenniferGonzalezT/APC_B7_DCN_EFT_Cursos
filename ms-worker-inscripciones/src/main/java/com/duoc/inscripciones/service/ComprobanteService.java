package com.duoc.inscripciones.service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.duoc.inscripciones.model.Inscripcion;

import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

@Service
public class ComprobanteService {

    private final S3Client s3Client;

    @Value("${app.aws.s3.bucket}")
    private String bucketName;

    @Value("${app.efs.path}")
    private String efsPath;

    public ComprobanteService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    // Método para generar el archivo y subirlo
    public void generarYSubirComprobante(Inscripcion inscripcion) throws Exception {
        // 1. Definir nombre y contenido del archivo
        String nombreArchivo = "comprobante_est_" + inscripcion.getEstudianteId() + "_curso_" + inscripcion.getCursoId() + ".txt";
        String contenido = "--- COMPROBANTE DE INSCRIPCION ---\n" +
                           "ID Registro DB: " + inscripcion.getId() + "\n" +
                           "Estudiante ID: " + inscripcion.getEstudianteId() + "\n" +
                           "Curso ID: " + inscripcion.getCursoId() + "\n" +
                           "Fecha de Proceso: " + inscripcion.getFecha() + "\n" +
                           "Estado: Confirmado en Sistema.";

        // 2. Guardar en el almacenamiento temporal (EFS)
        Path directorioEfs = Paths.get(efsPath);
        if (!Files.exists(directorioEfs)) {
            Files.createDirectories(directorioEfs);
        }
        Path rutaArchivo = directorioEfs.resolve(nombreArchivo);
        Files.write(rutaArchivo, contenido.getBytes());
        System.out.println("====== EFS: Archivo guardado temporalmente en " + rutaArchivo.toString() + " ======");

        // 3. Subir el archivo desde el EFS hacia AWS S3
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key("inscripciones/" + nombreArchivo) // Se guardará en la carpeta inscripciones/ de S3
                .build();
        
        s3Client.putObject(putRequest, RequestBody.fromFile(rutaArchivo.toFile()));
        System.out.println("====== S3: Archivo subido exitosamente a la nube ======");
    }

    // Método para descargar/leer el comprobante desde S3
    public String leerComprobanteDesdeS3(Long estudianteId, Long cursoId) {
        String nombreArchivo = "inscripciones/comprobante_est_" + estudianteId + "_curso_" + cursoId + ".txt";
        
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(nombreArchivo)
                .build();

        ResponseBytes<GetObjectResponse> s3ObjectBytes = s3Client.getObjectAsBytes(getRequest);
        return new String(s3ObjectBytes.asByteArray());
    }
}
