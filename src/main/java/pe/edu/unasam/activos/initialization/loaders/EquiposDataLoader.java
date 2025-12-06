package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;
import pe.edu.unasam.activos.common.enums.EstadoEspecificacion;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.activos.domain.AsignacionActivo;
import pe.edu.unasam.activos.modules.activos.repository.AsignacionActivoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import pe.edu.unasam.activos.common.enums.EstadoAsignacion;
import pe.edu.unasam.activos.modules.activos.domain.Activo;

import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.InstalacionAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.InstalacionAplicativoRepository;
import pe.edu.unasam.activos.modules.equipos.domain.*;
import pe.edu.unasam.activos.modules.equipos.repository.*;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Origen;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@Order(34)
@RequiredArgsConstructor
@Slf4j
public class EquiposDataLoader extends AbstractDataLoader {

        private final EquipoRepository equipoRepository;
        private final ActivoRepository activoRepository;
        private final AsignacionActivoRepository asignacionActivoRepository;
        private final CategoriaEquipoRepository categoriaEquipoRepository;
        private final ModeloRepository modeloRepository;
        private final ComponenteRepository componenteRepository;
        private final EquipoEspecificacionRepository equipoEspecificacionRepository;
        private final InstalacionAplicativoRepository instalacionAplicativoRepository;
        private final LicenciaRepository licenciaRepository;
        private final ProveedorRepository proveedorRepository;
        private final OrigenRepository origenRepository;
        private final OficinaRepository oficinaRepository;

        @Override
        protected String getLoaderName() {
                return "Equipos y Activos UNASAM";
        }

        @Override
        protected boolean shouldLoad() {
                long count = equipoRepository.count();
                return count == 0;
        }

        @Override
        @Transactional
        protected void loadData() {

                crearComputadorasEscritorioAdministrativas();
                crearComputadorasLaboratorios();
                crearLaptopsDocentes();
                crearLaptopsAdministrativos();
                crearServidores();
                crearImpresorasOficinas();
                crearImpresorasLaboratorios();
                crearEquiposRed();
                crearProyectores();
                crearMonitores();
                crearUPS();
                crearCamarasSeguridad();
                crearEquiposLegacy();
        }

        // ==================== COMPUTADORAS DE ESCRITORIO - OFICINAS ADMINISTRATIVAS
        // ====================
        private void crearComputadorasEscritorioAdministrativas() {

                // Rectorado - 3 equipos Dell de alta gama (2023)
                for (int i = 1; i <= 3; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PC-RECT-" + String.format("%03d", i),
                                        "SN-DELL-OPT-9090-2023-" + String.format("%04d", 1000 + i),
                                        "Computadora Dell OptiPlex 9090 - Oficina de Rectorado",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Dell",
                                        "OptiPlex 7090",
                                        new BigDecimal("4200.00"),
                                        LocalDate.of(2023, 4, 10),
                                        "Dell Perú",
                                        "Licitación/Adjudicación",
                                        "Oficina de Rectorado");

                        agregarComponente(equipo, "Intel Core i7-12700", "Procesador 12 núcleos");
                        agregarComponente(equipo, "Memoria RAM DDR4 32GB 3200MHz", "32GB Dual Channel");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 4.0", "Almacenamiento principal");
                        agregarComponente(equipo, "HDD 1TB 7200RPM", "Almacenamiento secundario");
                        agregarComponente(equipo, "Intel UHD Graphics 770", "Gráficos integrados");
                        agregarComponente(equipo, "Windows 11 Pro", "Sistema operativo OEM");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");
                        agregarComponente(equipo, "WiFi 6 (802.11ax)", "WiFi integrado");
                        agregarComponente(equipo, "Bluetooth 5.2", "Bluetooth");
                        agregarComponente(equipo, "Fuente de Poder 450W 80+ Bronze", "Fuente");
                        agregarComponente(equipo, "Puerto USB 3.2 Gen 2", "6 puertos USB");
                        agregarComponente(equipo, "Puerto HDMI 2.0", "Salida video");
                        agregarComponente(equipo, "Puerto DisplayPort 1.4", "Salida video");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "Adobe Acrobat Pro");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                        instalarAplicativo(equipo, "TeamViewer");
                        instalarAplicativo(equipo, "Sistema de Trámite Documentario");
                }

                // Dirección General de Administración - 5 equipos HP (2022)
                for (int i = 1; i <= 5; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PC-ADMIN-" + String.format("%03d", i),
                                        "SN-HP-PD400-2022-" + String.format("%04d", 2000 + i),
                                        "Computadora HP ProDesk 400 G7 - Dirección de Administración",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "HP",
                                        "ProDesk 400 G7",
                                        new BigDecimal("3200.00"),
                                        LocalDate.of(2022, 8, 15),
                                        "HP Perú",
                                        "Compra",
                                        "Dirección General de Administración");

                        agregarComponente(equipo, "Intel Core i5-10400", "Procesador 6 núcleos");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 2666MHz", "16GB");
                        agregarComponente(equipo, "SSD SATA 256GB", "Almacenamiento SSD");
                        agregarComponente(equipo, "HDD 1TB 7200RPM", "Almacenamiento HDD");
                        agregarComponente(equipo, "Intel UHD Graphics 630", "Gráficos integrados");
                        agregarComponente(equipo, "Windows 10 Pro", "Sistema operativo OEM");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");
                        agregarComponente(equipo, "Fuente de Poder 350W", "Fuente");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "Adobe Acrobat Reader");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                        instalarAplicativo(equipo, "SIAF Universidad");
                        instalarAplicativo(equipo, "Sistema de Logística");
                }

                // Oficina de Recursos Humanos - 4 equipos Lenovo (2023)
                for (int i = 1; i <= 4; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PC-RRHH-" + String.format("%03d", i),
                                        "SN-LEN-TC-M90T-2023-" + String.format("%04d", 3000 + i),
                                        "Computadora Lenovo ThinkCentre M90t - Recursos Humanos",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Lenovo",
                                        "ThinkCentre M90t",
                                        new BigDecimal("3500.00"),
                                        LocalDate.of(2023, 2, 20),
                                        "Lenovo Perú",
                                        "Compra",
                                        "Dirección de Recursos Humanos");

                        agregarComponente(equipo, "Intel Core i5-13400", "Procesador 10 núcleos");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 3200MHz", "16GB");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 3.0", "512GB NVMe");
                        agregarComponente(equipo, "Intel UHD Graphics 730", "Gráficos");
                        agregarComponente(equipo, "Windows 11 Pro", "SO OEM");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");
                        agregarComponente(equipo, "WiFi 6 (802.11ax)", "WiFi");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                        instalarAplicativo(equipo, "Sistema de Recursos Humanos");
                }

                // Secretaría General - 3 equipos Dell (2021)
                for (int i = 1; i <= 3; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PC-SECGEN-" + String.format("%03d", i),
                                        "SN-DELL-OPT-3080-2021-" + String.format("%04d", 4000 + i),
                                        "Computadora Dell OptiPlex 3080 - Secretaría General",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Dell",
                                        "OptiPlex 7090",
                                        new BigDecimal("2800.00"),
                                        LocalDate.of(2021, 10, 5),
                                        "Dell Perú",
                                        "Compra",
                                        "Secretaría General");

                        agregarComponente(equipo, "Intel Core i5-10400", "Procesador");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 2666MHz", "8GB");
                        agregarComponente(equipo, "SSD SATA 256GB", "256GB SSD");
                        agregarComponente(equipo, "Intel UHD Graphics 630", "Gráficos");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 2021");
                        instalarAplicativo(equipo, "Mozilla Firefox");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                        instalarAplicativo(equipo, "Sistema de Mesa de Partes");
                }
        }

        // ==================== COMPUTADORAS DE LABORATORIOS ====================
        private void crearComputadorasLaboratorios() {

                // Laboratorio de Cómputo 1 - Facultad de Ingeniería de Sistemas - 30 equipos HP
                // (2022)
                for (int i = 1; i <= 30; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LAB-FIIS-L1-" + String.format("%03d", i),
                                        "SN-HP-PD600-2022-" + String.format("%04d", 5000 + i),
                                        "PC HP ProDesk 600 - Lab Cómputo 1 FIIS",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "HP",
                                        "ProDesk 400 G7",
                                        new BigDecimal("2900.00"),
                                        LocalDate.of(2022, 3, 15),
                                        "HP Perú",
                                        "Licitación/Adjudicación",
                                        "Oficina General de Tecnologías de la Información, Sistemas y Estadística");

                        agregarComponente(equipo, "Intel Core i5-10400", "Procesador");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 2666MHz", "16GB");
                        agregarComponente(equipo, "SSD SATA 256GB", "256GB");
                        agregarComponente(equipo, "HDD 1TB 7200RPM", "1TB HDD");
                        agregarComponente(equipo, "Intel UHD Graphics 630", "Gráficos");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "Visual Studio Code");
                        instalarAplicativo(equipo, "IntelliJ IDEA");
                        instalarAplicativo(equipo, "Eclipse IDE");
                        instalarAplicativo(equipo, "Git");
                        instalarAplicativo(equipo, "Node.js");
                        instalarAplicativo(equipo, "Python");
                        instalarAplicativo(equipo, "PostgreSQL");
                        instalarAplicativo(equipo, "Docker Desktop");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }

                // Laboratorio de Cómputo 2 - Facultad de Ingeniería de Sistemas - 25 equipos
                // Lenovo (2023)
                for (int i = 1; i <= 25; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LAB-FIIS-L2-" + String.format("%03d", i),
                                        "SN-LEN-TC-M70Q-2023-" + String.format("%04d", 6000 + i),
                                        "PC Lenovo ThinkCentre M70q - Lab Cómputo 2 FIIS",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Lenovo",
                                        "ThinkCentre M90t",
                                        new BigDecimal("3100.00"),
                                        LocalDate.of(2023, 7, 20),
                                        "Lenovo Perú",
                                        "Licitación/Adjudicación",
                                        "Oficina General de Tecnologías de la Información, Sistemas y Estadística");

                        agregarComponente(equipo, "Intel Core i5-12400", "Procesador 12va Gen");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 3200MHz", "16GB");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 3.0", "512GB");
                        agregarComponente(equipo, "Intel UHD Graphics 730", "Gráficos");
                        agregarComponente(equipo, "Windows 11 Pro", "SO");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Visual Studio 2022");
                        instalarAplicativo(equipo, "Visual Studio Code");
                        instalarAplicativo(equipo, "Git");
                        instalarAplicativo(equipo, "Python");
                        instalarAplicativo(equipo, "MySQL");
                        instalarAplicativo(equipo, "Postman");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }

                // Laboratorio de Diseño Gráfico - Facultad de Ciencias Sociales - 15 equipos
                // Dell (2023)
                for (int i = 1; i <= 15; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LAB-FCSS-DIS-" + String.format("%03d", i),
                                        "SN-DELL-PREC-3660-2023-" + String.format("%04d", 7000 + i),
                                        "Workstation Dell Precision 3660 - Lab Diseño FCSS",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Dell",
                                        "Precision 3660",
                                        new BigDecimal("5800.00"),
                                        LocalDate.of(2023, 9, 10),
                                        "Dell Perú",
                                        "Adquisición por Proyecto",
                                        "Oficina General de Tecnologías de la Información, Sistemas y Estadística");

                        agregarComponente(equipo, "Intel Core i7-12700", "Procesador 12 núcleos");
                        agregarComponente(equipo, "Memoria RAM DDR4 32GB 3200MHz", "32GB");
                        agregarComponente(equipo, "SSD NVMe 1TB PCIe 4.0", "1TB NVMe");
                        agregarComponente(equipo, "NVIDIA GeForce RTX 3060", "GPU 12GB GDDR6");
                        agregarComponente(equipo, "Windows 11 Pro for Workstations", "SO Workstation");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");
                        agregarComponente(equipo, "Fuente de Poder 650W 80+ Bronze", "650W");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Adobe Acrobat Pro");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }

                // Laboratorio General - Centro de Cómputo - 20 equipos HP (2020)
                for (int i = 1; i <= 20; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LAB-CC-GEN-" + String.format("%03d", i),
                                        "SN-HP-PD400-2020-" + String.format("%04d", 8000 + i),
                                        "PC HP ProDesk 400 G6 - Lab General Centro Cómputo",
                                        EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "HP",
                                        "ProDesk 400 G7",
                                        new BigDecimal("2500.00"),
                                        LocalDate.of(2020, 11, 5),
                                        "HP Perú",
                                        "Licitación/Adjudicación",
                                        "Oficina General de Tecnologías de la Información, Sistemas y Estadística");

                        agregarComponente(equipo, "Intel Core i3-10100", "Procesador 4 núcleos");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 2666MHz", "8GB");
                        agregarComponente(equipo, "HDD 1TB 7200RPM", "1TB");
                        agregarComponente(equipo, "Intel UHD Graphics 630", "Gráficos");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "LibreOffice");
                        instalarAplicativo(equipo, "Mozilla Firefox");
                        instalarAplicativo(equipo, "VLC Media Player");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }
        }

        // ==================== LAPTOPS DOCENTES ====================
        private void crearLaptopsDocentes() {
                log.info("Creando laptops para personal docente...");

                // Laptops HP EliteBook para docentes tiempo completo - 15 unidades (2023)
                for (int i = 1; i <= 15; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-DOC-TC-" + String.format("%03d", i),
                                        "SN-HP-EB840-2023-" + String.format("%04d", 9000 + i),
                                        "Laptop HP EliteBook 840 G8 - Docente Tiempo Completo",
                                        EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "HP",
                                        "EliteBook 840 G8",
                                        new BigDecimal("4500.00"),
                                        LocalDate.of(2023, 5, 10),
                                        "HP Perú",
                                        "Compra",
                                        "Vicerrectorado Académico");

                        agregarComponente(equipo, "Intel Core i7-1185G7", "Procesador 11va Gen Laptop");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 3200MHz", "16GB");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 3.0", "512GB");
                        agregarComponente(equipo, "Intel Iris Xe Graphics", "Gráficos integrados");
                        agregarComponente(equipo, "Pantalla 14\" Full HD IPS", "1920x1080 IPS");
                        agregarComponente(equipo, "Windows 11 Pro", "SO OEM");
                        agregarComponente(equipo, "WiFi 6 (802.11ax)", "WiFi");
                        agregarComponente(equipo, "Bluetooth 5.2", "Bluetooth");
                        agregarComponente(equipo, "Batería 56Wh Li-ion", "Batería");
                        agregarComponente(equipo, "Cargador 65W", "Cargador original");
                        agregarComponente(equipo, "Webcam Full HD 1080p", "Webcam con mic");
                        agregarComponente(equipo, "Lector de Huella Digital", "Biométrico");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "Adobe Acrobat Reader");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                        instalarAplicativo(equipo, "Aula Virtual UNASAM");
                }

                // Laptops Lenovo ThinkPad para docentes - 20 unidades (2022)
                for (int i = 1; i <= 20; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-DOC-" + String.format("%03d", i),
                                        "SN-LEN-TP-T14-2022-" + String.format("%04d", 10000 + i),
                                        "Laptop Lenovo ThinkPad T14 Gen 3 - Docente",
                                        EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "Lenovo",
                                        "ThinkPad T14 Gen 3",
                                        new BigDecimal("3800.00"),
                                        LocalDate.of(2022, 9, 15),
                                        "Lenovo Perú",
                                        "Compra",
                                        "Vicerrectorado Académico");

                        agregarComponente(equipo, "AMD Ryzen 5 5600H", "Procesador AMD Laptop");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 3200MHz", "16GB");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 3.0", "512GB");
                        agregarComponente(equipo, "AMD Radeon Graphics (Ryzen 5000G)", "Gráficos integrados");
                        agregarComponente(equipo, "Pantalla 14\" Full HD IPS", "1920x1080");
                        agregarComponente(equipo, "Windows 11 Pro", "SO");
                        agregarComponente(equipo, "WiFi 6 (802.11ax)", "WiFi");
                        agregarComponente(equipo, "Bluetooth 5.1", "Bluetooth");
                        agregarComponente(equipo, "Batería 52Wh Li-ion", "Batería");
                        agregarComponente(equipo, "Cargador 65W", "Cargador");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Mozilla Firefox");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }

                // Laptops Dell Vostro para auxiliares de laboratorio - 10 unidades (2021)
                for (int i = 1; i <= 10; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-AUX-LAB-" + String.format("%03d", i),
                                        "SN-DELL-VOST-3510-2021-" + String.format("%04d", 11000 + i),
                                        "Laptop Dell Vostro 3510 - Auxiliar Laboratorio",
                                        EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "Dell",
                                        "Vostro 3510",
                                        new BigDecimal("2400.00"),
                                        LocalDate.of(2021, 6, 20),
                                        "Dell Perú",
                                        "Compra",
                                        "Oficina General de Tecnologías de la Información, Sistemas y Estadística");

                        agregarComponente(equipo, "Intel Core i5-1135G7", "Procesador 11va Gen");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 3200MHz", "8GB");
                        agregarComponente(equipo, "SSD NVMe 256GB PCIe 3.0", "256GB");
                        agregarComponente(equipo, "Intel Iris Xe Graphics", "Gráficos");
                        agregarComponente(equipo, "Pantalla 15.6\" Full HD IPS", "1920x1080");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");
                        agregarComponente(equipo, "WiFi 5 (802.11ac)", "WiFi");
                        agregarComponente(equipo, "Batería 42Wh Li-ion", "Batería");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "LibreOffice");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }
        }

        // ==================== LAPTOPS ADMINISTRATIVOS ====================
        private void crearLaptopsAdministrativos() {
                log.info("Creando laptops para personal administrativo...");

                // Laptops HP ProBook para directores - 8 unidades (2023)
                for (int i = 1; i <= 8; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-DIR-" + String.format("%03d", i),
                                        "SN-HP-PB450-2023-" + String.format("%04d", 12000 + i),
                                        "Laptop HP ProBook 450 G9 - Director",
                                        EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "HP",
                                        "ProBook 450 G9",
                                        new BigDecimal("3200.00"),
                                        LocalDate.of(2023, 3, 5),
                                        "HP Perú",
                                        "Compra",
                                        "Dirección General de Administración");

                        agregarComponente(equipo, "Intel Core i5-1235U", "Procesador 12va Gen");
                        agregarComponente(equipo, "Memoria RAM DDR4 16GB 3200MHz", "16GB");
                        agregarComponente(equipo, "SSD NVMe 512GB PCIe 3.0", "512GB");
                        agregarComponente(equipo, "Intel Iris Xe Graphics", "Gráficos");
                        agregarComponente(equipo, "Pantalla 15.6\" Full HD IPS", "1920x1080");
                        agregarComponente(equipo, "Windows 11 Pro", "SO");
                        agregarComponente(equipo, "WiFi 6 (802.11ax)", "WiFi");
                        agregarComponente(equipo, "Batería 45Wh Li-ion", "Batería");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 365");
                        instalarAplicativo(equipo, "Google Chrome");
                        instalarAplicativo(equipo, "Adobe Acrobat Pro");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }

                // Laptops Lenovo IdeaPad para asistentes - 12 unidades (2022)
                for (int i = 1; i <= 12; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-ASIST-" + String.format("%03d", i),
                                        "SN-LEN-IP3-2022-" + String.format("%04d", 13000 + i),
                                        "Laptop Lenovo IdeaPad 3 - Asistente Administrativo",
                                        EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "Lenovo",
                                        "IdeaPad 3",
                                        new BigDecimal("2000.00"),
                                        LocalDate.of(2022, 7, 18),
                                        "Lenovo Perú",
                                        "Compra",
                                        "Dirección General de Administración");

                        agregarComponente(equipo, "AMD Ryzen 5 5500U", "Procesador AMD");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 3200MHz", "8GB");
                        agregarComponente(equipo, "SSD NVMe 256GB PCIe 3.0", "256GB");
                        agregarComponente(equipo, "AMD Radeon Graphics (Ryzen 5000G)", "Gráficos");
                        agregarComponente(equipo, "Pantalla 15.6\" Full HD IPS", "1920x1080");
                        agregarComponente(equipo, "Windows 11 Pro", "SO");
                        agregarComponente(equipo, "WiFi 5 (802.11ac)", "WiFi");

                        instalarAplicativo(equipo, "Windows 11 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 2021");
                        instalarAplicativo(equipo, "Mozilla Firefox");
                        instalarAplicativo(equipo, "ESET Endpoint Security");
                }
        }

        // ==================== SERVIDORES ====================
        private void crearServidores() {
                log.info("Creando servidores para datacenter UNASAM...");

                // Servidor Principal Base de Datos - Dell PowerEdge R750 (2023)
                Equipo srvDB1 = crearEquipoBase(
                                "SRV-DB-PROD-001",
                                "SN-DELL-PE-R750-2023-DB001",
                                "Servidor Dell PowerEdge R750 - Base de Datos Principal SIGA/ERP",
                                EstadoEquipo.OPERATIVO,
                                "Servidor",
                                "Dell",
                                "PowerEdge R750",
                                new BigDecimal("28500.00"),
                                LocalDate.of(2023, 1, 15),
                                "Dell Perú",
                                "Licitación/Adjudicación");
                agregarComponente(srvDB1, "Intel Xeon Gold 6338", "Procesador Xeon 32 núcleos");
                agregarComponente(srvDB1, "Memoria RAM DDR4 ECC 128GB 3200MHz", "128GB ECC");
                agregarComponente(srvDB1, "SSD NVMe 2TB PCIe 4.0", "2TB NVMe para SO y logs");
                agregarComponente(srvDB1, "HDD 8TB 7200RPM", "8TB RAID para datos");
                agregarComponente(srvDB1, "HDD 8TB 7200RPM", "8TB RAID para datos");
                agregarComponente(srvDB1, "HDD 8TB 7200RPM", "8TB RAID para datos");
                agregarComponente(srvDB1, "HDD 8TB 7200RPM", "8TB RAID para datos");
                agregarComponente(srvDB1, "Ethernet 10 Gigabit", "10Gb NIC Dual Port");
                agregarComponente(srvDB1, "Fuente de Poder 1200W 80+ Platinum", "1200W Redundante");
                agregarComponente(srvDB1, "Windows Server 2022 Datacenter", "SO Servidor");
                agregarComponente(srvDB1, "Chasis Servidor 2U", "Rack 2U");
                instalarAplicativo(srvDB1, "Windows Server 2022");
                instalarAplicativo(srvDB1, "SQL Server 2022");
                instalarAplicativo(srvDB1, "ESET Endpoint Security");

                // Servidor Aplicaciones Web - HP ProLiant DL380 Gen10 (2022)
                Equipo srvWeb1 = crearEquipoBase(
                                "SRV-WEB-PROD-001",
                                "SN-HP-DL380-2022-WEB001",
                                "Servidor HP ProLiant DL380 Gen10 - Aplicaciones Web SIGA/Moodle",
                                EstadoEquipo.OPERATIVO,
                                "Servidor",
                                "HP",
                                "ProLiant DL380 Gen10",
                                new BigDecimal("22000.00"),
                                LocalDate.of(2022, 6, 10),
                                "HP Perú",
                                "Licitación/Adjudicación");
                agregarComponente(srvWeb1, "Intel Xeon Silver 4316", "Procesador Xeon 20 núcleos");
                agregarComponente(srvWeb1, "Memoria RAM DDR4 ECC 64GB 2666MHz", "64GB ECC");
                agregarComponente(srvWeb1, "SSD NVMe 1TB PCIe 4.0", "1TB NVMe");
                agregarComponente(srvWeb1, "HDD 4TB 7200RPM", "4TB HDD");
                agregarComponente(srvWeb1, "Ethernet 10 Gigabit", "10Gb NIC");
                agregarComponente(srvWeb1, "Fuente de Poder 850W 80+ Gold", "850W");
                agregarComponente(srvWeb1, "Ubuntu Server", "Ubuntu 22.04 LTS Server");
                agregarComponente(srvWeb1, "Chasis Servidor 2U", "Rack 2U");
                instalarAplicativo(srvWeb1, "Ubuntu Server");
                instalarAplicativo(srvWeb1, "Apache Tomcat");
                instalarAplicativo(srvWeb1, "Nginx");
                instalarAplicativo(srvWeb1, "PostgreSQL");
                instalarAplicativo(srvWeb1, "ESET Endpoint Security");

                // Servidor Virtualización - Lenovo ThinkSystem SR650 (2023)
                Equipo srvVirt1 = crearEquipoBase(
                                "SRV-VIRT-001",
                                "SN-LEN-SR650-2023-VIRT001",
                                "Servidor Lenovo SR650 - Host Virtualización VMware",
                                EstadoEquipo.OPERATIVO,
                                "Servidor",
                                "Lenovo",
                                "ThinkSystem SR650",
                                new BigDecimal("32000.00"),
                                LocalDate.of(2023, 8, 20),
                                "Lenovo Perú",
                                "Adquisición por Proyecto");
                agregarComponente(srvVirt1, "AMD EPYC 7543", "Procesador EPYC 32 núcleos");
                agregarComponente(srvVirt1, "Memoria RAM DDR4 ECC 256GB 3200MHz", "256GB ECC");
                agregarComponente(srvVirt1, "SSD NVMe 2TB PCIe 4.0", "2TB NVMe");
                agregarComponente(srvVirt1, "SSD NVMe 2TB PCIe 4.0", "2TB NVMe adicional");
                agregarComponente(srvVirt1, "Ethernet 10 Gigabit", "10Gb NIC Dual");
                agregarComponente(srvVirt1, "Fuente de Poder 1600W 80+ Titanium", "1600W Redundante");
                agregarComponente(srvVirt1, "Chasis Servidor 2U", "Rack 2U");
                instalarAplicativo(srvVirt1, "VMware ESXi");
                instalarAplicativo(srvVirt1, "VMware vSphere");

                // Servidor Backup - Dell PowerEdge T440 (2021)
                Equipo srvBackup = crearEquipoBase(
                                "SRV-BACKUP-001",
                                "SN-DELL-T440-2021-BKP001",
                                "Servidor Dell T440 - Respaldos y Almacenamiento",
                                EstadoEquipo.OPERATIVO,
                                "Servidor",
                                "Dell",
                                "PowerEdge R750",
                                new BigDecimal("15000.00"),
                                LocalDate.of(2021, 11, 5),
                                "Dell Perú",
                                "Compra");
                agregarComponente(srvBackup, "Intel Xeon Silver 4210", "Procesador Xeon 10 núcleos");
                agregarComponente(srvBackup, "Memoria RAM DDR4 ECC 32GB 2666MHz", "32GB ECC");
                agregarComponente(srvBackup, "HDD 18TB 7200RPM", "18TB Enterprise");
                agregarComponente(srvBackup, "HDD 18TB 7200RPM", "18TB Enterprise");
                agregarComponente(srvBackup, "HDD 18TB 7200RPM", "18TB Enterprise");
                agregarComponente(srvBackup, "HDD 18TB 7200RPM", "18TB Enterprise");
                agregarComponente(srvBackup, "Ethernet Gigabit 10/100/1000", "Gigabit NIC");
                agregarComponente(srvBackup, "Fuente de Poder 750W 80+ Gold", "750W");
                agregarComponente(srvBackup, "Ubuntu Server", "Ubuntu 20.04 LTS");
                instalarAplicativo(srvBackup, "Ubuntu Server");

                // Servidor Correo - Supermicro (2020)
                Equipo srvMail = crearEquipoBase(
                                "SRV-MAIL-001",
                                "SN-SUPER-X12-2020-MAIL001",
                                "Servidor Supermicro - Correo Institucional",
                                EstadoEquipo.OPERATIVO,
                                "Servidor",
                                "Supermicro",
                                "OptiPlex 7090",
                                new BigDecimal("12000.00"),
                                LocalDate.of(2020, 9, 15),
                                "Intcomex Perú",
                                "Compra");
                agregarComponente(srvMail, "Intel Xeon Silver 4214", "Procesador Xeon");
                agregarComponente(srvMail, "Memoria RAM DDR4 ECC 32GB 2666MHz", "32GB ECC");
                agregarComponente(srvMail, "SSD SATA 1TB", "1TB SSD");
                agregarComponente(srvMail, "HDD 4TB 7200RPM", "4TB HDD");
                agregarComponente(srvMail, "Ethernet Gigabit 10/100/1000", "Gigabit");
                agregarComponente(srvMail, "Windows Server 2019 Standard", "SO");
                instalarAplicativo(srvMail, "Windows Server 2022");
        }

        // ==================== IMPRESORAS OFICINAS ====================
        private void crearImpresorasOficinas() {
                log.info("Creando impresoras para oficinas administrativas...");

                // Impresoras HP LaserJet Pro para oficinas - 15 unidades (2022-2023)
                for (int i = 1; i <= 15; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "IMP-OFI-" + String.format("%03d", i),
                                        "SN-HP-LJ-M404-202" + (i % 2 + 2) + "-" + String.format("%04d", 14000 + i),
                                        "Impresora HP LaserJet Pro M404dn - Oficina Administrativa",
                                        EstadoEquipo.OPERATIVO,
                                        "Impresora",
                                        "HP",
                                        "LaserJet Pro M404dn",
                                        new BigDecimal("1200.00"),
                                        LocalDate.of(2022 + (i % 2), (i % 12) + 1, 10),
                                        "HP Perú",
                                        "Compra");

                        agregarComponente(equipo, "Impresora Láser Monocromática 40ppm", "40 ppm");
                        agregarComponente(equipo, "Impresión Duplex Automático", "Doble cara");
                        agregarComponente(equipo, "Impresión Ethernet", "Red Ethernet");
                        agregarComponente(equipo, "Resolución 1200x1200 dpi", "1200dpi");
                }

                // Multifuncionales HP LaserJet MFP - 8 unidades (2023)
                for (int i = 1; i <= 8; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "MFP-OFI-" + String.format("%03d", i),
                                        "SN-HP-MFP-M428-2023-" + String.format("%04d", 15000 + i),
                                        "Multifuncional HP LaserJet Pro MFP M428fdw - Oficina",
                                        EstadoEquipo.OPERATIVO,
                                        "Impresora",
                                        "HP",
                                        "LaserJet Pro MFP M428fdw",
                                        new BigDecimal("2100.00"),
                                        LocalDate.of(2023, 4, 15),
                                        "HP Perú",
                                        "Compra");

                        agregarComponente(equipo, "Multifuncional Láser Mono 40ppm", "Imp/Cop/Scan/Fax");
                        agregarComponente(equipo, "Impresión Duplex Automático", "Doble cara");
                        agregarComponente(equipo, "Impresión WiFi", "WiFi integrado");
                        agregarComponente(equipo, "Impresión Ethernet", "Ethernet");
                        agregarComponente(equipo, "Resolución 1200x1200 dpi", "Alta resolución");
                        agregarComponente(equipo, "Escáner con ADF", "Alimentador automático");
                }

                // Impresoras Canon Color - 5 unidades (2022)
                for (int i = 1; i <= 5; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "IMP-COL-" + String.format("%03d", i),
                                        "SN-CANON-IR-2425-2022-" + String.format("%04d", 16000 + i),
                                        "Fotocopiadora Canon imageRUNNER 2425 - Oficina Principal",
                                        EstadoEquipo.OPERATIVO,
                                        "Impresora",
                                        "Canon",
                                        "imageRUNNER 2425",
                                        new BigDecimal("3500.00"),
                                        LocalDate.of(2022, 10, 20),
                                        "Canon Perú",
                                        "Compra");

                        agregarComponente(equipo, "Multifuncional Láser Color 24ppm", "Color");
                        agregarComponente(equipo, "Impresión Duplex Automático", "Doble cara");
                        agregarComponente(equipo, "Impresión Ethernet", "Red");
                        agregarComponente(equipo, "Resolución 2400x600 dpi", "Alta calidad");
                }
        }

        // ==================== IMPRESORAS LABORATORIOS ====================
        private void crearImpresorasLaboratorios() {
                log.info("Creando impresoras para laboratorios...");

                // Impresoras Epson EcoTank - 10 unidades (2023)
                for (int i = 1; i <= 10; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "IMP-LAB-" + String.format("%03d", i),
                                        "SN-EPSON-ET-L3250-2023-" + String.format("%04d", 17000 + i),
                                        "Multifuncional Epson EcoTank L3250 - Laboratorio",
                                        EstadoEquipo.OPERATIVO,
                                        "Impresora",
                                        "Epson",
                                        "EcoTank L3250",
                                        new BigDecimal("850.00"),
                                        LocalDate.of(2023, 6, 10),
                                        "Epson Perú",
                                        "Compra");

                        agregarComponente(equipo, "Multifuncional Inyección Color", "Sistema continuo");
                        agregarComponente(equipo, "Impresora Inyección Tinta Epson EcoTank", "EcoTank");
                        agregarComponente(equipo, "Impresión WiFi", "WiFi");
                        agregarComponente(equipo, "Resolución 4800x1200 dpi", "Alta resolución");
                }
        }

        // ==================== EQUIPOS DE RED ====================
        private void crearEquiposRed() {
                log.info("Creando equipos de red...");

                // Switch Core Cisco Catalyst (2022)
                Equipo swCore = crearEquipoBase(
                                "SW-CORE-001",
                                "SN-CISCO-CAT-2960X-2022-001",
                                "Switch Core Cisco Catalyst 2960-X 48 puertos - Datacenter",
                                EstadoEquipo.OPERATIVO,
                                "Switch de Red",
                                "Cisco",
                                "Catalyst 2960-X",
                                new BigDecimal("8500.00"),
                                LocalDate.of(2022, 2, 15),
                                "Cisco Perú",
                                "Licitación/Adjudicación");
                agregarComponente(swCore, "Switch 48 Puertos Gigabit Administrable", "48 puertos managed");
                agregarComponente(swCore, "Switch 24 Puertos PoE+ 802.3at", "PoE+");
                agregarComponente(swCore, "Módulo SFP+ 10Gb SR", "Uplink 10Gb");

                // Switches de distribución TP-Link - 10 unidades (2023)
                for (int i = 1; i <= 10; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "SW-DIST-" + String.format("%03d", i),
                                        "SN-TPL-SG1024D-2023-" + String.format("%04d", 18000 + i),
                                        "Switch TP-Link 24 puertos - Piso " + ((i - 1) / 2 + 1),
                                        EstadoEquipo.OPERATIVO,
                                        "Switch de Red",
                                        "TP-Link",
                                        "TL-SG1024D",
                                        new BigDecimal("450.00"),
                                        LocalDate.of(2023, 5, 10),
                                        "TP-Link Perú",
                                        "Compra");

                        agregarComponente(equipo, "Switch 24 Puertos Gigabit", "24 puertos");
                }

                // Router Empresarial Cisco (2022)
                Equipo router = crearEquipoBase(
                                "RTR-WAN-001",
                                "SN-CISCO-ISR-4331-2022-001",
                                "Router Cisco ISR 4331 - Gateway Principal Internet",
                                EstadoEquipo.OPERATIVO,
                                "Router",
                                "Cisco",
                                "ISR 4331",
                                new BigDecimal("12000.00"),
                                LocalDate.of(2022, 1, 20),
                                "Cisco Perú",
                                "Licitación/Adjudicación");
                agregarComponente(router, "Router Empresarial Dual WAN", "Dual WAN");
                agregarComponente(router, "Router VPN Gigabit", "VPN");
                agregarComponente(router, "Ethernet Gigabit 10/100/1000", "Gigabit");

                // Access Points Ubiquiti UniFi - 25 unidades (2023)
                for (int i = 1; i <= 25; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "AP-" + String.format("%03d", i),
                                        "SN-UBNT-UAP-AC-PRO-2023-" + String.format("%04d", 19000 + i),
                                        "Access Point Ubiquiti UniFi AC Pro - Edificio " + ((i - 1) / 5 + 1),
                                        EstadoEquipo.OPERATIVO,
                                        "Punto de Acceso",
                                        "Ubiquiti",
                                        "UniFi AP AC Pro",
                                        new BigDecimal("380.00"),
                                        LocalDate.of(2023, 7, 15),
                                        "Ubiquiti Networks",
                                        "Compra");

                        agregarComponente(equipo, "Access Point WiFi 5 AC1750", "WiFi AC dual band");
                        agregarComponente(equipo, "Switch 8 Puertos PoE 802.3af", "Alimentado por PoE");
                }

                // Firewall Sophos (2023)
                Equipo firewall = crearEquipoBase(
                                "FW-001",
                                "SN-SOPHOS-XG-230-2023-001",
                                "Firewall Sophos XG 230 - Protección Perimetral",
                                EstadoEquipo.OPERATIVO,
                                "Router",
                                "Cisco",
                                "ISR 4331",
                                new BigDecimal("9500.00"),
                                LocalDate.of(2023, 4, 10),
                                "Cisco Perú",
                                "Compra");
                agregarComponente(firewall, "Firewall Next-Gen 2Gbps", "NGFW");
                instalarAplicativo(firewall, "Sophos Firewall");
        }

        // ==================== PROYECTORES ====================
        private void crearProyectores() {
                log.info("Creando proyectores...");

                // Proyectores Epson para aulas - 20 unidades (2022-2023)
                for (int i = 1; i <= 20; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PROY-AULA-" + String.format("%03d", i),
                                        "SN-EPSON-EBX41-202" + (i % 2 + 2) + "-" + String.format("%04d", 20000 + i),
                                        "Proyector Epson EB-X41 - Aula " + i,
                                        EstadoEquipo.OPERATIVO,
                                        "Proyector",
                                        "Epson",
                                        "EB-X41",
                                        new BigDecimal("1800.00"),
                                        LocalDate.of(2022 + (i % 2), (i % 12) + 1, 15),
                                        "Epson Perú",
                                        "Compra");

                        agregarComponente(equipo, "Puerto HDMI 2.0", "HDMI");
                        agregarComponente(equipo, "Puerto VGA", "VGA");
                        agregarComponente(equipo, "WiFi 5 (802.11ac)", "WiFi opcional");
                }

                // Proyectores BenQ para auditorios - 3 unidades (2023)
                for (int i = 1; i <= 3; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PROY-AUD-" + String.format("%03d", i),
                                        "SN-BENQ-MW550-2023-" + String.format("%04d", 21000 + i),
                                        "Proyector BenQ MW550 - Auditorio " + i,
                                        EstadoEquipo.OPERATIVO,
                                        "Proyector",
                                        "BenQ",
                                        "MW550",
                                        new BigDecimal("2500.00"),
                                        LocalDate.of(2023, 3, 20),
                                        "Intcomex Perú",
                                        "Compra");

                        agregarComponente(equipo, "Puerto HDMI 2.0", "HDMI");
                        agregarComponente(equipo, "Puerto DisplayPort 1.4", "DisplayPort");
                }
        }

        // ==================== MONITORES ====================
        private void crearMonitores() {
                log.info("Creando monitores...");

                // Monitores Dell 24" para oficinas - 40 unidades (2022-2023)
                for (int i = 1; i <= 40; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "MON-OFI-" + String.format("%03d", i),
                                        "SN-DELL-P2422H-202" + (i % 2 + 2) + "-" + String.format("%04d", 22000 + i),
                                        "Monitor Dell P2422H 24\" Full HD - Oficina",
                                        EstadoEquipo.OPERATIVO,
                                        "Monitor",
                                        "Dell",
                                        "P2422H",
                                        new BigDecimal("650.00"),
                                        LocalDate.of(2022 + (i % 2), (i % 12) + 1, 10),
                                        "Dell Perú",
                                        "Compra");

                        agregarComponente(equipo, "Monitor 24\" Full HD", "1920x1080 IPS");
                        agregarComponente(equipo, "Puerto HDMI 2.0", "HDMI");
                        agregarComponente(equipo, "Puerto DisplayPort 1.2", "DisplayPort");
                        agregarComponente(equipo, "Puerto VGA", "VGA");
                }

                // Monitores LG 27" para laboratorios - 30 unidades (2023)
                for (int i = 1; i <= 30; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "MON-LAB-" + String.format("%03d", i),
                                        "SN-LG-24MK430-2023-" + String.format("%04d", 23000 + i),
                                        "Monitor LG 24MK430H 24\" IPS - Laboratorio",
                                        EstadoEquipo.OPERATIVO,
                                        "Monitor",
                                        "LG",
                                        "24MK430H",
                                        new BigDecimal("550.00"),
                                        LocalDate.of(2023, 6, 15),
                                        "Tottus",
                                        "Compra");

                        agregarComponente(equipo, "Monitor 24\" Full HD", "1920x1080 IPS");
                        agregarComponente(equipo, "Puerto HDMI 2.0", "HDMI");
                }
        }

        // ==================== UPS ====================
        private void crearUPS() {
                log.info("Creando sistemas UPS...");

                // UPS APC Smart-UPS para servidores - 3 unidades (2022)
                for (int i = 1; i <= 3; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "UPS-SRV-" + String.format("%03d", i),
                                        "SN-APC-SMT1500-2022-" + String.format("%04d", 24000 + i),
                                        "UPS APC Smart-UPS 1500VA - Rack Servidores",
                                        EstadoEquipo.OPERATIVO,
                                        "UPS",
                                        "APC",
                                        "Smart-UPS 1500VA",
                                        new BigDecimal("2800.00"),
                                        LocalDate.of(2022, 1, 15),
                                        "APC",
                                        "Compra");

                        agregarComponente(equipo, "UPS 1500VA Interactivo", "1500VA");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Gestión remota");
                }

                // UPS APC Back-UPS para estaciones - 50 unidades (2022-2023)
                for (int i = 1; i <= 50; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "UPS-EST-" + String.format("%03d", i),
                                        "SN-APC-BX900-202" + (i % 2 + 2) + "-" + String.format("%04d", 25000 + i),
                                        "UPS APC Back-UPS 900VA - Estación de Trabajo",
                                        EstadoEquipo.OPERATIVO,
                                        "UPS",
                                        "APC",
                                        "Back-UPS Pro 900VA",
                                        new BigDecimal("450.00"),
                                        LocalDate.of(2022 + (i % 2), (i % 12) + 1, 10),
                                        "APC",
                                        "Compra");

                        agregarComponente(equipo, "UPS 1000VA Interactivo", "900VA");
                }
        }

        // ==================== CÁMARAS DE SEGURIDAD ====================
        private void crearCamarasSeguridad() {
                log.info("Creando cámaras de seguridad...");

                // Cámaras Hikvision IP - 30 unidades (2023)
                for (int i = 1; i <= 30; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "CAM-" + String.format("%03d", i),
                                        "SN-HIK-DS2CD2143-2023-" + String.format("%04d", 26000 + i),
                                        "Cámara IP Hikvision 4MP Domo - Campus",
                                        EstadoEquipo.OPERATIVO,
                                        "Cámara IP",
                                        "Hikvision",
                                        "DS-2CD2143G0-I",
                                        new BigDecimal("420.00"),
                                        LocalDate.of(2023, 8, 10),
                                        "Intcomex Perú",
                                        "Compra");

                        agregarComponente(equipo, "Switch 8 Puertos PoE 802.3af", "PoE");
                        agregarComponente(equipo, "Ethernet Gigabit 10/100/1000", "Red IP");
                }
        }

        // ==================== EQUIPOS LEGACY (ANTIGUOS) ====================
        private void crearEquiposLegacy() {
                log.info("Creando equipos legacy (antiguos pero funcionales)...");

                // Computadoras antiguas Dell - 15 unidades (2018-2019) - PARA BAJA
                for (int i = 1; i <= 15; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "PC-LEG-" + String.format("%03d", i),
                                        "SN-DELL-OPT-3060-2018-" + String.format("%04d", 27000 + i),
                                        "PC Dell OptiPlex 3060 - Equipo Legacy",
                                        i % 3 == 0 ? EstadoEquipo.EN_REVISION : EstadoEquipo.OPERATIVO,
                                        "Computadora de Escritorio",
                                        "Dell",
                                        "OptiPlex 7090",
                                        new BigDecimal("1800.00"),
                                        LocalDate.of(2018, (i % 12) + 1, 10),
                                        "Dell Perú",
                                        "Compra");

                        agregarComponente(equipo, "Intel Core i3-8100", "Procesador 8va Gen");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 2400MHz", "8GB");
                        agregarComponente(equipo, "HDD 500GB 7200RPM", "500GB");
                        agregarComponente(equipo, "Intel UHD Graphics 630", "Gráficos");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "LibreOffice");
                        instalarAplicativo(equipo, "Mozilla Firefox");
                }

                // Laptops antiguas HP - 10 unidades (2019) - MANTENIMIENTO
                for (int i = 1; i <= 10; i++) {
                        Equipo equipo = crearEquipoBase(
                                        "LT-LEG-" + String.format("%03d", i),
                                        "SN-HP-PB440-2019-" + String.format("%04d", 28000 + i),
                                        "Laptop HP ProBook 440 G6 - Legacy",
                                        i % 4 == 0 ? EstadoEquipo.MANTENIMIENTO : EstadoEquipo.OPERATIVO,
                                        "Laptop",
                                        "HP",
                                        "ProBook 450 G9",
                                        new BigDecimal("1600.00"),
                                        LocalDate.of(2019, (i % 12) + 1, 15),
                                        "HP Perú",
                                        "Compra");

                        agregarComponente(equipo, "Intel Core i5-8265U", "Procesador 8va Gen");
                        agregarComponente(equipo, "Memoria RAM DDR4 8GB 2400MHz", "8GB");
                        agregarComponente(equipo, "HDD 2.5\" 1TB 5400RPM", "1TB");
                        agregarComponente(equipo, "Pantalla 14\" Full HD IPS", "1920x1080");
                        agregarComponente(equipo, "Windows 10 Pro", "SO");

                        instalarAplicativo(equipo, "Windows 10 Pro");
                        instalarAplicativo(equipo, "Microsoft Office 2021");
                }

                // Impresoras antiguas - 8 unidades (2018) - VARIOS ESTADOS
                for (int i = 1; i <= 8; i++) {
                        EstadoEquipo estado = EstadoEquipo.OPERATIVO;
                        if (i % 3 == 0)
                                estado = EstadoEquipo.MANTENIMIENTO;
                        if (i % 5 == 0)
                                estado = EstadoEquipo.INOPERATIVO;

                        Equipo equipo = crearEquipoBase(
                                        "IMP-LEG-" + String.format("%03d", i),
                                        "SN-HP-LJ-P2035-2018-" + String.format("%04d", 29000 + i),
                                        "Impresora HP LaserJet P2035 - Legacy",
                                        estado,
                                        "Impresora",
                                        "HP",
                                        "LaserJet Pro M404dn",
                                        new BigDecimal("600.00"),
                                        LocalDate.of(2018, (i % 12) + 1, 10),
                                        "HP Perú",
                                        "Compra");

                        agregarComponente(equipo, "Impresora Láser Monocromática 30ppm", "30ppm");
                        agregarComponente(equipo, "Ethernet 100Mbps", "Red 100Mbps");
                }
        }

        // ==================== MÉTODOS AUXILIARES ====================

        private Equipo crearEquipoBase(String codigoEquipo, String numSerie, String detalle,
                        EstadoEquipo estado, String nombreCategoria, String nombreMarca,
                        String nombreModelo, BigDecimal precio, LocalDate fechaAdquisicion,
                        String nombreProveedor, String nombreOrigen) {
                return crearEquipoBase(codigoEquipo, numSerie, detalle, estado, nombreCategoria, nombreMarca,
                                nombreModelo, precio, fechaAdquisicion, nombreProveedor, nombreOrigen, null);
        }

        private Equipo crearEquipoBase(String codigoEquipo, String numSerie, String detalle,
                        EstadoEquipo estado, String nombreCategoria, String nombreMarca,
                        String nombreModelo, BigDecimal precio, LocalDate fechaAdquisicion,
                        String nombreProveedor, String nombreOrigen, String nombreOficina) {

                CategoriaEquipo categoria = categoriaEquipoRepository.findByCategoriaEquipo(nombreCategoria)
                                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + nombreCategoria));

                Modelo modelo = modeloRepository.findByNombreModelo(nombreModelo)
                                .orElseThrow(() -> new RuntimeException("Modelo no encontrado: " + nombreModelo));

                Proveedor proveedor = proveedorRepository.findByNombreProveedor(nombreProveedor)
                                .orElseThrow(() -> new RuntimeException("Proveedor no encontrado: " + nombreProveedor));

                Origen origen = origenRepository.findByNombreOrigen(nombreOrigen)
                                .orElseThrow(() -> new RuntimeException("Origen no encontrado: " + nombreOrigen));

                // Crear activo
                Activo activo = Activo.builder()
                                .fechaAdquisicion(fechaAdquisicion)
                                .precioActivo(precio)
                                .observaciones("Activo tecnológico UNASAM - " + detalle)
                                .proveedor(proveedor)
                                .origen(origen)
                                .build();
                activoRepository.save(activo);

                // Asignar a oficina si se proporciona
                if (nombreOficina != null && !nombreOficina.trim().isEmpty()) {
                        String oficinaSearch = nombreOficina.trim();
                        try {
                                Oficina oficina = oficinaRepository.findByNombreOficinaIgnoreCase(oficinaSearch)
                                                .orElseThrow(() -> new RuntimeException(
                                                                "Oficina no encontrada: " + oficinaSearch));

                                AsignacionActivo asignacion = AsignacionActivo.builder()
                                                .activo(activo)
                                                .oficina(oficina)
                                                .cantidadAsignacion(1)
                                                .fechaAsignacion(fechaAdquisicion) // Asumimos asignación al momento de
                                                                                   // adquisición para carga inicial
                                                .estadoAsignacion(EstadoAsignacion.ASIGNADO)
                                                .build();

                                asignacionActivoRepository.save(asignacion);
                        } catch (Exception e) {
                                log.warn("No se pudo asignar activo {} a oficina {}: {}", codigoEquipo, oficinaSearch,
                                                e.getMessage());
                        }
                }

                // Crear equipo
                Equipo equipo = Equipo.builder()
                                .codigoEquipo(codigoEquipo)
                                .numSerie(numSerie)
                                .detalleEquipo(detalle)
                                .estadoEquipo(estado)
                                .activo(activo)
                                .categoriaEquipo(categoria)
                                .modelo(modelo)
                                .build();

                return equipoRepository.save(equipo);
        }

        private void agregarComponente(Equipo equipo, String nombreComponente, String valor) {
                try {
                        Componente componente = componenteRepository.findByNombreComponente(nombreComponente)
                                        .orElseThrow(() -> new RuntimeException(
                                                        "Componente no encontrado: " + nombreComponente));

                        EquipoEspecificacion especificacion = EquipoEspecificacion.builder()
                                        .equipo(equipo)
                                        .componente(componente)
                                        .estadoEspecificacion(EstadoEspecificacion.ACTIVO)
                                        .build();

                        equipoEspecificacionRepository.save(especificacion);
                } catch (Exception e) {
                        log.warn("No se pudo agregar componente {} al equipo {}: {}",
                                        nombreComponente, equipo.getCodigoEquipo(), e.getMessage());
                }
        }

        private void instalarAplicativo(Equipo equipo, String nombreAplicativo) {
                try {
                        // Buscar licencia disponible para el aplicativo
                        Licencia licencia = licenciaRepository.findAllWithRelations().stream()
                                        .filter(l -> l.getAplicativo() != null && l.getAplicativo()
                                                        .getNombreAplicativo().equalsIgnoreCase(nombreAplicativo))
                                        .filter(l -> l.getCantidadDisponible() == null || l.getCantidadDisponible() > 0)
                                        .findFirst()
                                        .orElse(null);

                        if (licencia == null) {
                                log.warn("No se encontró licencia disponible para: {}", nombreAplicativo);
                                return;
                        }

                        String version = (licencia.getAplicativo() != null
                                        && licencia.getAplicativo().getVersionActual() != null)
                                                        ? licencia.getAplicativo().getVersionActual()
                                                        : "1.0";

                        InstalacionAplicativo instalacion = InstalacionAplicativo.builder()
                                        .equipo(equipo)
                                        .licencia(licencia)
                                        .versionInstalacion(version)
                                        .fechaInstalacion(equipo.getActivo().getFechaAdquisicion().plusDays(1))
                                        .estadoInstalacion(EstadoInstalacion.INSTALADO)
                                        .build();

                        instalacionAplicativoRepository.save(instalacion);

                        // Actualizar cantidad disponible si aplica
                        if (licencia.getCantidadDisponible() != null && licencia.getCantidadDisponible() > 0) {
                                licencia.setCantidadDisponible(licencia.getCantidadDisponible() - 1);
                                licenciaRepository.save(licencia);
                        }

                } catch (Exception e) {
                        log.error("ERROR CRÍTICO al instalar aplicativo {} en equipo {}: {}",
                                        nombreAplicativo, equipo.getCodigoEquipo(), e.getMessage(), e);
                }
        }
}