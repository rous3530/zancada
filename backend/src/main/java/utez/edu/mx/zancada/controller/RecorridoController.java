package utez.edu.mx.zancada.controller;

import utez.edu.mx.zancada.model.Mision;
import utez.edu.mx.zancada.model.Recorrido;
import utez.edu.mx.zancada.repository.MisionRepository;
import utez.edu.mx.zancada.repository.RecorridoRepository;
import utez.edu.mx.zancada.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recorridos")
@CrossOrigin(origins = "*")
public class RecorridoController {

    private final RecorridoRepository recorridoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MisionRepository misionRepository;

    public RecorridoController(
            RecorridoRepository recorridoRepository,
            UsuarioRepository usuarioRepository,
            MisionRepository misionRepository
    ) {
        this.recorridoRepository = recorridoRepository;
        this.usuarioRepository = usuarioRepository;
        this.misionRepository = misionRepository;
    }

    @PostMapping
    public ResponseEntity<Recorrido> guardarRecorrido(@RequestBody Recorrido recorrido) {
        Recorrido guardado = recorridoRepository.save(recorrido);

        // Actualiza los kilómetros totales y misiones completadas del usuario en MySQL
        usuarioRepository.findById(recorrido.getUsuarioId()).ifPresent(usuario -> {
            double nuevaDistancia = usuario.getDistanciaTotalKm() + recorrido.getDistanciaKm();
            usuario.setDistanciaTotalKm(nuevaDistancia);

            List<Mision> misiones = misionRepository.findAll();
            int completadas = (int) misiones.stream()
                    .filter(m -> nuevaDistancia >= m.getMetaKm())
                    .count();
            usuario.setMisionesCompletadas(completadas);

            usuarioRepository.save(usuario);
        });

        return ResponseEntity.ok(guardado);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Recorrido>> obtenerRecorridos(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(recorridoRepository.findByUsuarioIdOrderByIdDesc(usuarioId));
    }

    @PatchMapping("/{id}/favorito")
    public ResponseEntity<Recorrido> cambiarFavorito(
            @PathVariable Long id,
            @RequestParam("valor") boolean valor
    ) {
        return recorridoRepository.findById(id)
                .map(rec -> {
                    rec.setFavorite(valor);
                    return ResponseEntity.ok(recorridoRepository.save(rec));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}