package cl.duoc.cloud.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.duoc.cloud.entity.Recurso;
import cl.duoc.cloud.messaging.KafkaManager;
import cl.duoc.cloud.service.AssetEventPublisher;
import cl.duoc.cloud.service.RecursoService;

@CrossOrigin(origins="http://localhost:4200")
@RestController
@RequestMapping("/api/recursos")
public class RecursoController {

    @Autowired
    private RecursoService recursoService;

    @Autowired
    private AssetEventPublisher eventPublisher;

    @Autowired
    private KafkaManager kafkaManager;

    @GetMapping
    public List<Recurso> obtenerRecursos() {
        return recursoService.obtenerRecursos();
    }

    @PostMapping
    public Recurso guardarRecurso(@RequestBody Recurso rec) {
        Recurso nuevoRecurso = recursoService.guardarRecurso(rec);
        eventPublisher.publicarEventoAsset("NUEVO_ASSET_CREADO: " + nuevoRecurso.getNombreRecurso());
        kafkaManager.enviarEvento("NUEVO_ASSET_CREADO: " + nuevoRecurso.getNombreRecurso());
        return nuevoRecurso;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Recurso> obtenerRecursoPorId(@PathVariable("id") Integer id) {
        return recursoService.obtenerRecursoPorId(id)
            .map(recurso -> ResponseEntity.ok(recurso))
            .orElseGet(() -> ResponseEntity.<Recurso>notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Recurso> actualizarRecurso(@PathVariable("id") Integer id, @RequestBody Recurso rec) {
        return recursoService.actualizarRecurso(id, rec)
            .map(recursoActualizado -> {
                eventPublisher.publicarEventoAsset("ASSET_ACTUALIZADO_ID: " + id);
                kafkaManager.enviarEvento("ASSET_ACTUALIZADO_ID: " + id);
                return ResponseEntity.ok(recursoActualizado);
            })
            .orElseGet(() -> ResponseEntity.<Recurso>notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarRecursoPorId(@PathVariable("id") Integer id) {
        if (recursoService.eliminarRecursoPorId(id)) {
            eventPublisher.publicarEventoAsset("ASSET_ELIMINADO_ID: " + id);
            kafkaManager.enviarEvento("ASSET_ELIMINADO_ID: " + id);
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}