package pe.edu.unasam.activos.modules.aplicativos.domain;

import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ServidorAplicativoId implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer servidor;
    private Integer aplicativo;
}
