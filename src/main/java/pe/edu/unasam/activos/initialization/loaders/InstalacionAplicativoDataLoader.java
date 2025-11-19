package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.InstalacionAplicativoRepository;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(36)
@RequiredArgsConstructor
@Slf4j
public class InstalacionAplicativoDataLoader extends AbstractDataLoader {

    private final InstalacionAplicativoRepository instalacionRepository;
    private final EquipoRepository equipoRepository;
    private final LicenciaRepository licenciaRepository;

    @Override
    protected String getLoaderName() {
        return "Instalaciones de Aplicativos en Equipos";
    }

    @Override
    protected boolean shouldLoad() {
        Optional<Equipo> eq1 = equipoRepository.findByCodigoEquipo("EQ-UNASAM-001");
        if (eq1.isPresent()) {
            return instalacionRepository.findByEquipo_IdEquipo(eq1.get().getIdEquipo()).isEmpty();
        }
        return true;
    }

    @Override
    @Transactional
    protected void loadData() {
        Optional<Equipo> eq1Opt = equipoRepository.findByCodigoEquipo("EQ-UNASAM-001");
        Optional<Equipo> eq2Opt = equipoRepository.findByCodigoEquipo("EQ-UNASAM-002");

        List<Licencia> licencias = licenciaRepository.findAllWithRelations();
        Licencia licOffice = findByApp(licencias, "Microsoft Office 2021");
        Licencia licWinRAR = findByApp(licencias, "WinRAR");
        Licencia licVSCode = findByApp(licencias, "Visual Studio Code");

        List<InstalacionAplicativo> instalaciones = new ArrayList<>();

        if (eq1Opt.isPresent()) {
            Equipo eq1 = eq1Opt.get();
            if (licOffice != null) {
                instalaciones.add(InstalacionAplicativo.builder()
                        .equipo(eq1)
                        .licencia(licOffice)
                        .versionInstalacion(getVersion(licOffice))
                        .fechaInstalacion(LocalDate.now().minusDays(10))
                        .estadoInstalacion(EstadoInstalacion.INSTALADO)
                        .build());
            }
            if (licWinRAR != null) {
                instalaciones.add(InstalacionAplicativo.builder()
                        .equipo(eq1)
                        .licencia(licWinRAR)
                        .versionInstalacion(getVersion(licWinRAR))
                        .fechaInstalacion(LocalDate.now().minusDays(8))
                        .estadoInstalacion(EstadoInstalacion.INSTALADO)
                        .build());
            }
        }

        if (eq2Opt.isPresent()) {
            Equipo eq2 = eq2Opt.get();
            if (licVSCode != null) {
                instalaciones.add(InstalacionAplicativo.builder()
                        .equipo(eq2)
                        .licencia(licVSCode)
                        .versionInstalacion(getVersion(licVSCode))
                        .fechaInstalacion(LocalDate.now().minusDays(12))
                        .estadoInstalacion(EstadoInstalacion.INSTALADO)
                        .build());
            }
        }

        if (!instalaciones.isEmpty()) {
            instalacionRepository.saveAll(instalaciones);
            log.info("Instalaciones sembradas: {}", instalaciones.size());
        } else {
            log.warn("No se agregaron instalaciones: faltan equipos o licencias base");
        }
    }

    private String getVersion(Licencia licencia) {
        try {
            return licencia.getAplicativo() != null ? licencia.getAplicativo().getVersionActual() : null;
        } catch (org.hibernate.LazyInitializationException ex) {
            return null;
        }
    }

    private Licencia findByApp(List<Licencia> licencias, String nombreApp) {
        if (licencias == null) return null;
        return licencias.stream()
                .filter(l -> l.getAplicativo() != null && nombreApp.equalsIgnoreCase(l.getAplicativo().getNombreAplicativo()))
                .findFirst().orElse(null);
    }
}