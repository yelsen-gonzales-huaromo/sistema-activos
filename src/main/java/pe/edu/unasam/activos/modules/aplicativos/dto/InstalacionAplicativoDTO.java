package pe.edu.unasam.activos.modules.aplicativos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;

import java.time.LocalDate;

public class InstalacionAplicativoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Integer idEquipo;
        private Integer idLicencia;
        private Integer idAplicativo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idEquipo;
        private String nombreEquipo;
        private Integer idLicencia;
        private Integer idAplicativo; // derivado desde la licencia
        private String nombreAplicativo; // derivado desde la licencia
        private String versionInstalacion;
        private LocalDate fechaInstalacion;
        private EstadoInstalacion estadoInstalacion;
    }
}
