package pe.edu.unasam.activos.modules.equipos.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;

public class EquipoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El código del equipo no puede estar en blanco")
        @Size(max = 50, message = "El código del equipo no puede exceder 50 caracteres")
        private String codigoEquipo;

        @Size(max = 100, message = "El número de serie no puede exceder 100 caracteres")
        private String numSerie;

        @Size(max = 10000, message = "El detalle no debe exceder 10000 caracteres")
        private String detalleEquipo;
        
        private EstadoEquipo estadoEquipo;

        @NotNull(message = "La categoría del equipo es obligatoria")
        private Integer idCategoriaEquipo;

        @NotNull(message = "El modelo es obligatorio")
        private Integer idModelo;

        private Integer idActivo;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idEquipo;
        private String codigoEquipo;
        private String numSerie;
        private String detalleEquipo;
        private EstadoEquipo estadoEquipo;
        private Integer idCategoriaEquipo;
        private Integer idModelo;
        private Integer idActivo;
        private String rutaDocumento;
        private String rutaImagen;
        private Double precioActivo;
        private LocalDate fechaAdquisicionActivo;
        private LocalDate fechaExpiracionActivo;
        private String observacionesActivo;
        private String nombreCategoriaEquipo;
        private String nombreMarca;
        private String nombreModelo;
        private String nombreOrigen;
        private String nombreProveedor;
        private String nombreOficinaActual;
    }
}
