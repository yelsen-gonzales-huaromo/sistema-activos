package pe.edu.unasam.activos.modules.activos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import java.time.LocalDate;

public class ActivoAsignacionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Integer idActivo;
        private Integer idOficina;
        private LocalDate fechaAsignacion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idAsignacion;
        private Integer idActivo;
        private String nombreOficina;
        private EstadoAsignacion estadoAsignacion;
        private LocalDate fechaAsignacion;
        private LocalDate fechaDevolucion;
    }
}
