package pe.edu.unasam.activos.modules.activos.domain;

import lombok.*;
import java.io.Serializable;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class AsignacionActivoId implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer activo;
    private Integer oficina;
}
