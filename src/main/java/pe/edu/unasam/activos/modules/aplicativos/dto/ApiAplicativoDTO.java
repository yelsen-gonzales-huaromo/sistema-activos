package pe.edu.unasam.activos.modules.aplicativos.dto;

import lombok.*;
import pe.edu.unasam.activos.common.enums.UsoApi;

public class ApiAplicativoDTO {

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Request {
        private Integer idAplicativo;
        private Integer idApi;
        private UsoApi uso;
        private String versionIntegracion;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Integer idAplicativo;
        private String nombreAplicativo;
        private Integer idApi;
        private String nombreApi;
        private UsoApi uso;
        private String versionIntegracion;
    }
}
