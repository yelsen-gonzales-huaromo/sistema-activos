package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.sistema.domain.Permiso;
import pe.edu.unasam.activos.modules.sistema.domain.Rol;
import pe.edu.unasam.activos.modules.sistema.repository.PermisoRepository;
import pe.edu.unasam.activos.modules.sistema.repository.RolPermisoRepository;
import pe.edu.unasam.activos.modules.sistema.repository.RolRepository;

import java.util.*;

@Component
@Order(5)
@RequiredArgsConstructor
public class RolPermisoDataLoader extends AbstractDataLoader {

    private final RolRepository rolRepository;
    private final PermisoRepository permisoRepository;
    private final RolPermisoRepository rolPermisoRepository;

    @Override
    protected String getLoaderName() {
        return "Asignación de Permisos a Roles";
    }

    @Override
    protected boolean shouldLoad() {
        // Ejecutar el cargador si detectamos permisos no asignados a los roles base
        // Esto evita que cambios de nombres de módulos/acciones dejen menús ocultos

        List<Permiso> todosLosPermisos = permisoRepository.findAllWithModuloAndAccion();

        // Si no hay permisos, no hay nada que asignar
        if (todosLosPermisos.isEmpty()) {
            return false;
        }

        // Comprobar de forma ligera si el rol ADMIN_GENERAL tiene menos permisos que los existentes
        return rolRepository.findByNombreRol("ADMIN_GENERAL")
                .map(rol -> {
                    long asignados = rolPermisoRepository.countByRol(rol.getIdRol());
                    return asignados < todosLosPermisos.size();
                })
                .orElse(true);
    }

    @Override
    @Transactional
    protected void loadData() {
        Rol adminRol = rolRepository.findByNombreRol("ADMIN_GENERAL")
                .orElseThrow(() -> new RuntimeException(
                        "Rol ADMIN_GENERAL no encontrado. Asegúrate de que RolDataLoader se ejecute antes."));
        Rol editorRol = rolRepository.findByNombreRol("EDITOR")
                .orElseThrow(() -> new RuntimeException("Rol EDITOR no encontrado."));
        Rol consultaRol = rolRepository.findByNombreRol("USUARIO_CONSULTA")
                .orElseThrow(() -> new RuntimeException("Rol USUARIO_CONSULTA no encontrado."));

        List<Permiso> todosLosPermisos = permisoRepository.findAllWithModuloAndAccion();

        Set<String> accionesConsulta = Set.of("VER", "ACCEDER");
        Set<String> accionesEditor = Set.of("VER", "ACCEDER", "CREAR", "EDITAR", "ELIMINAR");

        Set<String> modulosRestringidosEditor = Set.of(
                "Usuarios", "Roles", "Permisos", "Politicas",
                "Auditoria", "Sesiones", "Configuracion", "Modulos");

        // Pre-cargar permisos actuales por rol para evitar inserciones duplicadas
        var permisosAdmin = rolPermisoRepository.findByRol_IdRol(adminRol.getIdRol());
        var permisosEditor = rolPermisoRepository.findByRol_IdRol(editorRol.getIdRol());
        var permisosConsulta = rolPermisoRepository.findByRol_IdRol(consultaRol.getIdRol());

        var adminIds = permisosAdmin.stream().map(rp -> rp.getPermiso().getIdPermiso()).collect(java.util.stream.Collectors.toSet());
        var editorIds = permisosEditor.stream().map(rp -> rp.getPermiso().getIdPermiso()).collect(java.util.stream.Collectors.toSet());
        var consultaIds = permisosConsulta.stream().map(rp -> rp.getPermiso().getIdPermiso()).collect(java.util.stream.Collectors.toSet());

        for (Permiso permiso : todosLosPermisos) {
            String codigoAccion = permiso.getAccion().getCodigoAccion();
            String nombreModulo = permiso.getModuloSistema().getNombreModulo();

            // Rol ADMIN_GENERAL: tiene todos los permisos
            if (!adminIds.contains(permiso.getIdPermiso())) {
                rolPermisoRepository.insertRolPermiso(adminRol.getIdRol(), permiso.getIdPermiso(), true);
                adminIds.add(permiso.getIdPermiso());
            }
            
            // Rol EDITOR: tiene permisos de edición, pero no en módulos restringidos
            boolean permitidoParaEditor = (accionesEditor.contains(codigoAccion)
                    || ("GENERAR".equals(codigoAccion) && "Reportes".equalsIgnoreCase(nombreModulo)))
                    && !modulosRestringidosEditor.contains(nombreModulo);
            if (permitidoParaEditor && !editorIds.contains(permiso.getIdPermiso())) {
                rolPermisoRepository.insertRolPermiso(editorRol.getIdRol(), permiso.getIdPermiso(), true);
                editorIds.add(permiso.getIdPermiso());
            }

            // Rol USUARIO_CONSULTA: solo acceso y vista
            boolean permitidoParaConsulta = accionesConsulta.contains(codigoAccion);
            if (permitidoParaConsulta && !consultaIds.contains(permiso.getIdPermiso())) {
                rolPermisoRepository.insertRolPermiso(consultaRol.getIdRol(), permiso.getIdPermiso(), true);
                consultaIds.add(permiso.getIdPermiso());
            }
        }
    }
}
