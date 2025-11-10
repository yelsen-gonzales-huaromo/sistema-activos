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

import java.util.*;

@Component
@Order(30)
@RequiredArgsConstructor
@Slf4j
public class LicenciaDataLoader extends AbstractDataLoader {

    private final LicenciaRepository licenciaRepository;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final AplicativoRepository aplicativoRepository;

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

        // ==================== SISTEMAS OPERATIVOS ====================

        // COMERCIALES - Con clave y cantidad
        licencias.add(createLicenciaComercial(
                "WIN-SRV-2022-DATACENTER-001",
                50, 45,
                "Windows Server 2022",
                tipoOEM));

        licencias.add(createLicenciaComercial(
                "WIN11-PRO-VOL-2024-001",
                200, 180,
                "Windows 11 Pro",
                tipoEnterprise));

        licencias.add(createLicenciaComercial(
                "WIN10-PRO-VOL-2023-001",
                350, 320,
                "Windows 10 Pro",
                tipoEnterprise));

        // GRATUITAS - Sin clave ni cantidad
        licencias.add(createLicenciaGratuita("Ubuntu Server", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Ubuntu Desktop", tipoOpenSource));
        licencias.add(createLicenciaGratuita("CentOS Stream", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Debian", tipoOpenSource));

        // ==================== BASES DE DATOS ====================

        // COMERCIAL
        licencias.add(createLicenciaComercial(
                "SQLSERVER-2022-STD-EDU-001",
                25, 22,
                "SQL Server 2022",
                tipoEducativa));

        // GRATUITAS
        licencias.add(createLicenciaGratuita("PostgreSQL", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MySQL", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MariaDB", tipoOpenSource));
        licencias.add(createLicenciaGratuita("MongoDB", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Redis", tipoOpenSource));

        // ==================== OFIMÁTICA ====================

        // COMERCIALES
        licencias.add(createLicenciaComercial(
                "M365-EDU-A3-FACULTY-001",
                150, 135,
                "Microsoft Office 365",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "M365-EDU-A3-STUDENT-001",
                5000, 4850,
                "Microsoft Office 365",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "OFFICE-2021-PRO-VOL-001",
                80, 72,
                "Microsoft Office 2021",
                tipoPerpetua));

        licencias.add(createLicenciaComercial(
                "ACROBAT-PRO-2024-EDU-001",
                30, 28,
                "Adobe Acrobat Pro",
                tipoEducativa));

        // GRATUITAS
        licencias.add(createLicenciaGratuita("LibreOffice", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Adobe Acrobat Reader", tipoOpenSource));

        // ==================== ANTIVIRUS Y SEGURIDAD ====================

        // COMERCIALES
        licencias.add(createLicenciaComercial(
                "ESET-ENDPOINT-EDU-2024-001",
                300, 285,
                "ESET Endpoint Security",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "KASPERSKY-ENDPOINT-EDU-2024-001",
                200, 190,
                "Kaspersky Endpoint Security",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "FORTINET-VPN-CLIENT-ENT-001",
                500, 480,
                "Fortinet FortiClient",
                tipoEnterprise));

        licencias.add(createLicenciaComercial(
                "SOPHOS-FW-XG-EDU-001",
                10, 10,
                "Sophos Firewall",
                tipoEducativa));

        // GRATUITA (incluida en Windows)
        licencias.add(createLicenciaGratuita("Windows Defender", tipoOEM));

        // ==================== NAVEGADORES ====================

        licencias.add(createLicenciaGratuita("Google Chrome", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Mozilla Firefox", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Microsoft Edge", tipoOEM));

        // ==================== UTILIDADES ====================

        // COMERCIALES
        licencias.add(createLicenciaComercial(
                "WINRAR-EDU-2024-001",
                100, 92,
                "WinRAR",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "TEAMVIEWER-EDU-2024-001",
                50, 45,
                "TeamViewer",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "ANYDESK-PROF-2024-001",
                30, 28,
                "AnyDesk",
                tipoPorUsuario));

        // GRATUITAS
        licencias.add(createLicenciaGratuita("7-Zip", tipoOpenSource));
        licencias.add(createLicenciaGratuita("VLC Media Player", tipoOpenSource));

        // ==================== DESARROLLO ====================

        // COMERCIALES
        licencias.add(createLicenciaComercial(
                "INTELLIJ-EDU-2024-001",
                100, 95,
                "IntelliJ IDEA",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "VS2022-ENTERPRISE-EDU-001",
                50, 48,
                "Visual Studio 2022",
                tipoEducativa));

        // GRATUITAS
        licencias.add(createLicenciaGratuita("Visual Studio Code", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Eclipse IDE", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Git", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Node.js", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Python", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Docker Desktop", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Postman", tipoOpenSource));

        // ==================== VIRTUALIZACIÓN ====================

        // COMERCIALES
        licencias.add(createLicenciaComercial(
                "VMWARE-VSPHERE-EDU-2024-001",
                20, 18,
                "VMware vSphere",
                tipoEducativa));

        licencias.add(createLicenciaComercial(
                "VMWARE-ESXI-EDU-2024-001",
                50, 48,
                "VMware ESXi",
                tipoEducativa));

        // GRATUITAS
        licencias.add(createLicenciaGratuita("Hyper-V", tipoOEM));
        licencias.add(createLicenciaGratuita("VirtualBox", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Proxmox VE", tipoOpenSource));

        // ==================== MIDDLEWARE ====================

        licencias.add(createLicenciaGratuita("Apache Tomcat", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Apache HTTP Server", tipoOpenSource));
        licencias.add(createLicenciaGratuita("Nginx", tipoOpenSource));
        licencias.add(createLicenciaGratuita("IIS", tipoOEM));

        // ==================== SISTEMAS ACADÉMICOS UNASAM ====================

        licencias.add(createLicenciaGratuita("SIGA UNASAM", null));
        licencias.add(createLicenciaGratuita("Aula Virtual UNASAM", null));
        licencias.add(createLicenciaGratuita("Portal de Admisión", null));
        licencias.add(createLicenciaGratuita("Sistema de Biblioteca", null));
        licencias.add(createLicenciaGratuita("Sistema de Grados y Títulos", null));
        licencias.add(createLicenciaGratuita("Sistema de Encuestas Estudiantiles", null));
        licencias.add(createLicenciaGratuita("Repositorio Institucional", null));

        // ==================== SISTEMAS ADMINISTRATIVOS/ERP ====================

        licencias.add(createLicenciaGratuita("SIAF Universidad", null));
        licencias.add(createLicenciaGratuita("Sistema de Recursos Humanos", null));
        licencias.add(createLicenciaGratuita("Sistema de Trámite Documentario", null));
        licencias.add(createLicenciaGratuita("Sistema de Logística", null));
        licencias.add(createLicenciaGratuita("Sistema de Mesa de Partes", null));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Proyectos", null));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Inventarios", null));
        licencias.add(createLicenciaGratuita("Sistema de Gestión de Calendarios", null));

        // ==================== LICENCIAS VENCIDAS ====================

        licencias.add(createLicenciaVencida(
                "ESET-ENDPOINT-EDU-2023-001",
                100,
                "ESET Endpoint Security",
                tipoEducativa));

        licencias.add(createLicenciaVencida(
                "WINRAR-EDU-2023-001",
                50,
                "WinRAR",
                tipoEducativa));

        licencias.add(createLicenciaVencida(
                "M365-EDU-A3-FACULTY-2023-001",
                150,
                "Microsoft Office 365",
                tipoEducativa));

        // ==================== LICENCIAS EN PROCESO ====================

        licencias.add(createLicenciaEnProceso(
                "ADOBE-CC-EDU-2025-001",
                100,
                "Adobe Acrobat Pro",
                tipoEducativa));

        licencias.add(createLicenciaEnProceso(
                "WIN11-PRO-VOL-2025-001",
                150,
                "Windows 11 Pro",
                tipoEnterprise));

        licenciaRepository.saveAll(licencias);
        log.info("Licencias sembradas: {} (comerciales: 24, gratuitas: 44, total: {})",
                licencias.size(), licencias.size());
    }

    // Licencia COMERCIAL con clave y cantidad
    private Licencia createLicenciaComercial(String clave, int cantidad, int disponible,
            String nombreAplicativo, TipoLicencia tipoLicencia) {
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(disponible)
                .estadoLicencia(EstadoLicencia.ACTIVO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(null) // Sin activo
                .build();
    }

    // Licencia GRATUITA sin clave ni cantidad
    private Licencia createLicenciaGratuita(String nombreAplicativo, TipoLicencia tipoLicencia) {
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);

        return Licencia.builder()
                .claveLicencia(null) // Sin clave
                .cantidadLicencia(null) // Sin límite
                .cantidadDisponible(null) // Sin control
                .estadoLicencia(EstadoLicencia.ACTIVO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia) // Puede ser null para sistemas propios
                .activo(null) // Sin activo
                .build();
    }

    // Licencia VENCIDA
    private Licencia createLicenciaVencida(String clave, int cantidad, String nombreAplicativo,
            TipoLicencia tipoLicencia) {
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(0) // Todo usado/expirado
                .estadoLicencia(EstadoLicencia.VENCIDO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(null) // Sin activo
                .build();
    }

    // Licencia EN PROCESO
    private Licencia createLicenciaEnProceso(String clave, int cantidad, String nombreAplicativo,
            TipoLicencia tipoLicencia) {
        Aplicativo aplicativo = getAplicativo(nombreAplicativo);

        return Licencia.builder()
                .claveLicencia(clave)
                .cantidadLicencia(cantidad)
                .cantidadDisponible(cantidad) // Aún no asignadas
                .estadoLicencia(EstadoLicencia.EN_PROCESO)
                .aplicativo(aplicativo)
                .tipoLicencia(tipoLicencia)
                .activo(null) // Sin activo
                .build();
    }

    private Aplicativo getAplicativo(String nombreAplicativo) {
        return aplicativoRepository.findByNombreAplicativo(nombreAplicativo)
                .orElseThrow(() -> new RuntimeException("Aplicativo no encontrado: " + nombreAplicativo));
    }

    private TipoLicencia getTipoLicencia(String nombre) {
        return tipoLicenciaRepository.findByTipoLicencia(nombre)
                .orElseThrow(() -> new RuntimeException("Tipo de licencia no encontrado: " + nombre));
    }
}
