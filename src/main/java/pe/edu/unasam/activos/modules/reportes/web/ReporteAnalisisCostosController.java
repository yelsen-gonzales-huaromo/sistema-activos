package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteAnalisisCostosController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/costos")
    public String costos(Model model) {
        model.addAttribute("reporte", new Reporte("Análisis de Costos"));

        List<Map<String, Object>> tendenciaSeries = new ArrayList<>();
        tendenciaSeries.add(Map.of("name","Compras","data", Arrays.asList(2500, 1800, 2200, 2700)));
        tendenciaSeries.add(Map.of("name","Mantenimiento","data", Arrays.asList(600, 300, 500, 400)));
        tendenciaSeries.add(Map.of("name","Licencias","data", Arrays.asList(400, 600, 300, 500)));
        model.addAttribute("costTendenciaSeries", tendenciaSeries);
        model.addAttribute("costTendenciaCategories", Arrays.asList("Ago","Sep","Oct","Nov"));

        model.addAttribute("costDesgloseSeries", Arrays.asList(2500, 600, 400));
        model.addAttribute("costDesgloseLabels", Arrays.asList("Compras","Mantenimiento","Licencias"));

        List<Map<String, Object>> tabla = new ArrayList<>();
        tabla.add(Map.of("mes","2025-08","compras",2500,"mantenimiento",600,"licencias",400,"total",3500));
        tabla.add(Map.of("mes","2025-09","compras",1800,"mantenimiento",300,"licencias",600,"total",2700));
        tabla.add(Map.of("mes","2025-10","compras",2200,"mantenimiento",500,"licencias",300,"total",3000));
        model.addAttribute("costTabla", tabla);

        return "reporte/analisis-costos/index";
    }
}
