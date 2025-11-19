package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteMantenimientoController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/mantenimientos")
    public String mantenimientos(Model model) {
        model.addAttribute("reporte", new Reporte("Mantenimientos"));

        Map<String, Integer> kpi = new HashMap<>();
        kpi.put("programados", 24);
        kpi.put("completados", 18);
        kpi.put("proceso", 7);
        kpi.put("atrasados", 3);
        model.addAttribute("mantKpi", kpi);

        List<Map<String, Object>> tendenciaSeries = new ArrayList<>();
        tendenciaSeries.add(Map.of("name", "Programados", "data", Arrays.asList(5, 8, 6, 9, 7, 10, 8)));
        tendenciaSeries.add(Map.of("name", "Completados", "data", Arrays.asList(3, 6, 5, 7, 6, 8, 7)));
        model.addAttribute("mantTendenciaSeries", tendenciaSeries);
        model.addAttribute("mantTendenciaCategories", Arrays.asList("L", "M", "X", "J", "V", "S", "D"));

        model.addAttribute("mantEstadoSeries", Arrays.asList(22, 14, 9, 4));
        model.addAttribute("mantEstadoLabels", Arrays.asList("Programado", "Completado", "En proceso", "Atrasado"));

        List<Map<String, String>> tabla = new ArrayList<>();
        tabla.add(Map.of("fecha", "2025-11-15", "activo", "Laptop Lenovo", "area", "TI", "estado", "Completado"));
        tabla.add(Map.of("fecha", "2025-11-20", "activo", "Impresora Canon", "area", "Biblioteca", "estado", "Programado"));
        tabla.add(Map.of("fecha", "2025-11-18", "activo", "Switch Cisco", "area", "Redes", "estado", "En proceso"));
        model.addAttribute("mantTabla", tabla);

        return "reporte/mantenimientos/index";
    }
}
