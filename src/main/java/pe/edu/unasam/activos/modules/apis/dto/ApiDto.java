package pe.edu.unasam.activos.modules.apis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.MetodoAutenticacion;

public class ApiDto {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El nombre de la API no puede estar en blanco")
        @Size(max = 100, message = "El nombre de la API no puede exceder 100 caracteres")
        private String nombreApi;

        private String descripcionApi;

        @Size(max = 255, message = "La URL no puede exceder 255 caracteres")
        private String urlApi;

        @Size(max = 45, message = "La versión no puede exceder 45 caracteres")
        private String versionApi;

        private MetodoAutenticacion metodoAutenticacion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idApi;
        private String nombreApi;
        private String descripcionApi;
        private String urlApi;
        private String versionApi;
        private MetodoAutenticacion metodoAutenticacion;
    }
}
