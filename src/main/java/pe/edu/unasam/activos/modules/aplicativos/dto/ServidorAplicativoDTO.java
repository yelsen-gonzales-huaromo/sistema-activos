package pe.edu.unasam.activos.modules.aplicativos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;

public class ServidorAplicativoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        private Integer idAplicativo;
        private Integer idServidor;
        private EstadoInstalacion estadoInstalacion;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Integer idAplicativo;
        private String nombreAplicativo;
        private Integer idServidor;
        private String nombreServidor;
        private EstadoInstalacion estadoInstalacion;
    }
}
