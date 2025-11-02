package pe.edu.unasam.activos.modules.servidores.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.edu.unasam.activos.common.enums.TipoRecurso;

public class RecursoDTO {

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Request {
        @NotBlank(message = "El nombre del recurso no puede estar en blanco")
        @Size(max = 45, message = "El nombre del recurso no puede exceder 45 caracteres")
        private String nombreRecurso;

        @Size(max = 10000, message = "La descripción no debe exceder 10000 caracteres")
        private String descripcionRecurso;

        @NotNull(message = "Debe seleccionar el tipo de recurso")
        private TipoRecurso tipoRecurso;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Response {
        private Integer idRecurso;
        private String nombreRecurso;
        private String descripcionRecurso;
        private TipoRecurso tipoRecurso;
    }
}
