package ar.edu.unrn.historiaclinica.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.index.Indexed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Document("pacientes")
@Getter
@NoArgsConstructor
public class Paciente {
    @Id
    private String id;
    @Indexed(unique = true)
    private String dni;
    private String nombre;
    private String apellido;
    private String passwordHash;
    private Double peso;
    private boolean internado;

    @Getter(lombok.AccessLevel.NONE)
    private List<RestriccionMedica> restricciones = new ArrayList<>();

    public Paciente(String dni, String nombre, String apellido, String passwordHash) {
        this.id = UUID.randomUUID().toString();
        this.dni = dni;
        this.nombre = nombre;
        this.apellido = apellido;
        this.passwordHash = passwordHash;
    }

    public void agregarRestriccion(RestriccionMedica restriccion) {
        restricciones.add(restriccion);
    }

    public List<RestriccionMedica> getRestricciones() {
        return Collections.unmodifiableList(restricciones);
    }

    public void actualizarPeso(double peso) {
        this.peso = peso;
    }

    public void cambiarInternacion(boolean internado) {
        this.internado = internado;
    }
}
