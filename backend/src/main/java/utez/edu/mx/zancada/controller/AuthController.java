package utez.edu.mx.zancada.controller;

import utez.edu.mx.zancada.dto.LoginRequest;
import utez.edu.mx.zancada.dto.RegisterRequest;
import utez.edu.mx.zancada.dto.UsuarioDto;
import utez.edu.mx.zancada.model.Usuario;
import utez.edu.mx.zancada.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UsuarioRepository usuarioRepository;

    public AuthController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (usuarioRepository.existsByCorreo(request.getCorreo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El correo ya está registrado");
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.getNombre());
        nuevo.setCorreo(request.getCorreo());
        nuevo.setPassword(request.getPassword());
        nuevo.setEdad(request.getEdad());
        nuevo.setPesoKg(request.getPesoKg());
        nuevo.setDistanciaTotalKm(0.0);
        nuevo.setMisionesCompletadas(0);

        Usuario guardado = usuarioRepository.save(nuevo);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioDto.fromEntity(guardado));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        return usuarioRepository.findByCorreo(request.getCorreo())
                .filter(u -> u.getPassword().equals(request.getPassword()))
                .<ResponseEntity<?>>map(u -> ResponseEntity.ok(UsuarioDto.fromEntity(u)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas"));
    }
}