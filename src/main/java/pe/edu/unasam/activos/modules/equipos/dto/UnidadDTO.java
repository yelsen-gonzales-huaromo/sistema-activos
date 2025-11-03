package pe.edu.unasam.activos.modules.equipos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.TipoUnidad;

public class UnidadDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        private String nombreUnidad;
        private String simboloUnidad;
        private TipoUnidad tipoUnidad;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Integer idUnidad;
        private String nombreUnidad;
        private String simboloUnidad;
        private TipoUnidad tipoUnidad;
    }
}