package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteAplicativoController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/aplicativos")
    public String aplicativos(Model model) {
        model.addAttribute("reporte", new Reporte("Aplicativos"));

        List<Map<String, Object>> tiposSeries = List.of(Map.of("name","Aplicativos","data", Arrays.asList(18,9,4)));
        model.addAttribute("appTiposSeries", tiposSeries);
        model.addAttribute("appTiposCategories", Arrays.asList("Web","Escritorio","Móvil"));

        model.addAttribute("appEstadoSeries", Arrays.asList(65,20,15));
        model.addAttribute("appEstadoLabels", Arrays.asList("Activo","En desarrollo","Deprecado"));

        List<Map<String, String>> tabla = new ArrayList<>();
        tabla.add(Map.of("nombre","Sistema Académico","tipo","Web","estado","Activo","area","Secretaría Académica"));
        tabla.add(Map.of("nombre","Gestión de Inventarios","tipo","Escritorio","estado","En desarrollo","area","TI"));
        tabla.add(Map.of("nombre","Consulta Bibliográfica","tipo","Web","estado","Activo","area","Biblioteca"));
        model.addAttribute("appTabla", tabla);

        return "reporte/aplicativos/index";
    }
}
