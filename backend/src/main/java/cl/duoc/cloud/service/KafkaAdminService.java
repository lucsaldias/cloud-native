package cl.duoc.cloud.service;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AlterConfigOp;
import org.apache.kafka.clients.admin.Config;
import org.apache.kafka.clients.admin.ConfigEntry;
import org.apache.kafka.clients.admin.NewPartitions;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.admin.TopicDescription;
import org.apache.kafka.common.config.ConfigResource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class KafkaAdminService {

    private static final Logger log = LoggerFactory.getLogger(KafkaAdminService.class);
    private final AdminClient adminClient;

    public KafkaAdminService(AdminClient adminClient) {
        this.adminClient = adminClient;
    }

    // Crear
    public void crearTopico(String nombreTopico, int numParticiones, short factorReplicacion)
            throws ExecutionException, InterruptedException {
        NewTopic newTopic = new NewTopic(nombreTopico, numParticiones, factorReplicacion);
        adminClient.createTopics(Collections.singleton(newTopic)).all().get();
        log.info("[Kafka Admin] Topico creado: {} ({} particiones, {} replicas)",
                nombreTopico, numParticiones, factorReplicacion);
    }

    // Consultar
    public Set<String> listarTopicos() throws ExecutionException, InterruptedException {
        return adminClient.listTopics().names().get();
    }

    public Map<String, Object> describirTopico(String nombreTopico)
            throws ExecutionException, InterruptedException {
        TopicDescription descripcion = adminClient
                .describeTopics(Collections.singleton(nombreTopico))
                .allTopicNames().get()
                .get(nombreTopico);

        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombreTopico);
        Config config = adminClient
                .describeConfigs(Collections.singleton(recurso))
                .all().get()
                .get(recurso);

        Map<String, String> configuracion = new TreeMap<>();
        for (ConfigEntry entrada : config.entries()) {
            configuracion.put(entrada.name(), entrada.value());
        }

        int replicas = descripcion.partitions().isEmpty()
                ? 0
                : descripcion.partitions().get(0).replicas().size();

        Map<String, Object> resultado = new LinkedHashMap<>();
        resultado.put("nombre", descripcion.name());
        resultado.put("particiones", descripcion.partitions().size());
        resultado.put("replicas", replicas);
        resultado.put("configuracion", configuracion);
        return resultado;
    }

    // Modificar
    public void aumentarParticiones(String nombreTopico, int totalParticiones)
            throws ExecutionException, InterruptedException {
        adminClient.createPartitions(
                Map.of(nombreTopico, NewPartitions.increaseTo(totalParticiones))).all().get();
        log.info("[Kafka Admin] Topico {} ahora tiene {} particiones", nombreTopico, totalParticiones);
    }

    // Ejemplo de cambios: {"retention.ms": "86400000", "cleanup.policy": "delete"}
    public void modificarConfiguracion(String nombreTopico, Map<String, String> cambios)
            throws ExecutionException, InterruptedException {
        ConfigResource recurso = new ConfigResource(ConfigResource.Type.TOPIC, nombreTopico);
        Collection<AlterConfigOp> operaciones = cambios.entrySet().stream()
                .map(e -> new AlterConfigOp(
                        new ConfigEntry(e.getKey(), e.getValue()), AlterConfigOp.OpType.SET))
                .toList();
        adminClient.incrementalAlterConfigs(Map.of(recurso, operaciones)).all().get();
        log.info("[Kafka Admin] Configuracion de {} modificada: {}", nombreTopico, cambios);
    }

    // Eliminar
    public void eliminarTopico(String nombreTopico) throws ExecutionException, InterruptedException {
        adminClient.deleteTopics(Collections.singleton(nombreTopico)).all().get();
        log.info("[Kafka Admin] Topico eliminado: {}", nombreTopico);
    }
}