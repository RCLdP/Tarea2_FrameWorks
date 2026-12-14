package es.iesjuanbosco.entregaevaluable2.controller;

import es.iesjuanbosco.entregaevaluable2.entity.Usuario;
import es.iesjuanbosco.entregaevaluable2.repository.UsuarioRepository;
import es.iesjuanbosco.entregaevaluable2.security.JwtService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    // El DTO no tiene campo de rol: el cliente no puede elegirlo
    public record Credenciales(@NotBlank @Size(min = 3, max = 50) String username,
                               @NotBlank @Size(min = 4, max = 100) String password) {}

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwtService) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Usuario registrar(@Valid @RequestBody Credenciales c) {
        if (usuarios.existsByUsername(c.username())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        Usuario u = new Usuario();
        u.setUsername(c.username());
        u.setPassword(encoder.encode(c.password())); // BCrypt
        u.setRol("ROLE_USER");                        // rol inicial fijo
        return usuarios.save(u);
    }

    @PostMapping("/login")
    public Map<String, String> login(@Valid @RequestBody Credenciales c) {
        Usuario u = usuarios.findByUsername(c.username())
                .filter(x -> encoder.matches(c.password(), x.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));
        return Map.of("token", jwtService.generarToken(u));
    }
}