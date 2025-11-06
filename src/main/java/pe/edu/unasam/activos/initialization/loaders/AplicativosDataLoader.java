package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.TipoAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(27)
@RequiredArgsConstructor
public class AplicativosDataLoader extends AbstractDataLoader {

    private final AplicativoRepository aplicativoRepository;
    private final TipoAplicativoRepository tipoAplicativoRepository;

    @Override
    protected String getLoaderName() {
        return "Aplicativos";
    }

    @Override
    protected boolean shouldLoad() {
        return aplicativoRepository.count() == 0;
    }

@Override
    protected void loadData() {
        List<Aplicativo> aplicativos = new ArrayList<>();

        // Obtener tipos de aplicativo
        TipoAplicativo tipoSO = tipoAplicativoRepository.findByTipoAplicativo("Sistema Operativo").orElse(null);
        TipoAplicativo tipoDB = tipoAplicativoRepository.findByTipoAplicativo("Base de Datos").orElse(null);
        TipoAplicativo tipoOfimatica = tipoAplicativoRepository.findByTipoAplicativo("Ofimática").orElse(null);
        TipoAplicativo tipoAntivirus = tipoAplicativoRepository.findByTipoAplicativo("Antivirus").orElse(null);
        TipoAplicativo tipoNavegador = tipoAplicativoRepository.findByTipoAplicativo("Navegador").orElse(null);
        TipoAplicativo tipoUtilidad = tipoAplicativoRepository.findByTipoAplicativo("Utilidad").orElse(null);
        TipoAplicativo tipoDesarrollo = tipoAplicativoRepository.findByTipoAplicativo("Desarrollo").orElse(null);
        TipoAplicativo tipoVirtualizacion = tipoAplicativoRepository.findByTipoAplicativo("Virtualización").orElse(null);
        TipoAplicativo tipoSeguridad = tipoAplicativoRepository.findByTipoAplicativo("Seguridad").orElse(null);
        TipoAplicativo tipoAcademico = tipoAplicativoRepository.findByTipoAplicativo("Gestión Académica").orElse(null);
        TipoAplicativo tipoERP = tipoAplicativoRepository.findByTipoAplicativo("ERP/Administrativo").orElse(null);
        TipoAplicativo tipoMiddleware = tipoAplicativoRepository.findByTipoAplicativo("Middleware").orElse(null);

        // ==================== SISTEMAS OPERATIVOS ====================
        
        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Windows Server 2022")
                .descripcionAplicativo("Sistema operativo para servidores empresariales con Active Directory, IIS y soporte para aplicaciones .NET")
                .urlAplicativo("https://www.microsoft.com/windows-server")
                .versionActual("21H2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Windows 11 Pro")
                .descripcionAplicativo("Sistema operativo para estaciones de trabajo administrativas y académicas")
                .urlAplicativo("https://www.microsoft.com/windows")
                .versionActual("23H2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Windows 10 Pro")
                .descripcionAplicativo("Sistema operativo para computadoras de laboratorios y oficinas")
                .urlAplicativo("https://www.microsoft.com/windows")
                .versionActual("22H2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Ubuntu Server")
                .descripcionAplicativo("Sistema operativo Linux para servidores web y aplicaciones")
                .urlAplicativo("https://ubuntu.com/server")
                .versionActual("22.04 LTS")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Ubuntu Desktop")
                .descripcionAplicativo("Sistema operativo Linux para estaciones de trabajo de desarrollo")
                .urlAplicativo("https://ubuntu.com/desktop")
                .versionActual("22.04 LTS")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("CentOS Stream")
                .descripcionAplicativo("Distribución Linux empresarial para infraestructura crítica")
                .urlAplicativo("https://www.centos.org")
                .versionActual("9")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Debian")
                .descripcionAplicativo("Sistema operativo Linux estable para servidores de bases de datos")
                .urlAplicativo("https://www.debian.org")
                .versionActual("12 Bookworm")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSO)
                .build());

        // ==================== BASES DE DATOS ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("PostgreSQL")
                .descripcionAplicativo("Sistema de gestión de base de datos relacional open source para SIGA, Biblioteca y sistemas académicos")
                .urlAplicativo("https://www.postgresql.org")
                .versionActual("16.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("MySQL")
                .descripcionAplicativo("Base de datos relacional para Moodle, Portal Web y aplicaciones PHP")
                .urlAplicativo("https://www.mysql.com")
                .versionActual("8.2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("MariaDB")
                .descripcionAplicativo("Fork de MySQL optimizado para alto rendimiento")
                .urlAplicativo("https://mariadb.org")
                .versionActual("11.2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("SQL Server 2022")
                .descripcionAplicativo("Sistema de gestión de base de datos de Microsoft para ERP, SIAF y sistemas administrativos")
                .urlAplicativo("https://www.microsoft.com/sql-server")
                .versionActual("16.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("MongoDB")
                .descripcionAplicativo("Base de datos NoSQL orientada a documentos para aplicaciones modernas")
                .urlAplicativo("https://www.mongodb.com")
                .versionActual("7.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Redis")
                .descripcionAplicativo("Base de datos en memoria para caché y sesiones de usuario")
                .urlAplicativo("https://redis.io")
                .versionActual("7.2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDB)
                .build());

        // ==================== OFIMÁTICA ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Microsoft Office 365")
                .descripcionAplicativo("Suite ofimática en la nube con Word, Excel, PowerPoint y Teams para personal administrativo")
                .urlAplicativo("https://www.office.com")
                .versionActual("2024")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoOfimatica)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Microsoft Office 2021")
                .descripcionAplicativo("Suite ofimática perpetua para equipos sin conexión constante")
                .urlAplicativo("https://www.office.com")
                .versionActual("2021")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoOfimatica)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("LibreOffice")
                .descripcionAplicativo("Suite ofimática de código abierto para laboratorios de cómputo")
                .urlAplicativo("https://www.libreoffice.org")
                .versionActual("7.6")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoOfimatica)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Adobe Acrobat Reader")
                .descripcionAplicativo("Lector de documentos PDF para visualización de syllabus, certificados y documentos oficiales")
                .urlAplicativo("https://www.adobe.com/acrobat")
                .versionActual("2024.001")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoOfimatica)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Adobe Acrobat Pro")
                .descripcionAplicativo("Editor de PDF para creación de formularios y documentos institucionales")
                .urlAplicativo("https://www.adobe.com/acrobat/acrobat-pro")
                .versionActual("2024.001")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoOfimatica)
                .build());

        // ==================== ANTIVIRUS Y SEGURIDAD ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("ESET Endpoint Security")
                .descripcionAplicativo("Solución antivirus corporativa para protección de estaciones de trabajo")
                .urlAplicativo("https://www.eset.com")
                .versionActual("10.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAntivirus)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Kaspersky Endpoint Security")
                .descripcionAplicativo("Protección avanzada contra amenazas para servidores y PCs")
                .urlAplicativo("https://www.kaspersky.com")
                .versionActual("11.8")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAntivirus)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Windows Defender")
                .descripcionAplicativo("Antivirus integrado de Windows para protección básica")
                .urlAplicativo("https://www.microsoft.com/windows/comprehensive-security")
                .versionActual("2024")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAntivirus)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Fortinet FortiClient")
                .descripcionAplicativo("Cliente VPN y endpoint security para acceso remoto seguro")
                .urlAplicativo("https://www.fortinet.com")
                .versionActual("7.2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSeguridad)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sophos Firewall")
                .descripcionAplicativo("Firewall de próxima generación para protección perimetral")
                .urlAplicativo("https://www.sophos.com")
                .versionActual("20.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoSeguridad)
                .build());

        // ==================== NAVEGADORES ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Google Chrome")
                .descripcionAplicativo("Navegador web principal para acceso a sistemas institucionales")
                .urlAplicativo("https://www.google.com/chrome")
                .versionActual("120.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoNavegador)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Mozilla Firefox")
                .descripcionAplicativo("Navegador web de código abierto alternativo")
                .urlAplicativo("https://www.mozilla.org/firefox")
                .versionActual("121.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoNavegador)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Microsoft Edge")
                .descripcionAplicativo("Navegador web integrado en Windows para compatibilidad empresarial")
                .urlAplicativo("https://www.microsoft.com/edge")
                .versionActual("120.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoNavegador)
                .build());

        // ==================== UTILIDADES ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("WinRAR")
                .descripcionAplicativo("Compresor de archivos para gestión de documentos")
                .urlAplicativo("https://www.winrar.es")
                .versionActual("6.24")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoUtilidad)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("7-Zip")
                .descripcionAplicativo("Compresor de archivos gratuito y open source")
                .urlAplicativo("https://www.7-zip.org")
                .versionActual("23.01")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoUtilidad)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("TeamViewer")
                .descripcionAplicativo("Software de acceso remoto para soporte técnico")
                .urlAplicativo("https://www.teamviewer.com")
                .versionActual("15.48")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoUtilidad)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("AnyDesk")
                .descripcionAplicativo("Herramienta de escritorio remoto para asistencia técnica")
                .urlAplicativo("https://anydesk.com")
                .versionActual("8.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoUtilidad)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("VLC Media Player")
                .descripcionAplicativo("Reproductor multimedia para contenido educativo")
                .urlAplicativo("https://www.videolan.org")
                .versionActual("3.0.20")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoUtilidad)
                .build());

        // ==================== DESARROLLO ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Visual Studio Code")
                .descripcionAplicativo("Editor de código multiplataforma para desarrollo web y backend")
                .urlAplicativo("https://code.visualstudio.com")
                .versionActual("1.85")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("IntelliJ IDEA")
                .descripcionAplicativo("IDE profesional para desarrollo Java y Spring Boot")
                .urlAplicativo("https://www.jetbrains.com/idea")
                .versionActual("2023.3")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Eclipse IDE")
                .descripcionAplicativo("Entorno de desarrollo integrado para Java")
                .urlAplicativo("https://www.eclipse.org")
                .versionActual("2023-12")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Visual Studio 2022")
                .descripcionAplicativo("IDE de Microsoft para desarrollo .NET y C++")
                .urlAplicativo("https://visualstudio.microsoft.com")
                .versionActual("17.8")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Git")
                .descripcionAplicativo("Sistema de control de versiones distribuido")
                .urlAplicativo("https://git-scm.com")
                .versionActual("2.43")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Node.js")
                .descripcionAplicativo("Entorno de ejecución para JavaScript del lado del servidor")
                .urlAplicativo("https://nodejs.org")
                .versionActual("20.10 LTS")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Python")
                .descripcionAplicativo("Lenguaje de programación para desarrollo y análisis de datos")
                .urlAplicativo("https://www.python.org")
                .versionActual("3.12")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Docker Desktop")
                .descripcionAplicativo("Plataforma de contenedores para desarrollo y despliegue")
                .urlAplicativo("https://www.docker.com")
                .versionActual("4.26")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Postman")
                .descripcionAplicativo("Herramienta para testing de APIs REST")
                .urlAplicativo("https://www.postman.com")
                .versionActual("10.20")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoDesarrollo)
                .build());

        // ==================== VIRTUALIZACIÓN ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("VMware vSphere")
                .descripcionAplicativo("Plataforma de virtualización empresarial para datacenter")
                .urlAplicativo("https://www.vmware.com/products/vsphere")
                .versionActual("8.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoVirtualizacion)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("VMware ESXi")
                .descripcionAplicativo("Hipervisor bare-metal para hosts de virtualización")
                .urlAplicativo("https://www.vmware.com/products/esxi-and-esx")
                .versionActual("8.0 U1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoVirtualizacion)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Hyper-V")
                .descripcionAplicativo("Hipervisor de Microsoft integrado en Windows Server")
                .urlAplicativo("https://docs.microsoft.com/virtualization")
                .versionActual("2022")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoVirtualizacion)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("VirtualBox")
                .descripcionAplicativo("Software de virtualización de código abierto para laboratorios")
                .urlAplicativo("https://www.virtualbox.org")
                .versionActual("7.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoVirtualizacion)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Proxmox VE")
                .descripcionAplicativo("Plataforma de virtualización open source con KVM")
                .urlAplicativo("https://www.proxmox.com")
                .versionActual("8.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoVirtualizacion)
                .build());

        // ==================== MIDDLEWARE ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Apache Tomcat")
                .descripcionAplicativo("Servidor de aplicaciones Java para sistemas backend")
                .urlAplicativo("https://tomcat.apache.org")
                .versionActual("10.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoMiddleware)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Apache HTTP Server")
                .descripcionAplicativo("Servidor web para hosting de aplicaciones PHP y sitios estáticos")
                .urlAplicativo("https://httpd.apache.org")
                .versionActual("2.4.58")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoMiddleware)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Nginx")
                .descripcionAplicativo("Servidor web y proxy reverso de alto rendimiento")
                .urlAplicativo("https://nginx.org")
                .versionActual("1.25")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoMiddleware)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("IIS")
                .descripcionAplicativo("Internet Information Services de Microsoft para aplicaciones .NET")
                .urlAplicativo("https://www.iis.net")
                .versionActual("10.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoMiddleware)
                .build());

        // ==================== SISTEMAS ACADÉMICOS UNASAM ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("SIGA UNASAM")
                .descripcionAplicativo("Sistema Integral de Gestión Académica para matrícula, notas, registro estudiantil y gestión curricular")
                .urlAplicativo("https://siga.unasam.edu.pe")
                .versionActual("3.5.2")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Aula Virtual UNASAM")
                .descripcionAplicativo("Plataforma Moodle de educación virtual para cursos online y recursos educativos")
                .urlAplicativo("https://aulavirtual.unasam.edu.pe")
                .versionActual("4.1.7")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Portal de Admisión")
                .descripcionAplicativo("Sistema web para inscripción, pagos y resultados de procesos de admisión")
                .urlAplicativo("https://admision.unasam.edu.pe")
                .versionActual("2.8.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Biblioteca")
                .descripcionAplicativo("Gestión del catálogo bibliográfico, préstamos y control de usuarios de biblioteca")
                .urlAplicativo("https://biblioteca.unasam.edu.pe")
                .versionActual("1.9.3")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Grados y Títulos")
                .descripcionAplicativo("Gestión de trámites de bachillerato, títulos profesionales y certificados")
                .urlAplicativo("https://gradostitulos.unasam.edu.pe")
                .versionActual("1.5.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Encuestas Estudiantiles")
                .descripcionAplicativo("Evaluación docente y encuestas de satisfacción estudiantil")
                .urlAplicativo("https://encuestas.unasam.edu.pe")
                .versionActual("2.1.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Repositorio Institucional")
                .descripcionAplicativo("Repositorio digital de tesis, investigaciones y producción académica")
                .urlAplicativo("https://repositorio.unasam.edu.pe")
                .versionActual("3.2.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoAcademico)
                .build());

        // ==================== SISTEMAS ADMINISTRATIVOS/ERP ====================

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("SIAF Universidad")
                .descripcionAplicativo("Sistema Integrado de Administración Financiera para gestión presupuestal y contable")
                .urlAplicativo("https://siaf.unasam.edu.pe")
                .versionActual("3.2.1")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Recursos Humanos")
                .descripcionAplicativo("Gestión de personal, asistencia, planillas y evaluación de desempeño")
                .urlAplicativo("https://rrhh.unasam.edu.pe")
                .versionActual("2.5.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Trámite Documentario")
                .descripcionAplicativo("Gestión de trámites administrativos y documentales")
                .urlAplicativo("https://tramite.unasam.edu.pe")
                .versionActual("1.3.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());
        
        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Logística")
                .descripcionAplicativo("Gestión de compras, almacén y distribución de bienes")
                .urlAplicativo("https://logistica.unasam.edu.pe")
                .versionActual("1.4.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());

        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Mesa de Partes")
                .descripcionAplicativo("Recepción y seguimiento de documentos internos y externos")
                .urlAplicativo("https://mesapartes.unasam.edu.pe")
                .versionActual("1.2.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());
        
        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Gestión de Proyectos")
                .descripcionAplicativo("Planificación, seguimiento y control de proyectos")
                .urlAplicativo("https://proyectos.unasam.edu.pe")
                .versionActual("2.1.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());
        
        aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Gestión de Inventarios")
                .descripcionAplicativo("Control y seguimiento de activos y recursos")
                .urlAplicativo("https://inventarios.unasam.edu.pe")
                .versionActual("1.2.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());

         aplicativos.add(Aplicativo.builder()
                .nombreAplicativo("Sistema de Gestión de Calendarios")
                .descripcionAplicativo("Planificación y gestión de eventos y calendarios")
                .urlAplicativo("https://calendarios.unasam.edu.pe")
                .versionActual("1.0.0")
                .estadoAplicativo(EstadoAplicativo.ACTIVO)
                .tipoAplicativo(tipoERP)
                .build());

        aplicativoRepository.saveAll(aplicativos);
    }
}
