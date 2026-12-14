package es.iesjuanbosco.entregaevaluable2.security;

import es.iesjuanbosco.entregaevaluable2.entity.Usuario;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expirationMs;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        // HMAC-SHA256 necesita una clave de al menos 32 bytes
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generarToken(Usuario u) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(String.valueOf(u.getId()))          // identificador del usuario
                .claim("roles", List.of(u.getRol()))         // roles
                .claim("username", u.getUsername())          // claim adicional no sensible
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + expirationMs)) // caducidad
                .signWith(key)
                .compact();
    }

    /** Valida firma y caducidad; lanza JwtException si el token no es valido. */
    public Claims validar(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }
}