package pe.edu.unasam.activos.modules.aplicativos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class AplicativoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {

        @NotBlank(message = "El nombre del aplicativo es obligatorio")
        @Size(max = 255, message = "El nombre del aplicativo no puede exceder 255 caracteres")
        private String nombreAplicativo;

        @Size(max = 10000, message = "La descripción no puede exceder 10000 caracteres")
        private String descripcionAplicativo;

        @Size(max = 255, message = "La URL del aplicativo no puede exceder 255 caracteres")
        private String urlAplicativo;

        @Size(max = 45, message = "La versión actual no puede exceder 45 caracteres")
        private String versionActual;

        private EstadoAplicativo estadoAplicativo;

        private Integer idTipoAplicativo;
        private Integer idActivo;

        // Asociaciones opcionales: 0..N APIs y Servidores
        private List<Integer> apiIds;
        private List<Integer> servidorIds;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idAplicativo;
        private String nombreAplicativo;
        private String descripcionAplicativo;
        private String urlAplicativo;
        private String versionActual;
        private EstadoAplicativo estadoAplicativo;
        private Boolean requiereLicencia;

        private Integer idTipoAplicativo;
        private String nombreTipoAplicativo;
        private Integer idActivo;
        private String rutaImagen;
        private String rutaDocumento;
        private BigDecimal precioActivo; // Del Activo
        private LocalDate fechaAdquisicion; // Del Activo
        private LocalDate fechaExpiracion; // Del Activo
        private String observaciones; // Del Activo
        private String nombreOrigen; // Del Activo
        private String nombreProveedor; // Del Activo
        
        // Asociaciones para mostrar y preseleccionar en edición
        private List<Integer> apiIds;
        private List<Integer> servidorIds;
        private List<ApiAplicativoDTO.Response> apiIntegraciones;
        private List<ServidorDTO.Response> servidores;
    }
}
