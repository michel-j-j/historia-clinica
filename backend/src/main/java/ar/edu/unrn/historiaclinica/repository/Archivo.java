package ar.edu.unrn.historiaclinica.repository;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Entity
@Table(name = "archivo")
@Getter
@NoArgsConstructor
public class Archivo {
    @Id
    private String id;
    @Column(length = 6 * 1024 * 1024, nullable = false)
    private byte[] contenido;

    public Archivo(byte[] contenido) {
        this.id = UUID.randomUUID().toString();
        this.contenido = contenido;
    }
}
