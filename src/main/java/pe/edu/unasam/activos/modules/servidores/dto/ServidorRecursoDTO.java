package pe.edu.unasam.activos.modules.servidores.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.TipoRecurso;

public class ServidorRecursoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        private Integer idRecurso;
        private String valor;
        private Integer idUnidad;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Integer idServidor;
        private String nombreServidor;
        private Integer idRecurso;
        private String nombreRecurso;
        private TipoRecurso tipoRecurso;
        private String valor;
        private Integer idUnidad;
        private String nombreUnidad;
        private String simboloUnidad;
    }
}