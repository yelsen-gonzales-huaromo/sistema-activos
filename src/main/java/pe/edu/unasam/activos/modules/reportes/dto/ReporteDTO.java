package pe.edu.unasam.activos.modules.reportes.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteDTO {
    private String titulo;
    private List<SummaryItem> resumen;

    private Chart chart1;
    private Chart chart2;
    private Donut donut1;
    private Donut donut2;

    private List<Map<String, Object>> tabla;
    private Map<String, Object> extras;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SummaryItem {
        private String label;
        private String value;
        private String hint;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Chart {
        private String name;
        private List<String> categories;
        private List<Number> data;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Donut {
        private List<String> labels;
        private List<Number> series;
    }

    public static SummaryItem of(String label, Object value) {
        return SummaryItem.builder()
                .label(label)
                .value(String.valueOf(value))
                .build();
    }

    public static SummaryItem money(String label, BigDecimal value) {
        String v = value == null ? "0" : value.toPlainString();
        return SummaryItem.builder()
                .label(label)
                .value(v)
                .hint("S/.")
                .build();
    }
}
