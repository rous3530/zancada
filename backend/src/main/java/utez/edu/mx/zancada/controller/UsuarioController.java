package utez.edu.mx.zancada.controller;

import utez.edu.mx.zancada.dto.UpdateProfileRequest;
import utez.edu.mx.zancada.dto.UsuarioDto;
import utez.edu.mx.zancada.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioDto> actualizarPerfil(
            @PathVariable Long id,
            @RequestBody UpdateProfileRequest request
    ) {
        return usuarioRepository.findById(id)
                .map(usuario -> {
                    usuario.setNombre(request.getNombre());
                    usuario.setEdad(request.getEdad());
                    usuario.setPesoKg(request.getPesoKg());
                    return ResponseEntity.ok(UsuarioDto.fromEntity(usuarioRepository.save(usuario)));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}