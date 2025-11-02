package pe.edu.unasam.activos.modules.servidores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.NivelCriticidad;

public class RolServidorDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El nombre del rol no puede estar en blanco")
        @Size(max = 100, message = "El nombre del rol no puede exceder 100 caracteres")
        private String rolServidor;

        @Size(max = 10000, message = "La descripción no debe exceder 10000 caracteres")
        private String descripcionRol;

        @NotNull(message = "Debe seleccionar el nivel de criticidad")
        private NivelCriticidad nivelCriticidad;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idRolServidor;
        private String rolServidor;
        private String descripcionRol;
        private NivelCriticidad nivelCriticidad;
    }
}
