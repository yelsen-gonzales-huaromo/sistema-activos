package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoModulo;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.sistema.domain.ModuloSistema;
import pe.edu.unasam.activos.modules.sistema.repository.ModuloSistemaRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
@RequiredArgsConstructor
public class ModuloSistemaDataLoader extends AbstractDataLoader {

    private final ModuloSistemaRepository moduloSistemaRepository;

    @Override
    protected String getLoaderName() {
        return "Módulos del Sistema";
    }

    @Override
    protected boolean shouldLoad() {
        return moduloSistemaRepository.count() == 0;
    }

    @Override
    @Transactional
    protected void loadData() {
        List<ModuloSistema> modulos = new ArrayList<>();

         // ===================== SECCIÓN REPORTES =====================
        modulos.add(crearModulo("Reportes", "Generación de reportes e informes", "ti-chart-bar", "/reportes", 1));

        // ===================== SECCIÓN PRINCIPAL: INVENTARIO =====================
        modulos.add(crearModulo("Equipos", "Gestión de equipos físicos", "ti-cpu", "/equipos/equipos", 2));
        modulos.add(crearModulo("Asignación de Equipos", "Asignaciones de equipos", "ti-user-check", "/equipos/asignacion-equipos", 3));
        modulos.add(crearModulo("Categoría de Equipos", "Categorías de equipos", "ti-tag", "/equipos/categoria_equipos", 4));
        modulos.add(crearModulo("Marcas", "Marcas de equipos", "ti-tags", "/equipos/marcas", 5));
        modulos.add(crearModulo("Modelos", "Modelos de equipos", "ti-devices-pc", "/equipos/modelos", 6));
        modulos.add(crearModulo("Componentes", "Componentes de equipos", "ti-cpu", "/equipos/componentes", 7));
        modulos.add(crearModulo("Categoría de Componentes", "Categorías de componentes", "ti-components", "/equipos/categoria-componentes", 8));
        modulos.add(crearModulo("Unidad de Medida", "Unidades de medida", "ti-scale", "/equipos/unidades", 9));

        // ===================== SECCIÓN PRINCIPAL: SOFTWARE =====================
        modulos.add(crearModulo("Aplicativos", "Gestión de aplicativos de software", "ti-app-window", "/software/aplicativos", 10));
        modulos.add(crearModulo("Licencias", "Gestión de licencias de software", "ti-license", "/software/licencias", 11));
        modulos.add(crearModulo("Asignación de Licencias", "Asignaciones de licencias", "ti-user-check", "/software/asignacion-licencias", 12));
        modulos.add(crearModulo("APIs", "APIs e integraciones", "ti-plug", "/software/apis", 13));
        modulos.add(crearModulo("Tipo de Aplicativos", "Tipos de aplicativos", "ti-apps", "/software/tipo_aplicativos", 14));
        modulos.add(crearModulo("Tipo de Licencias", "Tipos de licencias", "ti-id", "/software/tipo_licencias", 15));

        // ===================== SECCIÓN INFRAESTRUCTURA =====================
        modulos.add(crearModulo("Servidores", "Gestión de servidores", "ti-server", "/servidor/servidores", 16));
        modulos.add(crearModulo("Rol de Servidores", "Roles de servidores", "ti-shield", "/servidor/rol_servidores", 17));
        modulos.add(crearModulo("Recurso de Servidores", "Recursos y capacidades de servidores", "ti-cpu", "/servidor/recurso_servidores", 18));

        // ===================== SECCIÓN OPERACIONES =====================
        modulos.add(crearModulo("Mantenimientos", "Registro de mantenimientos", "ti-clipboard-list", "/mantenimiento", 19));
        modulos.add(crearModulo("Calendario", "Calendario y programación", "ti-calendar-event", "/mantenimiento/calendario", 20));
        modulos.add(crearModulo("Técnicos", "Gestión de técnicos de mantenimiento", "ti-user-cog", "/mantenimiento/tecnicos", 21));
        modulos.add(crearModulo("Especialidades", "Especialidades técnicas", "ti-star", "/mantenimiento/especialidades", 22));
        modulos.add(crearModulo("Tipo de Mantenimiento", "Tipos de mantenimientos", "ti-category", "/mantenimiento/tipo_mantenimientos", 23));

        // ===================== SECCIÓN ORGANIZACIÓN =====================
        modulos.add(crearModulo("Responsables", "Responsables de activos", "ti-user-check", "/organizacion/responsables", 24));
        modulos.add(crearModulo("Oficinas", "Oficinas y ubicaciones físicas", "ti-building", "/organizacion/oficinas", 25));
        modulos.add(crearModulo("Departamentos", "Departamentos de la institución", "ti-building-community", "/organizacion/departamentos", 26));
        modulos.add(crearModulo("Cargos", "Cargos del personal", "ti-briefcase", "/organizacion/cargos", 27));
        modulos.add(crearModulo("Tipo de Oficinas", "Tipos de oficinas", "ti-office", "/organizacion/tipo-oficinas", 28));

        // ===================== SECCIÓN PROVEEDORES =====================
        modulos.add(crearModulo("Proveedores", "Gestión de proveedores", "ti-truck-delivery", "/proveedores", 29));
        modulos.add(crearModulo("Orígenes", "Orígenes de adquisición de activos", "ti-building-store", "/proveedores/origenes", 30));

        // ===================== SECCIÓN ADMINISTRACIÓN: SEGURIDAD =====================
        modulos.add(crearModulo("Usuarios", "Usuarios del sistema", "ti-users", "/seguridad/usuarios", 31));
        modulos.add(crearModulo("Roles", "Roles y permisos de usuarios", "ti-user-shield", "/seguridad/roles", 32));
        modulos.add(crearModulo("Módulos", "Gestión de módulos del sistema", "ti-box-multiple", "/seguridad/modulos", 33));
        modulos.add(crearModulo("Acciones", "Acciones disponibles en el sistema", "ti-actions", "/seguridad/acciones", 34));

        // ===================== SECCIÓN ADMINISTRACIÓN: SISTEMA =====================
        modulos.add(crearModulo("Configuración", "Configuración general del sistema", "ti-settings", "/sistema/configuraciones", 35));
        modulos.add(crearModulo("Auditoría", "Registro de auditoría del sistema", "ti-file-search", "/sistema/auditorias", 36));
        modulos.add(crearModulo("Sesiones", "Sesiones activas de usuarios", "ti-login", "/sistema/sesiones", 37));
        
        moduloSistemaRepository.saveAll(modulos);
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
