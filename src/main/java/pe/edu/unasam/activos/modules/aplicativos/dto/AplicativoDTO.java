package pe.edu.unasam.activos.modules.aplicativos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import java.util.List;

public class AplicativoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank
        @Size(max = 255)
        private String nombreAplicativo;

        @Size(max = 10000)
        private String descripcionAplicativo;

        @Size(max = 255)
        private String urlAplicativo;

        @Size(max = 45)
        private String versionActual;

        private EstadoAplicativo estadoAplicativo;

        @NotNull
        private Integer idTipoAplicativo;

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

        private Integer idTipoAplicativo;
        private String nombreTipoAplicativo;

        // Asociaciones para mostrar y preseleccionar en edición
        private List<Integer> apiIds;
        private List<Integer> servidorIds;
        private List<String> apiNombres;
        private List<String> servidorNombres;
    }
}
