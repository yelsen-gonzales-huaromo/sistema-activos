package pe.edu.unasam.activos.modules.equipos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoEspecificacion;

public class EquipoEspecificacionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Integer idEquipo;
        private Integer idComponente;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idEquipo;
        private Integer idComponente;
        private String nombreComponente;
        private String categoriaComponente;
        private EstadoEspecificacion estadoEspecificacion;
    }
}
