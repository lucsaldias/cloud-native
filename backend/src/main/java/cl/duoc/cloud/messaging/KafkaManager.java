package cl.duoc.cloud.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import cl.duoc.cloud.config.KafkaConfig;

@Component
public class KafkaManager {

    private static final Logger log = LoggerFactory.getLogger(KafkaManager.class);
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaManager(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // Productor
    public void enviarEvento(String mensaje) {
        enviarMensaje(KafkaConfig.TOPIC_EVENTOS, mensaje);
    }

    public void enviarMensaje(String topico, String mensaje) {
        log.info("[Kafka] Publicando en el topico {}: {}", topico, mensaje);
        try {
            kafkaTemplate.send(topico, mensaje).whenComplete((resultado, error) -> {
                if (error != null) {
                    log.error("[Kafka] No se pudo publicar en {}: {}", topico, error.getMessage());
                } else {
                    log.info("[Kafka] Publicado en {} (particion {}, offset {})",
                            topico,
                            resultado.getRecordMetadata().partition(),
                            resultado.getRecordMetadata().offset());
                }
            });
        } catch (Exception e) {
            // Un problema con Kafka no debe tumbar la peticion HTTP del usuario.
            log.error("[Kafka] Error al enviar al topico {}", topico, e);
        }
    }

    // Consumidores
    @KafkaListener(topics = KafkaConfig.TOPIC_EVENTOS,
                   groupId = "${spring.kafka.consumer.group-id:assetmania-group}")
    public void recibirMensaje(String mensaje) {
        log.info("[Kafka] Mensaje recibido: {}", mensaje);

        // Igual que en RabbitMQ: un mensaje con "ERROR" simula una falla de procesamiento.
        // El error handler reintenta y luego lo manda al topico DLT.
        if (mensaje.contains("ERROR")) {
            throw new IllegalStateException("Procesamiento fallido voluntario para mandar a DLT");
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_EVENTOS_DLT,
                   groupId = "${spring.kafka.consumer.group-id:assetmania-group}-dlt")
    public void registrarMensajeDlt(String mensajeFallido) {
        log.warn("[Kafka] ALERTA DLT: mensaje no procesado: {}", mensajeFallido);
    }
}