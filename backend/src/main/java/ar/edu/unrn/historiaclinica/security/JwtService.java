package ar.edu.unrn.historiaclinica.security;

import ar.edu.unrn.historiaclinica.model.Rol;
import ar.edu.unrn.historiaclinica.web.Dtos.SesionResponse;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey clave;
    private final Duration duracion;
    private final Clock clock;

    public JwtService(@Value("${app.jwt.secret}") String secreto,
                      @Value("${app.jwt.duracion}") Duration duracion, Clock clock) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.duracion = duracion;
        this.clock = clock;
    }

    public Duration duracion() {
        return duracion;
    }

    public String generar(SesionResponse sesion) {
        return Jwts.builder()
                .subject(sesion.id())
                .claim("nombre", sesion.nombre())
                .claim("rol", sesion.rol().name())
                .expiration(Date.from(clock.instant().plus(duracion)))
                .signWith(clave)
                .compact();
    }

    /** Lanza JwtException si el token es inválido o está vencido. */
    public SesionResponse leer(String token) {
        Claims claims = Jwts.parser().verifyWith(clave).clock(() -> Date.from(clock.instant()))
                .build().parseSignedClaims(token).getPayload();
        return new SesionResponse(claims.getSubject(), claims.get("nombre", String.class),
                Rol.valueOf(claims.get("rol", String.class)));
    }
}
