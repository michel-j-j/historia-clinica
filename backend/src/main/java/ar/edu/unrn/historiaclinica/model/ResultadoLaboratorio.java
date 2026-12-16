package ar.edu.unrn.historiaclinica.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ResultadoLaboratorio {
    private String parametro;
    private String valor;
    private String unidad;
}
