package pe.edu.unasam.activos.modules.activos.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ActivoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @Size(max = 255, message = "Las observaciones no pueden exceder 255 caracteres")
        private String observaciones;

        @NotNull(message = "La fecha de adquisición es obligatoria")
        private LocalDate fechaAdquisicion;

        @FutureOrPresent(message = "La fecha de expiración debe ser hoy o futura")
        private LocalDate fechaExpiracion;

        @NotNull(message = "El costo del activo es obligatorio")
        @DecimalMin(value = "0.00", inclusive = true, message = "El costo no puede ser negativo")
        @Digits(integer = 9, fraction = 2, message = "Formato inválido: hasta 9 enteros y 2 decimales")
        private BigDecimal precioActivo;

        @Size(max = 1024, message = "La ruta del documento no puede exceder 1024 caracteres")
        private String rutaDocumento;

        @Size(max = 1024, message = "La ruta de la imagen no puede exceder 1024 caracteres")
        private String rutaImagen;

        private Integer idOrigen;
        private Integer idProveedor;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idActivo;
        private String observaciones;
        private LocalDate fechaAdquisicion;
        private LocalDate fechaExpiracion;
        private BigDecimal precioActivo;
        private Integer idOrigen;
        private Integer idProveedor;
        private String rutaDocumento;
        private String rutaImagen;
    }
}
