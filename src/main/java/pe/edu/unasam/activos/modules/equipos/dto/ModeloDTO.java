package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ModeloDTO {
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        
        @NotBlank(message = "El nombre del modelo no puede estar en blanco")
        @Size(max = 100, message = "El nombre del modelo no puede exceder 100 caracteres")
        private String nombreModelo;

        @Size(max = 150, message = "La descripción no debe exceder 150 caracteres")
        private String descripcionModelo;

        @Min(value = 1900, message = "El año debe ser mayor o igual a 1900")
        @Max(value = 2100, message = "El año debe ser menor o igual a 2100")
        private Integer anoLanzamiento;

        @NotNull(message = "Debe seleccionar una marca para el modelo")
        private Integer idMarca;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idModelo;
        private String nombreModelo;
        private String descripcionModelo;
        private Integer anoLanzamiento;
        private Integer idMarca;
        private String nombreMarca;
    }
}
