package pe.edu.unasam.activos.initialization.loaders;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.sistema.domain.Accion;
import pe.edu.unasam.activos.modules.sistema.domain.ModuloSistema;
import pe.edu.unasam.activos.modules.sistema.domain.Permiso;
import pe.edu.unasam.activos.modules.sistema.repository.AccionRepository;
import pe.edu.unasam.activos.modules.sistema.repository.ModuloSistemaRepository;
import pe.edu.unasam.activos.modules.sistema.repository.PermisoRepository;
import pe.edu.unasam.activos.modules.sistema.service.PermisoService;

import java.util.*;

@Component
@Order(3)
@RequiredArgsConstructor
public class PermisosDataLoader extends AbstractDataLoader {

    private final PermisoRepository permisoRepository;
    private final ModuloSistemaRepository moduloSistemaRepository;
    private final AccionRepository accionRepository;
    private final PermisoService permisoService;

    @Override
    protected String getLoaderName() {
        return "Permisos del Sistema";
    }

    @Override
    protected boolean shouldLoad() {
        // Calcular permisos esperados aplicando la regla: GENERAR solo en módulo Reportes
        List<ModuloSistema> modulos = moduloSistemaRepository.findAll();
        List<Accion> acciones = accionRepository.findAll();

        long permisosEsperados = 0;
        for (ModuloSistema modulo : modulos) {
            for (Accion accion : acciones) {
                // Saltar GENERAR si el módulo no es Reportes
                if ("GENERAR".equalsIgnoreCase(accion.getCodigoAccion())
                        && !"Reportes".equalsIgnoreCase(modulo.getNombreModulo())) {
                    continue;
                }
                permisosEsperados++;
            }
        }

        return permisoRepository.count() != permisosEsperados;
    }

    @Override
    @Transactional
    protected void loadData() {
        List<ModuloSistema> modulos = moduloSistemaRepository.findAll();
        List<Accion> acciones = accionRepository.findAll();
        List<Permiso> permisosAGenerar = new ArrayList<>();

        for (ModuloSistema modulo : modulos) {
            for (Accion accion : acciones) {
                // Saltar GENERAR si el módulo no es Reportes
                if ("GENERAR".equalsIgnoreCase(accion.getCodigoAccion())
                        && !"Reportes".equalsIgnoreCase(modulo.getNombreModulo())) {
                    continue;
                }
                String codigoPermiso = permisoService.generarCodigoPermiso(modulo.getNombreModulo(),
                        accion.getCodigoAccion());

                if (!permisoRepository.existsByCodigoPermiso(codigoPermiso)) {
                    Permiso nuevoPermiso = Permiso.builder()
                            .codigoPermiso(codigoPermiso)
                            .nombrePermiso(permisoService.generarNombrePermiso(modulo.getNombreModulo(),
                                    accion.getNombreAccion()))
                            .descripcionPermiso(permisoService.generarDescripcionPermiso(modulo.getNombreModulo(),
                                    accion.getNombreAccion()))
                            .moduloSistema(modulo)
                            .accion(accion)
                            .build();
                    permisosAGenerar.add(nuevoPermiso);
                }
            }
        }

        if (!permisosAGenerar.isEmpty()) {
            permisoRepository.saveAll(permisosAGenerar);
        }
    }
}
