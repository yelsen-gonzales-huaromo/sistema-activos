package pe.edu.unasam.activos.modules.aplicativos.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;

import java.time.LocalDate;

public class InstalacionAplicativoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotNull(message = "El equipo es obligatorio")
        private Integer idEquipo;

        @NotNull(message = "El aplicativo es obligatorio")
        private Integer idAplicativo;

        @Size(max = 20, message = "La versión no debe exceder 20 caracteres")
        private String versionInstalacion;

        @NotNull(message = "La fecha de instalación es obligatoria")
        @PastOrPresent(message = "La fecha de instalación no puede ser futura")
        private LocalDate fechaInstalacion;

        @NotNull(message = "El estado de instalación es obligatorio")
        private EstadoInstalacion estadoInstalacion;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idEquipo;
        private String nombreEquipo;
        private Integer idAplicativo;
        private String nombreAplicativo;
        private String versionInstalacion;
        private LocalDate fechaInstalacion;
        private EstadoInstalacion estadoInstalacion;
    }
}
