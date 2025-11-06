package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ComponenteDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        
        @NotBlank(message = "El nombre del componente no puede estar en blanco")
        @Size(max = 100, message = "El nombre del componente no puede exceder 100 caracteres")
        private String nombreComponente;

        @Size(max = 255, message = "La descripción no debe exceder 255 caracteres")
        private String descripcionComponente;

        @NotNull(message = "La categoría del componente es obligatoria")
        private Integer idCategoriaComponente;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idComponente;
        private String nombreComponente;
        private String descripcionComponente;
        private Integer idCategoriaComponente;
        private String nombreCategoriaComponente;
    }
}
