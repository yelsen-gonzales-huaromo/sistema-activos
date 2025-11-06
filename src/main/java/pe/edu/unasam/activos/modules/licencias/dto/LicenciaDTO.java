package pe.edu.unasam.activos.modules.licencias.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;

import java.time.LocalDate;
import java.math.BigDecimal;

public class LicenciaDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @Size(max = 100, message = "La clave no puede exceder 100 caracteres")
        private String claveLicencia;

        @NotNull(message = "La cantidad total de licencias es obligatoria")
        @Min(value = 1, message = "La cantidad debe ser al menos 1")
        private Integer cantidadLicencia;

        private Integer idTipoLicencia;
        private Integer idAplicativo;
        private Integer idActivo;

        private EstadoLicencia estadoLicencia;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idLicencia;
        private String claveLicencia;
        private Integer cantidadLicencia;
        private Integer cantidadDisponible;
        private String tipoLicencia;
        private String nombreAplicativo;
        private String rutaImagenAplicativo;
        private String nombreTipoAplicativo;
        private String nombreOrigen;
        private String nombreProveedor;
        private LocalDate fechaAdquisicionActivo;
        private LocalDate fechaExpiracionActivo;
        private BigDecimal precioActivo;
        private String rutaDocumentoActivo;
        private String observacionesActivo;
        private EstadoLicencia estadoLicencia;

        private String nombreOficina;
    }
}
