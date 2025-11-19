package pe.edu.unasam.activos.modules.reportes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.*;

@Controller
public class ReporteLicenciaController {

    static class Reporte { private final String titulo; Reporte(String t){this.titulo=t;} public String getTitulo(){return titulo;} }

    @GetMapping("/reportes/licencias")
    public String licencias(Model model) {
        model.addAttribute("reporte", new Reporte("Licencias"));

        model.addAttribute("licVencimientosSeries", Arrays.asList(2,3,5,4,6,3,2,4,5,1,2,3));
        model.addAttribute("licVencimientosCategories", Arrays.asList("Ene","Feb","Mar","Abr","May","Jun","Jul","Ago","Sep","Oct","Nov","Dic"));

        model.addAttribute("licTiposSeries", Arrays.asList(35,25,20,20));
        model.addAttribute("licTiposLabels", Arrays.asList("Office","Antivirus","SO","Otros"));

        List<Map<String, String>> tabla = new ArrayList<>();
        tabla.add(Map.of("producto","Microsoft Office","clave","XXXX-YYYY-ZZZZ","area","Administración","vencimiento","2026-03-10","estado","Vigente"));
        tabla.add(Map.of("producto","Antivirus ESET","clave","AAAA-BBBB-CCCC","area","TI","vencimiento","2025-12-15","estado","Por vencer"));
        tabla.add(Map.of("producto","Windows 11 Pro","clave","1111-2222-3333","area","Secretaría","vencimiento","2024-11-30","estado","Vencido"));
        model.addAttribute("licTabla", tabla);

        return "reporte/licencias/index";
    }
}
