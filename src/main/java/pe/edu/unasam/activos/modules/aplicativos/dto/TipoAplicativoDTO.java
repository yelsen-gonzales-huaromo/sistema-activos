package pe.edu.unasam.activos.modules.aplicativos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class TipoAplicativoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El tipo de aplicativo no puede estar en blanco")
        @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
        private String tipoAplicativo;

        private Boolean requiereLicencia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idTipoAplicativo;
        private String tipoAplicativo;
        private Boolean requiereLicencia;
    }
}
