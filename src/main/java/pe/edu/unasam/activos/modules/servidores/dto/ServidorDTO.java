package pe.edu.unasam.activos.modules.servidores.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.TipoServidor;

import java.util.List;

public class ServidorDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El nombre del servidor no puede estar en blanco")
        @Size(max = 100, message = "El nombre del servidor no puede exceder 100 caracteres")
        private String nombreServidor;

        @Size(max = 255, message = "El hosting no debe exceder 255 caracteres")
        private String hosting;

        @Size(max = 45, message = "La IP no debe exceder 45 caracteres")
        private String direccionIp;

        @Min(value = 1, message = "El puerto debe ser mayor o igual a 1")
        @Max(value = 65535, message = "El puerto no puede exceder 65535")
        private Integer puertoPrincipal;

        @Size(max = 100, message = "El usuario admin no debe exceder 100 caracteres")
        private String usuarioAdmin;

        @NotNull(message = "Debe seleccionar el tipo de servidor")
        private TipoServidor tipoServidor;

        @NotNull(message = "Debe seleccionar el rol del servidor")
        private Integer idRolServidor;

        private List<Integer> recursoIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idServidor;
        private String nombreServidor;
        private String hosting;
        private String direccionIp;
        private Integer puertoPrincipal;
        private String usuarioAdmin;
        private TipoServidor tipoServidor;
        private Integer idRolServidor;
        private String rolServidorNombre;
        private List<Integer> recursoIds;
    }
}
