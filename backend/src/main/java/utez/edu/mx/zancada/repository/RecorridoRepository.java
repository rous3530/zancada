package utez.edu.mx.zancada.repository;

import utez.edu.mx.zancada.model.Recorrido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecorridoRepository extends JpaRepository<Recorrido, Long> {
    List<Recorrido> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}