package es.iesjuanbosco.entregaevaluable2.controller;

import es.iesjuanbosco.entregaevaluable2.entity.Usuario;
import es.iesjuanbosco.entregaevaluable2.repository.UsuarioRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/usuarios")
@PreAuthorize("hasRole('ADMIN')") // ademas de la regla en SecurityConfig
public class UsuarioController {

    public record CambioRol(@NotBlank String rol) {}

    private final UsuarioRepository usuarios;

    public UsuarioController(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping
    public List<Usuario> listar() {
        return usuarios.findAll();
    }

    @PutMapping("/{id}/rol")
    public Usuario cambiarRol(@PathVariable Long id, @Valid @RequestBody CambioRol body) {
        if (!Usuario.ROLES_VALIDOS.contains(body.rol())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rol no valido. Admitidos: " + Usuario.ROLES_VALIDOS);
        }
        Usuario u = usuarios.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));
        u.setRol(body.rol());
        return usuarios.save(u);
    }
}