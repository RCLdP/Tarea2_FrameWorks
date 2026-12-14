package es.iesjuanbosco.entregaevaluable2.repository;

import es.iesjuanbosco.entregaevaluable2.entity.Incidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface IncidenciaRepository extends JpaRepository<Incidencia, Long> {
    List<Incidencia> findByAutorId(Long autorId);
}