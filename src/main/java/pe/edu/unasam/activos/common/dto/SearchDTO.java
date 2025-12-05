package pe.edu.unasam.activos.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class SearchDTO {

    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    @Builder
    public static class Item {
        private String nombre;
        private String descripcion;
        private String icono;
        private String ruta;
        private String categoria;
    }
}
