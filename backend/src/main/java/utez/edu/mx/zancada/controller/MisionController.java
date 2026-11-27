package utez.edu.mx.zancada.controller;

import utez.edu.mx.zancada.model.Mision;
import utez.edu.mx.zancada.repository.MisionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/misiones")
@CrossOrigin(origins = "*")
public class MisionController {

    private final MisionRepository misionRepository;

    public MisionController(MisionRepository misionRepository) {
        this.misionRepository = misionRepository;
    }

    @GetMapping
    public ResponseEntity<List<Mision>> obtenerMisiones() {
        return ResponseEntity.ok(misionRepository.findAll());
    }

    @Bean
    CommandLineRunner cargarMisionesIniciales(MisionRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Mision("Primeros Pasos", "Camina tus primeros 2 km", 2.0),
                        new Mision("Explorador Urbano", "Acumula 10 km en recorridos", 10.0),
                        new Mision("Maratonista UTEZ", "Alcanza los 42 km totales", 42.0)
                ));
            }
        };
    }
}