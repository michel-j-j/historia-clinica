package ar.edu.unrn.historiaclinica.web;

import ar.edu.unrn.historiaclinica.security.JwtFilter;
import ar.edu.unrn.historiaclinica.security.JwtService;
import ar.edu.unrn.historiaclinica.service.AuthService;
import ar.edu.unrn.historiaclinica.web.Dtos.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    private final JwtService jwt;

    public AuthController(AuthService auth, JwtService jwt) {
        this.auth = auth;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public ResponseEntity<SesionResponse> login(@Valid @RequestBody LoginRequest datos) {
        SesionResponse sesion = auth.autenticar(datos);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie(jwt.generar(sesion), jwt.duracion()))
                .body(sesion);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, cookie("", Duration.ZERO))
                .build();
    }

    @GetMapping("/me")
    public SesionResponse me(@AuthenticationPrincipal SesionResponse sesion) {
        return sesion;
    }

    private String cookie(String valor, Duration duracion) {
        return ResponseCookie.from(JwtFilter.COOKIE, valor)
                .httpOnly(true).sameSite("Strict").path("/api").maxAge(duracion).build().toString();
    }
}
