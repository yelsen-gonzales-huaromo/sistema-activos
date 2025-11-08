package pe.edu.unasam.activos.modules.activos.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import java.time.LocalDate;

public class ActivoAsignacionDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "El activo es obligatorio")
        private Integer idActivo;

        @NotNull(message = "La oficina es obligatoria")
        private Integer idOficina;

        @NotNull(message = "La fecha de asignación es obligatoria")
        @PastOrPresent(message = "La fecha de asignación no puede ser futura")
        private LocalDate fechaAsignacion;

        @NotNull(message = "La cantidad de asignación es obligatoria")
        @Min(value = 1, message = "La cantidad de asignación debe ser al menos 1")
        private Integer cantidadAsignacion;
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
        private Integer cantidadAsignacion;
    }
}
