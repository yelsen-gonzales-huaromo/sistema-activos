package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.EstadoEspecificacion;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.domain.EquipoEspecificacion;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoEspecificacionRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(35)
@RequiredArgsConstructor
@Slf4j
public class EquipoEspecificacionDataLoader extends AbstractDataLoader {

    private final EquipoEspecificacionRepository especificacionRepository;
    private final EquipoRepository equipoRepository;
    private final ComponenteRepository componenteRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

    @Override
    protected String getLoaderName() {
        return "Especificaciones de Equipos";
    }

    @Override
    protected boolean shouldLoad() {
        Optional<Equipo> eq1 = equipoRepository.findByCodigoEquipo("EQ-UNASAM-001");
        if (eq1.isPresent()) {
            return especificacionRepository.findByEquipo_IdEquipo(eq1.get().getIdEquipo()).isEmpty();
        }
        return true;
    }

    @Override
    @Transactional
    protected void loadData() {
        Optional<Equipo> eq1Opt = equipoRepository.findByCodigoEquipo("EQ-UNASAM-001");
        Optional<Equipo> eq2Opt = equipoRepository.findByCodigoEquipo("EQ-UNASAM-002");

        List<Componente> compsCPU = getComponentesPorCategoria("Procesador");
        List<Componente> compsRAM = getComponentesPorCategoria("Memoria RAM");
        List<Componente> compsDisk = getComponentesPorCategoria("Almacenamiento");

        List<EquipoEspecificacion> especificaciones = new ArrayList<>();

        if (eq1Opt.isPresent()) {
            Equipo eq1 = eq1Opt.get();
            addIfAvailable(especificaciones, eq1, compsCPU, 0);
            addIfAvailable(especificaciones, eq1, compsRAM, 0);
            addIfAvailable(especificaciones, eq1, compsDisk, 0);
        }

        if (eq2Opt.isPresent()) {
            Equipo eq2 = eq2Opt.get();
            addIfAvailable(especificaciones, eq2, compsCPU, 1);
            addIfAvailable(especificaciones, eq2, compsRAM, 1);
            addIfAvailable(especificaciones, eq2, compsDisk, 1);
        }

        if (!especificaciones.isEmpty()) {
            especificacionRepository.saveAll(especificaciones);
            log.info("Especificaciones sembradas: {}", especificaciones.size());
        } else {
            log.warn("No se agregaron especificaciones: faltan equipos o componentes base");
        }
    }

    private List<Componente> getComponentesPorCategoria(String nombreCategoria) {
        var categoriaOpt = categoriaComponenteRepository.findByCategoriaComponente(nombreCategoria);
        if (categoriaOpt.isEmpty()) return java.util.Collections.emptyList();
        return componenteRepository.findByCategoriaComponente_IdCategoriaComponente(
                categoriaOpt.get().getIdCategoriaComponente()
        );
    }

    private void addIfAvailable(List<EquipoEspecificacion> list, Equipo equipo, List<Componente> comps, int idx) {
        if (comps == null || comps.isEmpty()) return;
        Componente comp = comps.get(Math.min(idx, comps.size() - 1));
        // Evitar duplicados si ya existe
        var existente = especificacionRepository.findByEquipoAndComponente(equipo.getIdEquipo(), comp.getIdComponente());
        if (existente.isPresent()) return;
        list.add(EquipoEspecificacion.builder()
                .equipo(equipo)
                .componente(comp)
                .estadoEspecificacion(EstadoEspecificacion.ACTIVO)
                .build());
    }
}