package cl.duoc.cloud.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component 
public class KafkaManager {
    
    private static final Logger log = LoggerFactory.getLogger(KafkaManager.class);
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaManager(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // productor kafka
    public void enviarMensaje(String topico, String mensaje) {
        log.info("[Kafka] Publicando mensaje en el topico {} : {}", topico, mensaje);
        kafkaTemplate.send(topico, mensaje);
    }

    // consumidor kafka
    @KafkaListener(topics = "assetmania-events", groupId = "asset-group")
    public void recibirMensaje(String mensaje) {
        try {
            log.info("[Kafka] mensaje recibido del topico: {}", mensaje);
            // procesamiento
        } catch (Exception e) {
            log.error("[Kafka] error procesando evento de kafka: {}", mensaje, e);
        }
    }
}
