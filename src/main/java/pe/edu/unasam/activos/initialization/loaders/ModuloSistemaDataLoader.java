package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoModulo;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.sistema.domain.ModuloSistema;
import pe.edu.unasam.activos.modules.sistema.repository.ModuloSistemaRepository;

@Component
@Order(1)
@RequiredArgsConstructor
public class ModuloSistemaDataLoader extends AbstractDataLoader {

    private final ModuloSistemaRepository moduloSistemaRepository;

    @Override
    protected String getLoaderName() {
        return "Módulos del Sistema";
    }

    @Override
    protected boolean shouldLoad() {
        return true;
    }

    @Override
    @Transactional
    protected void loadData() {
        upsert("Reportes", "Generación de reportes e informes", "ti-chart-bar", "/reportes/inventario-general", 1);

        upsert("Equipos", "Gestión de equipos físicos", "ti-cpu", "/equipos/equipos", 2);
        upsert("Categoría de Equipos", "Categorías de equipos", "ti-tag", "/equipos/categoria-equipos", 3);
        upsert("Marcas", "Marcas de equipos", "ti-tags", "/equipos/marcas", 4);
        upsert("Modelos", "Modelos de equipos", "ti-devices-pc", "/equipos/modelos", 5);
        upsert("Componentes", "Componentes de equipos", "ti-cpu", "/equipos/componentes", 6);
        upsert("Categoría de Componentes", "Categorías de componentes", "ti-components",
                "/equipos/categoria-componentes", 7);

        upsert("Aplicativos", "Gestión de aplicativos de software", "ti-app-window", "/software/aplicativos", 8);
        upsert("Licencias", "Gestión de licencias de software", "ti-license", "/software/licencias", 9);
        upsert("APIs", "APIs e integraciones", "ti-plug", "/software/apis", 10);
        upsert("Tipo de Aplicativos", "Tipos de aplicativos", "ti-apps", "/software/tipo_aplicativos", 11);
        upsert("Tipo de Licencias", "Tipos de licencias", "ti-id", "/software/tipo_licencias", 12);

        upsert("Servidores", "Gestión de servidores", "ti-server", "/servidor/servidores", 13);
        upsert("Rol de Servidores", "Roles de servidores", "ti-shield", "/servidor/rol_servidores", 14);
        upsert("Recurso de Servidores", "Recursos y capacidades de servidores", "ti-cpu",
                "/servidor/recurso_servidores", 15);

        upsert("Mantenimientos", "Registro de mantenimientos", "ti-clipboard-list", "/mantenimiento/mantenimientos",
                16);
        upsert("Calendario", "Calendario y programación", "ti-calendar-event", "/mantenimiento/calendario", 17);
        upsert("Técnicos", "Gestión de técnicos de mantenimiento", "ti-user-cog", "/mantenimiento/tecnicos", 18);
        upsert("Especialidades", "Especialidades técnicas", "ti-star", "/mantenimiento/especialidades", 19);
        upsert("Tipo de Mantenimiento", "Tipos de mantenimientos", "ti-category", "/mantenimiento/tipo_mantenimientos",
                20);

        upsert("Responsables", "Responsables de activos", "ti-user-check", "/organizacion/responsables", 21);
        upsert("Oficinas", "Oficinas y ubicaciones físicas", "ti-building", "/organizacion/oficinas", 22);
        upsert("Departamentos", "Departamentos de la institución", "ti-building-community",
                "/organizacion/departamentos", 23);
        upsert("Cargos", "Cargos del personal", "ti-briefcase", "/organizacion/cargos", 24);
        upsert("Tipo de Oficinas", "Tipos de oficinas", "ti-office", "/organizacion/tipo-oficinas", 25);

        upsert("Proveedores", "Gestión de proveedores", "ti-truck-delivery", "/proveedores", 26);
        upsert("Orígenes", "Orígenes de adquisición de activos", "ti-building-store", "/proveedores/origenes", 27);

        upsert("Usuarios", "Usuarios del sistema", "ti-users", "/seguridad/usuarios", 28);
        upsert("Roles", "Roles y permisos de usuarios", "ti-user-shield", "/seguridad/roles", 29);
        upsert("Módulos", "Gestión de módulos del sistema", "ti-box-multiple", "/seguridad/modulos", 30);
        upsert("Acciones", "Acciones disponibles en el sistema", "ti-actions", "/seguridad/acciones", 31);

        upsert("Configuración", "Configuración general del sistema", "ti-settings", "/sistema/configuraciones", 32);
        upsert("Auditoría", "Registro de auditoría del sistema", "ti-file-search", "/sistema/auditorias", 33);
        upsert("Sesiones", "Sesiones activas de usuarios", "ti-login", "/sistema/sesiones", 34);
    }

    private void upsert(String nombre, String descripcion, String icono, String ruta, int orden) {
        ModuloSistema existente = moduloSistemaRepository.findByNombreModulo(nombre)
                .orElseGet(() -> moduloSistemaRepository.findByRutaModulo(ruta).orElse(null));

        if (existente == null) {
            ModuloSistema nuevo = crearModulo(nombre, descripcion, icono, ruta, orden);
            moduloSistemaRepository.save(nuevo);
            return;
        }

        boolean changed = false;
        if (!equalsStr(existente.getDescripcionModulo(), descripcion)) {
            existente.setDescripcionModulo(descripcion);
            changed = true;
        }
        if (!equalsStr(existente.getIconoModulo(), icono)) {
            existente.setIconoModulo(icono);
            changed = true;
        }
        if (!equalsStr(existente.getRutaModulo(), ruta)) {
            existente.setRutaModulo(ruta);
            changed = true;
        }
        if (existente.getOrdenModulo() == null || !existente.getOrdenModulo().equals(orden)) {
            existente.setOrdenModulo(orden);
            changed = true;
        }
        if (existente.getEstadoModulo() != EstadoModulo.ACTIVO) {
            existente.setEstadoModulo(EstadoModulo.ACTIVO);
            changed = true;
        }

        if (changed) {
            moduloSistemaRepository.save(existente);
        }
    }

    private boolean equalsStr(String a, String b) {
        return (a == null && b == null) || (a != null && a.equals(b));
    }

    private ModuloSistema crearModulo(String nombre, String descripcion, String icono, String ruta, int orden) {
        return ModuloSistema.builder()
                .nombreModulo(nombre)
                .descripcionModulo(descripcion)
                .iconoModulo(icono)
                .rutaModulo(ruta)
                .ordenModulo(orden)
                .estadoModulo(EstadoModulo.ACTIVO)
                .build();
    }
}
