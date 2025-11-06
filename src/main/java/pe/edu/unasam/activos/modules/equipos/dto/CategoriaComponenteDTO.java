package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class CategoriaComponenteDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        
        @NotBlank(message = "El nombre de la categoría no puede estar en blanco")
        @Size(max = 45, message = "La categoría no puede exceder 45 caracteres")
        private String categoriaComponente;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idCategoriaComponente;
        private String categoriaComponente;
    }
}
