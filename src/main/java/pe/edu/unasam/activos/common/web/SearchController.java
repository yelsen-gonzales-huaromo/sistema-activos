package pe.edu.unasam.activos.common.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import pe.edu.unasam.activos.common.dto.SearchDTO;
import pe.edu.unasam.activos.modules.sistema.repository.PermisoRepository;
import pe.edu.unasam.activos.common.enums.EstadoModulo;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@RequestMapping("/search")
public class SearchController {
    private final PermisoRepository permisoRepository;

    @GetMapping("/modules")
    @ResponseBody
    public List<SearchDTO.Item> searchModules(
            @RequestParam(name = "q", required = false) String q,
            Authentication authentication
    ) {
        String query = q == null ? "" : q.trim().toLowerCase();

        // 1. Filtrar permisos relevantes (ACCEDER, módulo ACTIVO, y permitidos para el usuario)
        var permisosFiltrados = permisoRepository.findAllWithModuloAndAccion().stream()
                .filter(p -> p.getAccion() != null && p.getAccion().getCodigoAccion() != null
                        && p.getAccion().getCodigoAccion().equalsIgnoreCase("ACCEDER"))
                .filter(p -> p.getModuloSistema() != null && p.getModuloSistema().getEstadoModulo() == EstadoModulo.ACTIVO)
                .filter(p -> authentication != null && authentication.getAuthorities().stream()
                        .anyMatch(a -> a.getAuthority().equalsIgnoreCase(p.getCodigoPermiso())));

        // 2. Aplicar el filtro de búsqueda de texto
        return permisosFiltrados
                .filter(p -> {
                    var m = p.getModuloSistema();
                    return query.isBlank()
                            || (m.getNombreModulo() != null && m.getNombreModulo().toLowerCase().contains(query))
                            || (m.getDescripcionModulo() != null && m.getDescripcionModulo().toLowerCase().contains(query));
                })
                // 3. Mapear a DTO, evitando duplicados por módulo
                .collect(Collectors.toMap(
                        p -> p.getModuloSistema().getIdModuloSistemas(),
                        p -> {
                            String ruta = p.getModuloSistema().getRutaModulo() != null ? p.getModuloSistema().getRutaModulo() : "#";
                            String categoria = determineCategory(ruta);
                            return SearchDTO.Item.builder()
                                .nombre(p.getModuloSistema().getNombreModulo())
                                .descripcion(p.getModuloSistema().getDescripcionModulo())
                                .icono(p.getModuloSistema().getIconoModulo())
                                .ruta(ruta)
                                .categoria(categoria)
                                .build();
                        },
                        (a, b) -> a
                ))
                .values().stream()
                // 4. Ordenar los resultados por el orden definido en los módulos
                .sorted(Comparator.comparing(item -> {
                    // Aquí necesitaríamos el `ordenModulo`, que no está en SearchDTO.Item.
                    // Por ahora, ordenamos por nombre como fallback.
                    return item.getNombre();
                }))
                .limit(20)
                .collect(Collectors.toList());
    }

    private String determineCategory(String ruta) {
        if (ruta == null) return "Otros";
        if (ruta.contains("/reportes/")) return "Reportes";
        if (ruta.contains("/equipos/") || ruta.contains("/software/")) return "Gestión Principal";
        if (ruta.contains("/servidor/")) return "Infraestructura";
        if (ruta.contains("/mantenimiento/")) return "Operaciones";
        if (ruta.contains("/organizacion/") || ruta.contains("/proveedores/")) return "Organización";
        if (ruta.contains("/seguridad/")) return "Administración";
        return "Otros";
    }
}
