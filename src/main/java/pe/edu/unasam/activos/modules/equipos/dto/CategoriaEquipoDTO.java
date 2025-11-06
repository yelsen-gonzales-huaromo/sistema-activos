package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class CategoriaEquipoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        
        @NotBlank(message = "El nombre de la categoría no puede estar en blanco")
        @Size(max = 50, message = "La categoría no puede exceder 50 caracteres")
        private String categoriaEquipo;

        @Size(max = 1000, message = "La descripción no debe exceder 1000 caracteres")
        private String descripcionCategoriaEquipo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idCategoriaEquipos;
        private String categoriaEquipo;
        private String descripcionCategoriaEquipo;
    }
}
