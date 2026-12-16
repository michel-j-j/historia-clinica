package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.UUID;

@Document("profesionales")
@Getter
@NoArgsConstructor
public class Profesional {
    @Id
    private String id;
    @Indexed(unique = true)
    private String dni;
    private String nombre;
    private String apellido;
    private String matricula;
    private String passwordHash;

    public Profesional(String dni, String nombre, String apellido, String matricula, String passwordHash) {
        this.id = UUID.randomUUID().toString();
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.matricula = matricula;
        this.passwordHash = passwordHash;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }
}
