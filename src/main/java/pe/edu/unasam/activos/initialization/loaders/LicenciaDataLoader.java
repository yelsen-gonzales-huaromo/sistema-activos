package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
@Order(28)
@RequiredArgsConstructor
public class LicenciaDataLoader extends AbstractDataLoader {

    private final LicenciaRepository licenciaRepository;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final AplicativoRepository aplicativoRepository;
    private final ActivoRepository activoRepository;

    @Override
    protected String getLoaderName() {
        return "Licencias";
    }

    @Override
    protected boolean shouldLoad() {
        return licenciaRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        List<Aplicativo> aplicativos = aplicativoRepository.findAll();
        if (aplicativos.isEmpty()) {
            return; // No hay aplicativos para licenciar
        }

        Activo activoBase = ensureActivoBase();

        Map<String, TipoLicencia> tipos = preloadTipos();

        List<Licencia> licencias = new ArrayList<>();
        int correlativo = 1;
        for (Aplicativo ap : aplicativos) {
            String tipoNombre = resolveTipoNombre(ap);
            TipoLicencia tipo = tipos.getOrDefault(tipoNombre, tipos.getOrDefault("Perpetua", null));

            if (tipo == null) continue; // Si no existe el tipo, omitimos para evitar inconsistencias

            int cantidad = defaultCantidad(ap);
            String clave = generateClave(ap.getNombreAplicativo(), correlativo);
            correlativo++;

            Licencia lic = Licencia.builder()
                    .claveLicencia(clave)
                    .cantidadLicencia(cantidad)
                    .cantidadDisponible(cantidad)
                    .estadoLicencia(EstadoLicencia.ACTIVO)
                    .aplicativo(ap)
                    .tipoLicencia(tipo)
                    .activo(activoBase)
                    .build();

            licencias.add(lic);
        }

        if (!licencias.isEmpty()) {
            licenciaRepository.saveAll(licencias);
        }
    }

    private Activo ensureActivoBase() {
        return activoRepository.findAll().stream().findFirst().orElseGet(() -> {
            Activo nuevo = Activo.builder()
                    .fechaAdquisicion(LocalDate.now().minusMonths(6))
                    .fechaExpiracion(null)
                    .precioActivo(BigDecimal.ZERO)
                    .observaciones("Activo base para licencias iniciales")
                    .rutaDocumento(null)
                    .rutaImagen(null)
                    .build();
            return activoRepository.save(nuevo);
        });
    }

    private Map<String, TipoLicencia> preloadTipos() {
        String[] nombres = {
                "Perpetua", "Anual", "Mensual", "Trial", "Educativa",
                "Enterprise", "Open Source", "Por Usuario", "Sitio", "OEM"
        };
        Map<String, TipoLicencia> map = new HashMap<>();
        for (String n : nombres) {
            tipoLicenciaRepository.findByTipoLicencia(n).ifPresent(tl -> map.put(n, tl));
        }
        return map;
    }

    private String resolveTipoNombre(Aplicativo ap) {
        String nombre = Optional.ofNullable(ap.getNombreAplicativo()).orElse("").toLowerCase();
        if (nombre.contains("windows")) return "OEM";
        if (nombre.contains("ubuntu") || nombre.contains("debian") || nombre.contains("centos")) return "Open Source";
        if (nombre.contains("libreoffice") || nombre.contains("vlc") || nombre.contains("visual studio code")) return "Open Source";
        if (nombre.contains("office")) return "Por Usuario";
        if (nombre.contains("sql server") || nombre.contains("oracle") || nombre.contains("postgresql") || nombre.contains("mysql")) return "Enterprise";
        if (nombre.contains("adobe") || nombre.contains("teamviewer") || nombre.contains("anydesk")) return "Anual";
        return "Perpetua";
    }

    private int defaultCantidad(Aplicativo ap) {
        String nombre = Optional.ofNullable(ap.getNombreAplicativo()).orElse("").toLowerCase();
        if (nombre.contains("windows")) return 25;
        if (nombre.contains("office")) return 50;
        if (nombre.contains("adobe")) return 20;
        if (nombre.contains("sql server") || nombre.contains("oracle")) return 5;
        if (nombre.contains("postgresql") || nombre.contains("mysql")) return 10;
        if (nombre.contains("libreoffice") || nombre.contains("ubuntu") || nombre.contains("debian") || nombre.contains("centos") || nombre.contains("vlc") || nombre.contains("visual studio code")) return 100;
        return 15;
    }

    private String generateClave(String nombreAplicativo, int idx) {
        String base = Optional.ofNullable(nombreAplicativo).orElse("APP").toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]", "");
        if (base.length() > 12) base = base.substring(0, 12);
        return "LIC-" + base + "-" + String.format("%03d", idx);
    }
}
