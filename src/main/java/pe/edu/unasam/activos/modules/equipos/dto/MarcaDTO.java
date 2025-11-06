package pe.edu.unasam.activos.modules.equipos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class MarcaDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El nombre de la marca no puede estar en blanco")
        @Size(max = 100, message = "El nombre de la marca no puede exceder 100 caracteres")
        private String nombreMarca;

        @Size(max = 150, message = "La descripción no debe exceder 150 caracteres")
        private String descripcionMarca;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idMarca;
        private String nombreMarca;
        private String descripcionMarca;
    }
}
