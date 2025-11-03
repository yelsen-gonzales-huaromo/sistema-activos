package pe.edu.unasam.activos.modules.licencias.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class TipoLicenciaDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El tipo de licencia no puede estar en blanco")
        @Size(max = 45, message = "El tipo de licencia no puede exceder 45 caracteres")
        private String tipoLicencia;

        private String descripcionTipoLicencia;

        private Boolean requiereRenovacion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idTipoLicencia;
        private String tipoLicencia;
        private String descripcionTipoLicencia;
        private Boolean requiereRenovacion;
    }
}