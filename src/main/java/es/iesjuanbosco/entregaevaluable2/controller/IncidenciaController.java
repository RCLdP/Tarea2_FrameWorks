package es.iesjuanbosco.entregaevaluable2.controller;

import es.iesjuanbosco.entregaevaluable2.entity.Estado;
import es.iesjuanbosco.entregaevaluable2.entity.Incidencia;
import es.iesjuanbosco.entregaevaluable2.service.IncidenciaService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/incidencias")
public class IncidenciaController {

    // Sin campo autor: aunque el cliente lo envie, se ignora
    public record NuevaIncidencia(@NotBlank String titulo, @NotBlank String descripcion) {}
    public record CambioEstado(@NotNull Estado estado) {}

    private final IncidenciaService service;

    public IncidenciaController(IncidenciaService service) {
        this.service = service;
    }

    @GetMapping
    public List<Incidencia> listar(Authentication auth) {
        return service.listar(auth);
    }

    @GetMapping("/{id}")
    public Incidencia obtener(@PathVariable Long id, Authentication auth) {
        return service.obtener(id, auth);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Incidencia crear(@Valid @RequestBody NuevaIncidencia body, Authentication auth) {
        return service.crear(body.titulo(), body.descripcion(), auth);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasAnyRole('TECNICO','ADMIN')")
    public Incidencia cambiarEstado(@PathVariable Long id, @Valid @RequestBody CambioEstado body) {
        return service.cambiarEstado(id, body.estado());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}