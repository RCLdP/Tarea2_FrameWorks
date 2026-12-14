package es.iesjuanbosco.entregaevaluable2.service;

import es.iesjuanbosco.entregaevaluable2.entity.Estado;
import es.iesjuanbosco.entregaevaluable2.entity.Incidencia;
import es.iesjuanbosco.entregaevaluable2.entity.Usuario;
import es.iesjuanbosco.entregaevaluable2.repository.IncidenciaRepository;
import es.iesjuanbosco.entregaevaluable2.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class IncidenciaService {

    private final IncidenciaRepository incidencias;
    private final UsuarioRepository usuarios;

    public IncidenciaService(IncidenciaRepository incidencias, UsuarioRepository usuarios) {
        this.incidencias = incidencias;
        this.usuarios = usuarios;
    }

    private boolean puedeVerTodas(Authentication auth) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO") || a.getAuthority().equals("ROLE_ADMIN"));
    }

    public List<Incidencia> listar(Authentication auth) {
        if (puedeVerTodas(auth)) return incidencias.findAll();
        return incidencias.findByAutorId((Long) auth.getPrincipal());
    }

    public Incidencia obtener(Long id, Authentication auth) {
        Incidencia inc = incidencias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada"));
        // Reto principal: un USER solo puede ver la incidencia si es el autor (identidad sacada del JWT)
        if (!puedeVerTodas(auth) && !inc.getAutor().getId().equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No puedes consultar incidencias de otro usuario");
        }
        return inc;
    }

    public Incidencia crear(String titulo, String descripcion, Authentication auth) {
        // El autor sale de la autenticacion, nunca del cuerpo de la peticion
        Usuario autor = usuarios.findById((Long) auth.getPrincipal())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no existe"));
        Incidencia inc = new Incidencia();
        inc.setTitulo(titulo);
        inc.setDescripcion(descripcion);
        inc.setFechaCreacion(LocalDateTime.now());
        inc.setEstado(Estado.ABIERTA);
        inc.setAutor(autor);
        return incidencias.save(inc);
    }

    public Incidencia cambiarEstado(Long id, Estado estado) {
        Incidencia inc = incidencias.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada"));
        inc.setEstado(estado);
        return incidencias.save(inc);
    }

    public void eliminar(Long id) {
        if (!incidencias.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Incidencia no encontrada");
        }
        incidencias.deleteById(id);
    }
}