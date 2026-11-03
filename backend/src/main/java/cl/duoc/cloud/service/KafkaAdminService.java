package cl.duoc.cloud.service;

import org.apache.kafka.clients.admin.*;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutionException;

@Service
public class KafkaAdminService {
    
    private final AdminClient adminClient;

    public KafkaAdminService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    public void crearTopico(String nombreTopico, int numParticiones, short factorReplicacion) throws ExecutionException, InterruptedException {
        NewTopic newTopic = new NewTopic(nombreTopico, numParticiones, factorReplicacion);
        adminClient.createTopics(Collections.singleton(newTopic)).all().get();
    }

    public void eliminarTopico(String nombreTopico) throws ExecutionException, InterruptedException {
        adminClient.deleteTopics(Collections.singleton(nombreTopico)).all().get();
    }

    public Map<String, TopicDescription> obtenerDetallesTopicos(String nombreTopico) throws ExecutionException, InterruptedException {
        return adminClient.describeTopics(Collections.singleton(nombreTopico)).allTopicNames().get();
    }
}
