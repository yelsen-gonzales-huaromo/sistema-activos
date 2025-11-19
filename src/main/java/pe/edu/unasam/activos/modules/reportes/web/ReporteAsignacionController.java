package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteAsignacionController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/asignaciones")
    public String asignaciones(Model model) {
        model.addAttribute("reporte", new Reporte("Asignaciones"));

        List<Map<String, Object>> areaSeries = List.of(Map.of("name","Asignaciones","data", Arrays.asList(12,9,7,5)));
        model.addAttribute("asgAreaSeries", areaSeries);
        model.addAttribute("asgAreaCategories", Arrays.asList("TI","Secretaría","Administración","Biblioteca"));

        model.addAttribute("asgEstadoSeries", Arrays.asList(67,25,8));
        model.addAttribute("asgEstadoLabels", Arrays.asList("Asignado","Disponible","Mantenimiento"));

        List<Map<String, String>> tabla = new ArrayList<>();
        tabla.add(Map.of("activo","PC HP","area","Secretaría Académica","responsable","María","fecha","2025-10-12"));
        tabla.add(Map.of("activo","Laptop Lenovo","area","TI","responsable","Juan","fecha","2025-09-21"));
        tabla.add(Map.of("activo","Impresora Canon","area","Biblioteca","responsable","Ana","fecha","2025-08-03"));
        model.addAttribute("asgTabla", tabla);

        return "reporte/asignaciones/index";
    }
}
