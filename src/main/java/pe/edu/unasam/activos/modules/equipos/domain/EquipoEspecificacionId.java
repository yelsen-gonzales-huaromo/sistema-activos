package pe.edu.unasam.activos.modules.equipos.domain;

import java.io.Serializable;
import lombok.*;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
@EqualsAndHashCode
public class EquipoEspecificacionId implements Serializable {
    private Integer equipo;
    private Integer componente;
}
