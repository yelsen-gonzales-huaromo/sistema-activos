package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteEquipoController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/equipos")
    public String equipos(Model model) {
        model.addAttribute("reporte", new Reporte("Equipos"));

        List<Map<String, Object>> marcasSeries = List.of(Map.of("name","Equipos","data", Arrays.asList(24,18,12)));
        model.addAttribute("eqMarcasSeries", marcasSeries);
        model.addAttribute("eqMarcasCategories", Arrays.asList("Lenovo","HP","Dell"));

        model.addAttribute("eqRamSeries", Arrays.asList(55,30,15));
        model.addAttribute("eqRamLabels", Arrays.asList("8 GB","16 GB","32 GB"));

        List<Map<String, String>> tabla = new ArrayList<>();
        tabla.add(Map.of("inventario","ACT-00123","marca","Lenovo","modelo","T14","ram","16 GB","area","TI"));
        tabla.add(Map.of("inventario","ACT-00456","marca","HP","modelo","ProDesk","ram","8 GB","area","Secretaría"));
        tabla.add(Map.of("inventario","ACT-00789","marca","Dell","modelo","Latitude","ram","32 GB","area","Administración"));
        model.addAttribute("eqTabla", tabla);

        return "reporte/equipos/index";
    }
}
