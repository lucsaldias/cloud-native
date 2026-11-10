package cl.duoc.cloud.controller;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.common.errors.InvalidConfigurationException;
import org.apache.kafka.common.errors.InvalidPartitionsException;
import org.apache.kafka.common.errors.InvalidReplicationFactorException;
import org.apache.kafka.common.errors.InvalidRequestException;
import org.apache.kafka.common.errors.InvalidTopicException;
import org.apache.kafka.common.errors.TopicExistsException;
import org.apache.kafka.common.errors.UnknownTopicOrPartitionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.cloud.service.KafkaAdminService;

@RestController
@RequestMapping("/api/admin/kafka")
public class KafkaAdminController {

    private final KafkaAdminService kafkaAdminService;

    public KafkaAdminController(KafkaAdminService kafkaAdminService) {
        this.kafkaAdminService = kafkaAdminService;
    }

    @GetMapping("/topics")
    public Set<String> listarTopicos() throws ExecutionException, InterruptedException {
        return kafkaAdminService.listarTopicos();
    }

    @GetMapping("/topics/{nombre}")
    public Map<String, Object> describirTopico(@PathVariable String nombre)
            throws ExecutionException, InterruptedException {
        return kafkaAdminService.describirTopico(nombre);
    }

    @PostMapping("/topics/{nombre}")
    public ResponseEntity<Map<String, String>> crearTopico(
            @PathVariable String nombre,
            @RequestParam(defaultValue = "3") int particiones,
            @RequestParam(defaultValue = "2") short replicas)
            throws ExecutionException, InterruptedException {
        kafkaAdminService.crearTopico(nombre, particiones, replicas);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Topico '" + nombre + "' creado correctamente."));
    }

    @PutMapping("/topics/{nombre}/partitions")
    public ResponseEntity<Map<String, String>> aumentarParticiones(
            @PathVariable String nombre,
            @RequestParam int total)
            throws ExecutionException, InterruptedException {
        kafkaAdminService.aumentarParticiones(nombre, total);
        return ResponseEntity.ok(Map.of("mensaje",
                "Topico '" + nombre + "' ahora tiene " + total + " particiones."));
    }

    @PutMapping("/topics/{nombre}/config")
    public ResponseEntity<Map<String, String>> modificarConfiguracion(
            @PathVariable String nombre,
            @RequestBody Map<String, String> cambios)
            throws ExecutionException, InterruptedException {
        kafkaAdminService.modificarConfiguracion(nombre, cambios);
        return ResponseEntity.ok(Map.of("mensaje",
                "Configuracion del topico '" + nombre + "' actualizada."));
    }

    @DeleteMapping("/topics/{nombre}")
    public ResponseEntity<Map<String, String>> eliminarTopico(@PathVariable String nombre)
            throws ExecutionException, InterruptedException {
        kafkaAdminService.eliminarTopico(nombre);
        return ResponseEntity.ok(Map.of("mensaje", "Topico '" + nombre + "' eliminado."));
    }

    // ------------------------------------------------------- Manejo de errores
    @ExceptionHandler(ExecutionException.class)
    public ResponseEntity<Map<String, String>> manejarErrorKafka(ExecutionException ex) {
        Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
        HttpStatus estado;

        if (causa instanceof UnknownTopicOrPartitionException) {
            estado = HttpStatus.NOT_FOUND;
        } else if (causa instanceof TopicExistsException) {
            estado = HttpStatus.CONFLICT;
        } else if (causa instanceof InvalidTopicException
                || causa instanceof InvalidPartitionsException
                || causa instanceof InvalidReplicationFactorException
                || causa instanceof InvalidConfigurationException
                || causa instanceof InvalidRequestException) {
            estado = HttpStatus.BAD_REQUEST;
        } else {
            estado = HttpStatus.BAD_GATEWAY;
        }

        return ResponseEntity.status(estado).body(Map.of("mensaje", String.valueOf(causa.getMessage())));
    }

    @ExceptionHandler(InterruptedException.class)
    public ResponseEntity<Map<String, String>> manejarInterrupcion(InterruptedException ex) {
        Thread.currentThread().interrupt();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("mensaje", "La operacion con Kafka fue interrumpida."));
    }
}