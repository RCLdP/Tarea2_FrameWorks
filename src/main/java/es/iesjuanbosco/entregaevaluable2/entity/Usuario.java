package es.iesjuanbosco.entregaevaluable2.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
public class Usuario {

    public static final java.util.Set<String> ROLES_VALIDOS = java.util.Set.of("ROLE_USER", "ROLE_TECNICO", "ROLE_ADMIN");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @JsonIgnore // nunca se devuelve el hash en el JSON
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String rol;

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
}