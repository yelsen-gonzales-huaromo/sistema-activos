package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteInventarioController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/inventario-general")
    public String inventario(Model model) {
        model.addAttribute("reporte", new Reporte("Inventario General"));

        List<Map<String, Object>> stackSeries = new ArrayList<>();
        stackSeries.add(Map.of("name","Disponible","data", Arrays.asList(12,5,8,4)));
        stackSeries.add(Map.of("name","Asignado","data", Arrays.asList(36,14,10,7)));
        stackSeries.add(Map.of("name","Mantenimiento","data", Arrays.asList(3,2,1,1)));
        model.addAttribute("invStackSeries", stackSeries);
        model.addAttribute("invCategories", Arrays.asList("Computo","Impresión","Red","Otros"));

        model.addAttribute("invDonutSeries", Arrays.asList(25,67,8));
        model.addAttribute("invDonutLabels", Arrays.asList("Disponible","Asignado","Mantenimiento"));

        List<Map<String, Object>> tabla = new ArrayList<>();
        tabla.add(Map.of("categoria","Computo","disponible",12,"asignado",36,"mantenimiento",3,"total",51));
        tabla.add(Map.of("categoria","Impresión","disponible",5,"asignado",14,"mantenimiento",2,"total",21));
        tabla.add(Map.of("categoria","Red","disponible",8,"asignado",10,"mantenimiento",1,"total",19));
        model.addAttribute("invTabla", tabla);

        return "reporte/inventario-general/index";
    }
}
