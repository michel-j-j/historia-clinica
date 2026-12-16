package ar.edu.unrn.historiaclinica.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoLaboratorio {
    private String parametro;
    private String valor;
    private String unidad;
}
