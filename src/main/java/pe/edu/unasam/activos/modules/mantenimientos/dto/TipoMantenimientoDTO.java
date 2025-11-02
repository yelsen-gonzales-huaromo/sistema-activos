package pe.edu.unasam.activos.modules.mantenimientos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class TipoMantenimientoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El nombre no puede estar en blanco")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        private String tipoMantenimiento;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idTipoMantenimiento;
        private String tipoMantenimiento;
    }
}
