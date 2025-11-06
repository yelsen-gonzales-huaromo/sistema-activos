package pe.edu.unasam.activos.modules.aplicativos.domain;

import lombok.*;
import pe.edu.unasam.activos.common.enums.UsoApi;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ApiAplicativoId implements Serializable {

    private static final long serialVersionUID = 1L;
    private Integer aplicativo;
    private Integer api;
    private UsoApi uso;
}
