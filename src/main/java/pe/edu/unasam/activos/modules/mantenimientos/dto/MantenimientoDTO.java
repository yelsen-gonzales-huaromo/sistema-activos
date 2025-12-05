package pe.edu.unasam.activos.modules.mantenimientos.dto;

import lombok.*;
import java.time.LocalDate;

public class MantenimientoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        private Integer idActivo;
        private Integer idEquipo;
        private Integer idAplicativo;
        private Integer idOficina;
        private Integer idUsuario;
        private String motivo;
        private LocalDate fechaProgramada;
        private String tipoMantenimiento;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idMantenimiento;
        private String codigoMantenimiento;
        private String problemaReportado;
        private String estado;
        private String fase;
        private LocalDate fechaRecibido;
        private LocalDate fechaProgramada;
    }
}
