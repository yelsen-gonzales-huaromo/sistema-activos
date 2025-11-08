package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

public class UnidadDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        @NotBlank(message = "El nombre de la unidad es obligatorio")
        @Size(max = 50, message = "El nombre de la unidad no puede exceder 50 caracteres")
        private String nombreUnidad;

        @Size(max = 45, message = "El símbolo de la unidad no puede exceder 45 caracteres")
        private String simboloUnidad;
        
        private Integer idCategoriaComponente;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Integer idUnidad;
        private String nombreUnidad;
        private String simboloUnidad;
        private Integer idCategoriaComponente;
        private String categoriaNombre;
    }
}