package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class EquipoEspecificacionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotNull(message = "El equipo es obligatorio")
        private Integer idEquipo;

        @NotNull(message = "El componente es obligatorio")
        private Integer idComponente;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idEquipo;
        private Integer idComponente;
    }
}
