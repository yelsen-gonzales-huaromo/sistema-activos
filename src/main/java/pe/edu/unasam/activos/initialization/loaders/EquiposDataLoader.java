package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaEquipo;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.domain.Modelo;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaEquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ModeloRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(34)
@RequiredArgsConstructor
@Slf4j
public class EquiposDataLoader extends AbstractDataLoader {

    private final EquipoRepository equipoRepository;
    private final ActivoRepository activoRepository;
    private final CategoriaEquipoRepository categoriaEquipoRepository;
    private final ModeloRepository modeloRepository;

    @Override
    protected String getLoaderName() {
        return "Equipos";
    }

    @Override
    protected boolean shouldLoad() {
        return equipoRepository.findByCodigoEquipo("EQ-UNASAM-001").isEmpty();
    }

    @Override
    @Transactional
    protected void loadData() {
        List<Activo> activosSeed = activoRepository.findAll().stream()
                .filter(a -> "SEED_ACTIVOS_LOADER".equals(String.valueOf(a.getObservaciones())))
                .toList();
        if (activosSeed.size() < 7) {
            log.warn("No se encontraron 7 activos base con observación SEED_ACTIVOS_LOADER. Se usarán activos disponibles.");
        }
        List<Activo> activos = activosSeed.isEmpty() ? activoRepository.findAll() : activosSeed;

        CategoriaEquipo catDesktop = getCategoria("Computadora de Escritorio");
        CategoriaEquipo catLaptop = getCategoria("Laptop");
        CategoriaEquipo catServer = getCategoria("Servidor");
        CategoriaEquipo catPrinter = getCategoria("Impresora");
        CategoriaEquipo catSwitch = getCategoria("Switch de Red");
        CategoriaEquipo catRouter = getCategoria("Router");
        CategoriaEquipo catMonitor = getCategoria("Monitor");

        Modelo modDesktop = getModelo("OptiPlex 7090");
        Modelo modLaptop = getModelo("EliteBook 840 G8");
        Modelo modServer = getModelo("PowerEdge R750");
        Modelo modPrinter = getModelo("Z2 Tower G9"); // placeholder model for non-printer
        Modelo modSwitch = getModelo("ProLiant DL380 Gen10"); // placeholder
        Modelo modRouter = getModelo("Vostro 3510"); // placeholder
        Modelo modMonitor = getModelo("ThinkCentre M90t"); // placeholder

        List<Equipo> equipos = new ArrayList<>();

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-001")
                .numSerie("SN-UN-001")
                .detalleEquipo("Estación de trabajo para oficina administrativa")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 0))
                .categoriaEquipo(catDesktop)
                .modelo(modDesktop)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-002")
                .numSerie("SN-UN-002")
                .detalleEquipo("Laptop para docente")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 1))
                .categoriaEquipo(catLaptop)
                .modelo(modLaptop)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-003")
                .numSerie("SN-UN-003")
                .detalleEquipo("Servidor académico")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 2))
                .categoriaEquipo(catServer)
                .modelo(modServer)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-004")
                .numSerie("SN-UN-004")
                .detalleEquipo("Impresora para secretaría")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 3))
                .categoriaEquipo(catPrinter)
                .modelo(modPrinter)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-005")
                .numSerie("SN-UN-005")
                .detalleEquipo("Switch principal de piso")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 4))
                .categoriaEquipo(catSwitch)
                .modelo(modSwitch)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-006")
                .numSerie("SN-UN-006")
                .detalleEquipo("Router de enlace externo")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 5))
                .categoriaEquipo(catRouter)
                .modelo(modRouter)
                .build());

        equipos.add(Equipo.builder()
                .codigoEquipo("EQ-UNASAM-007")
                .numSerie("SN-UN-007")
                .detalleEquipo("Monitor para laboratorio")
                .estadoEquipo(EstadoEquipo.OPERATIVO)
                .activo(getActivoIndex(activos, 6))
                .categoriaEquipo(catMonitor)
                .modelo(modMonitor)
                .build());

        equipoRepository.saveAll(equipos);
        log.info("Equipos sembrados: {}", equipos.size());
    }

    private CategoriaEquipo getCategoria(String nombre) {
        Optional<CategoriaEquipo> opt = categoriaEquipoRepository.findByCategoriaEquipo(nombre);
        return opt.orElseGet(() -> categoriaEquipoRepository.findAll().stream().findFirst()
                .orElse(null));
    }

    private Modelo getModelo(String nombre) {
        Optional<Modelo> opt = modeloRepository.findByNombreModelo(nombre);
        return opt.orElseGet(() -> modeloRepository.findAll().stream().findFirst()
                .orElse(null));
    }

    private Activo getActivoIndex(List<Activo> activos, int index) {
        if (activos == null || activos.isEmpty()) return null;
        return activos.get(Math.min(index, activos.size() - 1));
    }
}