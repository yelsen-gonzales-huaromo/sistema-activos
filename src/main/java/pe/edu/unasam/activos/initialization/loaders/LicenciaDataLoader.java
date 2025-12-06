package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Origen;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Component
@Order(30)
@RequiredArgsConstructor
@Slf4j
public class LicenciaDataLoader extends AbstractDataLoader {

    private final LicenciaRepository licenciaRepository;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final AplicativoRepository aplicativoRepository;
    private final ActivoRepository activoRepository;
    private final ProveedorRepository proveedorRepository;
    private final OrigenRepository origenRepository;

    @Override
    protected String getLoaderName() {
        return "Licencias";
    }

    @Override
    protected boolean shouldLoad() {
        long count = licenciaRepository.count();
        log.info("Verificando si cargar licencias. Count actual: {}", count);
        return count == 0;
    }

    @Override
    @Transactional
    protected void loadData() {
        log.info("Iniciando carga de licencias...");
        List<Licencia> licencias = new ArrayList<>();

        // Obtener tipos de licencia
        TipoLicencia tipoEducativa = getTipoLicencia("Educativa");
        TipoLicencia tipoEnterprise = getTipoLicencia("Enterprise");
        TipoLicencia tipoOEM = getTipoLicencia("OEM");
        TipoLicencia tipoPorUsuario = getTipoLicencia("Por Usuario");
        TipoLicencia tipoPerpetua = getTipoLicencia("Perpetua");
        TipoLicencia tipoOpenSource = getTipoLicencia("Open Source");

        // Obtener orígenes
        Origen origenCompra = getOrigen("Compra");
        Origen origenDonacion = getOrigen("Donación");
        Origen origenConvenio = getOrigen("Convenio Interinstitucional");
        Origen origenLicitacion = getOrigen("Licitación/Adjudicación");

        // ==================== SISTEMAS OPERATIVOS ====================

        // Windows Server 2022 - Compra mediante licitación
        licencias.add(createLicenciaConActivo(
                "WIN-SRV-2022-DATACENTER-001",
                50, 45,
                "Windows Server 2022",
                tipoOEM,
                new BigDecimal("18500.00"),
                LocalDate.of(2023, 3, 15),
                LocalDate.of(2026, 3, 15),
                "Microsoft Perú",
                origenLicitacion,
                "50 licencias Windows Server 2022 Datacenter - Proceso Licitación N° 001-2023-UNASAM"));

        // Windows 11 Pro - Compra por volumen
        licencias.add(createLicenciaConActivo(
                "WIN11-PRO-VOL-2024-001",
                200, 180,
                "Windows 11 Pro",
                tipoEnterprise,
                new BigDecimal("9800.00"),
                LocalDate.of(2024, 1, 20),
                LocalDate.of(2027, 1, 20),
                "Microsoft Perú",
                origenCompra,
                "200 licencias Windows 11 Pro por volumen - Oficinas administrativas"));

        // Windows 10 Pro - Compra anterior
        licencias.add(createLicenciaConActivo(
                "WIN10-PRO-VOL-2023-001",
                350, 320,
                "Windows 10 Pro",
                tipoEnterprise,
                new BigDecimal("14200.00"),
                LocalDate.of(2023, 8, 10),
                LocalDate.of(2026, 8, 10),
                "Microsoft Perú",
                origenCompra,
                "350 licencias Windows 10 Pro - Laboratorios y aulas de cómputo"));

        // Linux - Gratuitos pero con tipo de licencia
        licencias.add(createLicenciaGratuita("Ubuntu Server", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Ubuntu Desktop", tipoOpenSource));
        licencias.add(createLicenciaGratuita("CentOS Stream", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Debian", tipoOpenSource));

        // ==================== BASES DE DATOS ====================

        // SQL Server - Licencia educativa por donación
        licencias.add(createLicenciaConActivo(
                "SQLSERVER-2022-STD-EDU-001",
                25, 22,
                "SQL Server 2022",
                tipoEducativa,
                new BigDecimal("0.00"),
                LocalDate.of(2024, 5, 12),
                LocalDate.of(2027, 5, 12),
                "Microsoft Perú",
                origenDonacion,
                "25 licencias SQL Server 2022 Standard Educativo - Donación Microsoft"));

        // Bases de datos gratuitas
        licencias.add(createLicenciaGratuita("PostgreSQL", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MySQL", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MariaDB", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MongoDB", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Redis", tipoOpenSource));

        // ==================== OFIMÁTICA ====================

        // Microsoft 365 Docentes - Suscripción educativa anual
        licencias.add(createLicenciaConActivo(
                "M365-EDU-A3-FACULTY-001",
                150, 135,
                "Microsoft Office 365",
                tipoEducativa,
                new BigDecimal("21600.00"),
                LocalDate.of(2024, 2, 1),
                LocalDate.of(2025, 2, 1),
                "Microsoft Perú",
                origenCompra,
                "150 suscripciones Microsoft 365 A3 para docentes - Renovación anual"));

        // Microsoft 365 Estudiantes - Convenio educativo
        licencias.add(createLicenciaConActivo(
                "M365-EDU-A3-STUDENT-001",
                5000, 4850,
                "Microsoft Office 365",
                tipoEducativa,
                new BigDecimal("0.00"),
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2027, 3, 1),
                "Microsoft Perú",
                origenConvenio,
                "5000 licencias Microsoft 365 A3 estudiantes - Convenio Educativo Microsoft"));

        // Office 2021 - Licencia perpetua
        licencias.add(createLicenciaConActivo(
                "OFFICE-2021-PRO-VOL-001",
                80, 72,
                "Microsoft Office 2021",
                tipoPerpetua,
                new BigDecimal("5600.00"),
                LocalDate.of(2023, 11, 15),
                null, // Perpetua, sin expiración
                "Microsoft Perú",
                origenCompra,
                "80 licencias Office 2021 Professional Plus perpetuas"));

        // Adobe Acrobat Pro - Suscripción anual
        licencias.add(createLicenciaConActivo(
                "ACROBAT-PRO-2024-EDU-001",
                30, 28,
                "Adobe Acrobat Pro",
                tipoEducativa,
                new BigDecimal("2850.00"),
                LocalDate.of(2024, 6, 1),
                LocalDate.of(2025, 6, 1),
                "Adobe Perú",
                origenCompra,
                "30 suscripciones Adobe Acrobat Pro DC para Secretaría General"));

        // Software gratuito
        licencias.add(createLicenciaGratuita("LibreOffice", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Adobe Acrobat Reader", tipoOpenSource));

        // ==================== ANTIVIRUS Y SEGURIDAD ====================

        // ESET - Renovación anual
        licencias.add(createLicenciaConActivo(
                "ESET-ENDPOINT-EDU-2024-001",
                300, 285,
                "ESET Endpoint Security",
                tipoEducativa,
                new BigDecimal("7200.00"),
                LocalDate.of(2024, 9, 1),
                LocalDate.of(2025, 9, 1),
                "ESET Latinoamérica",
                origenCompra,
                "300 licencias ESET Endpoint Security - Protección estaciones de trabajo"));

        // Kaspersky - Renovación anual
        licencias.add(createLicenciaConActivo(
                "KASPERSKY-ENDPOINT-EDU-2024-001",
                200, 190,
                "Kaspersky Endpoint Security",
                tipoEducativa,
                new BigDecimal("5800.00"),
                LocalDate.of(2024, 10, 15),
                LocalDate.of(2025, 10, 15),
                "Kaspersky Perú",
                origenCompra,
                "200 licencias Kaspersky Endpoint - Servidores y equipos críticos"));

        // FortiClient - Licencia enterprise
        licencias.add(createLicenciaConActivo(
                "FORTINET-VPN-CLIENT-ENT-001",
                500, 480,
                "Fortinet FortiClient",
                tipoEnterprise,
                new BigDecimal("13500.00"),
                LocalDate.of(2023, 7, 20),
                LocalDate.of(2026, 7, 20),
                "Cisco Perú",
                origenLicitacion,
                "500 licencias FortiClient VPN - Acceso remoto institucional"));

        // Sophos Firewall - Licencia anual
        licencias.add(createLicenciaConActivo(
                "SOPHOS-FW-XG-EDU-001",
                10, 10,
                "Sophos Firewall",
                tipoEducativa,
                new BigDecimal("9500.00"),
                LocalDate.of(2024, 4, 10),
                LocalDate.of(2025, 4, 10),
                "Cisco Perú",
                origenCompra,
                "10 licencias Sophos Firewall XG - Protección perimetral datacenter"));

        // Windows Defender - Incluido en Windows
        licencias.add(createLicenciaGratuita("Windows Defender", tipoOEM));

        // ==================== NAVEGADORES ====================
        licencias.add(createLicenciaGratuita("Google Chrome", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Mozilla Firefox", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Microsoft Edge", tipoOEM));

        // ==================== UTILIDADES ====================

        // WinRAR - Licencia educativa
        licencias.add(createLicenciaConActivo(
                "WINRAR-EDU-2024-001",
                100, 92,
                "WinRAR",
                tipoEducativa,
                new BigDecimal("950.00"),
                LocalDate.of(2024, 1, 5),
                LocalDate.of(2026, 1, 5),
                "Intcomex Perú",
                origenCompra,
                "100 licencias WinRAR - Compresión de archivos institucionales"));

        // TeamViewer - Suscripción anual
        licencias.add(createLicenciaConActivo(
                "TEAMVIEWER-EDU-2024-001",
                50, 45,
                "TeamViewer",
                tipoEducativa,
                new BigDecimal("4200.00"),
                LocalDate.of(2024, 7, 1),
                LocalDate.of(2025, 7, 1),
                "Intcomex Perú",
                origenCompra,
                "50 licencias TeamViewer - Soporte remoto Oficina de Informática"));

        // AnyDesk - Licencia por usuario
        licencias.add(createLicenciaConActivo(
                "ANYDESK-PROF-2024-001",
                30, 28,
                "AnyDesk",
                tipoPorUsuario,
                new BigDecimal("1450.00"),
                LocalDate.of(2024, 3, 20),
                LocalDate.of(2025, 3, 20),
                "Intcomex Perú",
                origenCompra,
                "30 licencias AnyDesk Professional - Asistencia técnica"));

        // Software gratuito
        licencias.add(createLicenciaGratuita("7-Zip", tipoOpenSource));
        licencias.add(createLicenciaGratuita("VLC Media Player", tipoOpenSource));

        // ==================== DESARROLLO ====================

        // IntelliJ IDEA - Licencia educativa gratuita
        licencias.add(createLicenciaConActivo(
                "INTELLIJ-EDU-2024-001",
                100, 95,
                "IntelliJ IDEA",
                tipoEducativa,
                new BigDecimal("0.00"),
                LocalDate.of(2024, 8, 1),
                LocalDate.of(2025, 8, 1),
                "Oracle Perú",
                origenConvenio,
                "100 licencias IntelliJ IDEA Ultimate Educational - Convenio JetBrains"));

        // Visual Studio 2022 - Licencia educativa
        licencias.add(createLicenciaConActivo(
                "VS2022-ENTERPRISE-EDU-001",
                50, 48,
                "Visual Studio 2022",
                tipoEducativa,
                new BigDecimal("0.00"),
                LocalDate.of(2024, 9, 15),
                LocalDate.of(2025, 9, 15),
                "Microsoft Perú",
                origenConvenio,
                "50 licencias Visual Studio 2022 Enterprise - Azure Dev Tools for Teaching"));

        // IDEs y herramientas gratuitas
        licencias.add(createLicenciaGratuita("Visual Studio Code", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Eclipse IDE", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Git", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Node.js", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Python", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Docker Desktop", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Postman", tipoOpenSource));

        // ==================== VIRTUALIZACIÓN ====================

        // VMware vSphere - Licencia educativa
        licencias.add(createLicenciaConActivo(
                "VMWARE-VSPHERE-EDU-2024-001",
                20, 18,
                "VMware vSphere",
                tipoEducativa,
                new BigDecimal("18500.00"),
                LocalDate.of(2023, 10, 5),
                LocalDate.of(2026, 10, 5),
                "Intcomex Perú",
                origenCompra,
                "20 licencias VMware vSphere 8.0 - Virtualización datacenter"));

        // VMware ESXi - Licencia educativa
        licencias.add(createLicenciaConActivo(
                "VMWARE-ESXI-EDU-2024-001",
                50, 48,
                "VMware ESXi",
                tipoEducativa,
                new BigDecimal("9800.00"),
                LocalDate.of(2023, 10, 5),
                LocalDate.of(2026, 10, 5),
                "Intcomex Perú",
                origenCompra,
                "50 licencias VMware ESXi 8.0 - Hosts de virtualización"));

        // Virtualización gratuita
        licencias.add(createLicenciaGratuita("Hyper-V", tipoOEM));
        licencias.add(createLicenciaGratuita("VirtualBox", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Proxmox VE", tipoOpenSource));

        // ==================== MIDDLEWARE ====================
        licencias.add(createLicenciaGratuita("Apache Tomcat", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Apache HTTP Server", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Nginx", tipoOpenSource));
        licencias.add(createLicenciaGratuita("IIS", tipoOEM));

        // ==================== SISTEMAS ACADÉMICOS UNASAM ====================
        // Software institucional propio - Sin activo pero con tipo de licencia
        licencias.add(createLicenciaGratuita("SIGA UNASAM", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Aula Virtual UNASAM", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Portal de Admisión", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Biblioteca", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Grados y Títulos", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Encuestas Estudiantiles", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Repositorio Institucional", tipoOpenSource));

        // ==================== SISTEMAS ADMINISTRATIVOS/ERP ====================
        licencias.add(createLicenciaGratuita("SIAF Universidad", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Recursos Humanos", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Trámite Documentario", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Logística", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Mesa de Partes", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Proyectos", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Inventarios", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Calendarios", tipoOpenSource));

        // ==================== LICENCIAS VENCIDAS ====================

        // ESET 2023 - VENCIDA
        licencias.add(createLicenciaVencidaConActivo(
                "ESET-ENDPOINT-EDU-2023-001",
                100,
                "ESET Endpoint Security",
                tipoEducativa,
                new BigDecimal("2800.00"),
                LocalDate.of(2023, 9, 1),
                LocalDate.of(2024, 9, 1),
                "ESET Latinoamérica",
                origenCompra,
                "100 licencias ESET 2023 - VENCIDA - Renovada con contrato 2024"));

        // WinRAR 2023 - VENCIDA
        licencias.add(createLicenciaVencidaConActivo(
                "WINRAR-EDU-2023-001",
                50,
                "WinRAR",
                tipoEducativa,
                new BigDecimal("480.00"),
                LocalDate.of(2023, 1, 5),
                LocalDate.of(2024, 1, 5),
                "Intcomex Perú",
                origenCompra,
                "50 licencias WinRAR 2023 - VENCIDA"));

        // Microsoft 365 Docentes 2023 - VENCIDA
        licencias.add(createLicenciaVencidaConActivo(
                "M365-EDU-A3-FACULTY-2023-001",
                150,
                "Microsoft Office 365",
                tipoEducativa,
                new BigDecimal("21600.00"),
                LocalDate.of(2023, 2, 1),
                LocalDate.of(2024, 2, 1),
                "Microsoft Perú",
                origenCompra,
                "150 suscripciones M365 2023 docentes - VENCIDA - Renovada"));

        // Kaspersky 2023 - VENCIDA
        licencias.add(createLicenciaVencidaConActivo(
                "KASPERSKY-ENDPOINT-EDU-2023-001",
                200,
                "Kaspersky Endpoint Security",
                tipoEducativa,
                new BigDecimal("5800.00"),
                LocalDate.of(2023, 10, 15),
                LocalDate.of(2024, 10, 15),
                "Kaspersky Perú",
                origenCompra,
                "200 licencias Kaspersky 2023 - VENCIDA - Renovada"));

        // ==================== LICENCIAS EN PROCESO (POR ADQUIRIR) ====================

        // Adobe Creative Cloud 2025 - EN PROCESO
        licencias.add(createLicenciaEnProcesoConActivo(
                "ADOBE-CC-EDU-2025-001",
                100,
                "Adobe Acrobat Pro",
                tipoEducativa,
                new BigDecimal("9500.00"),
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "Adobe Perú",
                origenLicitacion,
                "100 suscripciones Adobe Creative Cloud - EN PROCESO - Licitación 003-2024"));

        // Windows 11 Pro adicionales - EN PROCESO
        licencias.add(createLicenciaEnProcesoConActivo(
                "WIN11-PRO-VOL-2025-001",
                150,
                "Windows 11 Pro",
                tipoEnterprise,
                new BigDecimal("7350.00"),
                LocalDate.now(),
                LocalDate.now().plusYears(3),
                "Microsoft Perú",
                origenCompra,
                "150 licencias Windows 11 Pro adicionales - EN PROCESO - Orden de compra pendiente"));

        // Autocad Education 2025 - EN PROCESO
        licencias.add(createLicenciaEnProcesoConActivo(
                "AUTOCAD-EDU-2025-001",
                80,
                "Adobe Acrobat Pro",
                tipoEducativa,
                new BigDecimal("0.00"),
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "Adobe Perú",
                origenConvenio,
                "80 licencias AutoCAD Education - EN PROCESO - Convenio Autodesk"));

        licenciaRepository.saveAll(licencias);
        log.info("Licencias sembradas: {} (comerciales con activo: 29, gratuitas sin activo: 44, total: {})",
                licencias.size(), licencias.size());
    }

    // ==================== MÉTODOS HELPER ====================

    // Licencia COMERCIAL con clave, cantidad y ACTIVO (con origen y proveedor)
    private Licencia createLicenciaConActivo(String clave, int cantidad, int disponible,
            String nombreAplicativo, TipoLicencia tipoLicencia,
            BigDecimal precio, LocalDate fechaAdquisicion, LocalDate fechaExpiracion,
            String nombreProveedor, Origen origen, String observacion) {
        
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);
        Proveedor proveedor = getProveedor(nombreProveedor);
        Activo activo = crearActivoCompleto(precio, fechaAdquisicion, fechaExpiracion, 
                                            proveedor, origen, observacion);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(disponible)
                .estadoLicencia(EstadoLicencia.ACTIVO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(activo)
                .build();
    }

    // Licencia GRATUITA sin clave, sin cantidad, SIN ACTIVO (pero CON tipo de licencia)
    private Licencia createLicenciaGratuita(String nombreAplicativo, TipoLicencia tipoLicencia) {
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);

        return Licencia.builder()
                .claveLicencia(null)
                .cantidadLicencia(null)
                .cantidadDisponible(null)
                .estadoLicencia(EstadoLicencia.ACTIVO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(null)
                .build();
    }

    // Licencia VENCIDA con ACTIVO
    private Licencia createLicenciaVencidaConActivo(String clave, int cantidad, 
            String nombreAplicativo, TipoLicencia tipoLicencia,
            BigDecimal precio, LocalDate fechaAdquisicion, LocalDate fechaExpiracion,
            String nombreProveedor, Origen origen, String observacion) {
        
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);
        Proveedor proveedor = getProveedor(nombreProveedor);
        Activo activo = crearActivoCompleto(precio, fechaAdquisicion, fechaExpiracion, 
                                            proveedor, origen, observacion);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(0)
                .estadoLicencia(EstadoLicencia.VENCIDO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(activo)
                .build();
    }

    // Licencia EN PROCESO con ACTIVO
    private Licencia createLicenciaEnProcesoConActivo(String clave, int cantidad, 
            String nombreAplicativo, TipoLicencia tipoLicencia,
            BigDecimal precio, LocalDate fechaAdquisicion, LocalDate fechaExpiracion,
            String nombreProveedor, Origen origen, String observacion) {
        
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);
        Proveedor proveedor = getProveedor(nombreProveedor);
        Activo activo = crearActivoCompleto(precio, fechaAdquisicion, fechaExpiracion, 
                                            proveedor, origen, observacion);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(cantidad)
                .estadoLicencia(EstadoLicencia.POR_VENCER)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(activo)
                .build();
    }

    // Crear activo completo con origen y proveedor
    private Activo crearActivoCompleto(BigDecimal precio, LocalDate fechaAdquisicion, 
            LocalDate fechaExpiracion, Proveedor proveedor, Origen origen, String observacion) {
        
        Activo activo = Activo.builder()
                .fechaAdquisicion(fechaAdquisicion)
                .fechaExpiracion(fechaExpiracion)
                .precioActivo(precio)
                .observaciones(observacion)
                .proveedor(proveedor)
                .origen(origen)
                .build();
        return activoRepository.save(activo);
    }

    private Aplicativo getAplicativo(String nombreAplicativo) {
        return aplicativoRepository.findByNombreAplicativo(nombreAplicativo)
                .orElseThrow(() -> new RuntimeException("Aplicativo no encontrado: " + nombreAplicativo));
    }

    private TipoLicencia getTipoLicencia(String nombre) {
        return tipoLicenciaRepository.findByTipoLicencia(nombre)
                .orElseThrow(() -> new RuntimeException("Tipo de licencia no encontrado: " + nombre));
    }

    private Proveedor getProveedor(String nombreProveedor) {
        return proveedorRepository.findByNombreProveedor(nombreProveedor)
                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado: " + nombreProveedor));
    }

    private Origen getOrigen(String nombreOrigen) {
        return origenRepository.findByNombreOrigen(nombreOrigen)
                .orElseThrow(() -> new RuntimeException("Origen no encontrado: " + nombreOrigen));
    }
}
