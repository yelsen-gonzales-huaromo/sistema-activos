package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaComponente;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ComponenteRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(26)
@RequiredArgsConstructor
public class ComponentesDataLoader extends AbstractDataLoader {

    private final ComponenteRepository componentesRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

    @Override
    protected String getLoaderName() {
        return "Componentes de Equipos y Servidores";
    }

    @Override
    protected boolean shouldLoad() {
        return componentesRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        List<Componente> componentes = new ArrayList<>();

        // Obtener categorías
        CategoriaComponente so = getCategoria("Sistema Operativo");
        CategoriaComponente proc = getCategoria("Procesador");
        CategoriaComponente ram = getCategoria("Memoria RAM");
        CategoriaComponente alm = getCategoria("Almacenamiento");
        CategoriaComponente tmadre = getCategoria("Tarjeta Madre");
        CategoriaComponente gpu = getCategoria("Tarjeta de Video");
        CategoriaComponente pantalla = getCategoria("Pantalla");
        CategoriaComponente con = getCategoria("Conectividad");
        CategoriaComponente bat = getCategoria("Batería");
        CategoriaComponente puertos = getCategoria("Puertos");
        CategoriaComponente imp = getCategoria("Impresión");
        CategoriaComponente red = getCategoria("Red");
        CategoriaComponente ene = getCategoria("Energía");
        CategoriaComponente audio = getCategoria("Audio");
        CategoriaComponente enfriamiento = getCategoria("Enfriamiento");
        CategoriaComponente case_gabinete = getCategoria("Case/Gabinete");
        CategoriaComponente seguridad = getCategoria("Seguridad");

        // ==================== SISTEMAS OPERATIVOS ====================
        // Windows 11
        componentes.add(crearComponente("Windows 11 Home", "Sistema operativo Windows 11 Home Edition", so));
        componentes.add(crearComponente("Windows 11 Pro", "Sistema operativo Windows 11 Professional", so));
        componentes.add(crearComponente("Windows 11 Pro for Workstations", "Sistema operativo Windows 11 Pro for Workstations", so));
        componentes.add(crearComponente("Windows 11 Enterprise", "Sistema operativo Windows 11 Enterprise Edition", so));
        componentes.add(crearComponente("Windows 11 Education", "Sistema operativo Windows 11 Education Edition", so));

        // Windows 10
        componentes.add(crearComponente("Windows 10 Home", "Sistema operativo Windows 10 Home Edition", so));
        componentes.add(crearComponente("Windows 10 Pro", "Sistema operativo Windows 10 Professional", so));
        componentes.add(crearComponente("Windows 10 Pro for Workstations", "Sistema operativo Windows 10 Pro for Workstations", so));
        componentes.add(crearComponente("Windows 10 Enterprise", "Sistema operativo Windows 10 Enterprise Edition", so));
        componentes.add(crearComponente("Windows 10 Education", "Sistema operativo Windows 10 Education Edition", so));
        componentes.add(crearComponente("Windows 10 IoT Enterprise", "Sistema operativo Windows 10 IoT Enterprise", so));

        // Windows Legacy
        componentes.add(crearComponente("Windows 8.1 Pro", "Sistema operativo Windows 8.1 Professional", so));
        componentes.add(crearComponente("Windows 8.1 Enterprise", "Sistema operativo Windows 8.1 Enterprise", so));
        componentes.add(crearComponente("Windows 7 Home Premium", "Sistema operativo Windows 7 Home Premium", so));
        componentes.add(crearComponente("Windows 7 Professional", "Sistema operativo Windows 7 Professional", so));
        componentes.add(crearComponente("Windows 7 Ultimate", "Sistema operativo Windows 7 Ultimate", so));

        // Windows Server
        componentes.add(crearComponente("Windows Server 2022 Standard", "Windows Server 2022 Standard Edition", so));
        componentes.add(crearComponente("Windows Server 2022 Datacenter", "Windows Server 2022 Datacenter Edition", so));
        componentes.add(crearComponente("Windows Server 2022 Essentials", "Windows Server 2022 Essentials", so));
        componentes.add(crearComponente("Windows Server 2019 Standard", "Windows Server 2019 Standard Edition", so));
        componentes.add(crearComponente("Windows Server 2019 Datacenter", "Windows Server 2019 Datacenter Edition", so));
        componentes.add(crearComponente("Windows Server 2019 Essentials", "Windows Server 2019 Essentials", so));
        componentes.add(crearComponente("Windows Server 2016 Standard", "Windows Server 2016 Standard Edition", so));
        componentes.add(crearComponente("Windows Server 2016 Datacenter", "Windows Server 2016 Datacenter Edition", so));
        componentes.add(crearComponente("Windows Server 2012 R2 Standard", "Windows Server 2012 R2 Standard", so));
        componentes.add(crearComponente("Windows Server 2012 R2 Datacenter", "Windows Server 2012 R2 Datacenter", so));

        // Ubuntu Desktop
        componentes.add(crearComponente("Ubuntu 24.04 LTS Desktop", "Ubuntu 24.04 LTS Noble Numbat Desktop Edition", so));
        componentes.add(crearComponente("Ubuntu 23.10 Desktop", "Ubuntu 23.10 Mantic Minotaur Desktop", so));
        componentes.add(crearComponente("Ubuntu 22.04 LTS Desktop", "Ubuntu 22.04 LTS Jammy Jellyfish Desktop Edition", so));
        componentes.add(crearComponente("Ubuntu 20.04 LTS Desktop", "Ubuntu 20.04 LTS Focal Fossa Desktop Edition", so));
        componentes.add(crearComponente("Ubuntu 18.04 LTS Desktop", "Ubuntu 18.04 LTS Bionic Beaver Desktop", so));

        // Ubuntu Server
        componentes.add(crearComponente("Ubuntu 24.04 LTS Server", "Ubuntu 24.04 LTS Noble Numbat Server Edition", so));
        componentes.add(crearComponente("Ubuntu 22.04 LTS Server", "Ubuntu 22.04 LTS Jammy Jellyfish Server Edition", so));
        componentes.add(crearComponente("Ubuntu 20.04 LTS Server", "Ubuntu 20.04 LTS Focal Fossa Server Edition", so));
        componentes.add(crearComponente("Ubuntu 18.04 LTS Server", "Ubuntu 18.04 LTS Bionic Beaver Server", so));

        // Debian
        componentes.add(crearComponente("Debian 12 Bookworm", "Debian 12 Bookworm (Stable)", so));
        componentes.add(crearComponente("Debian 11 Bullseye", "Debian 11 Bullseye (Oldstable)", so));
        componentes.add(crearComponente("Debian 10 Buster", "Debian 10 Buster", so));
        componentes.add(crearComponente("Debian 9 Stretch", "Debian 9 Stretch", so));

        // Red Hat / CentOS / Rocky / Alma
        componentes.add(crearComponente("Red Hat Enterprise Linux 9", "RHEL 9 (Plow)", so));
        componentes.add(crearComponente("Red Hat Enterprise Linux 8", "RHEL 8 (Ootpa)", so));
        componentes.add(crearComponente("Red Hat Enterprise Linux 7", "RHEL 7 (Maipo)", so));
        componentes.add(crearComponente("CentOS Stream 9", "CentOS Stream 9", so));
        componentes.add(crearComponente("CentOS Stream 8", "CentOS Stream 8", so));
        componentes.add(crearComponente("CentOS 7", "CentOS Linux 7", so));
        componentes.add(crearComponente("Rocky Linux 9", "Rocky Linux 9 Blue Onyx", so));
        componentes.add(crearComponente("Rocky Linux 8", "Rocky Linux 8 Green Obsidian", so));
        componentes.add(crearComponente("AlmaLinux 9", "AlmaLinux OS 9", so));
        componentes.add(crearComponente("AlmaLinux 8", "AlmaLinux OS 8", so));

        // Fedora
        componentes.add(crearComponente("Fedora Workstation 39", "Fedora Workstation 39", so));
        componentes.add(crearComponente("Fedora Workstation 38", "Fedora Workstation 38", so));
        componentes.add(crearComponente("Fedora Server 39", "Fedora Server 39", so));
        componentes.add(crearComponente("Fedora Server 38", "Fedora Server 38", so));

        // SUSE
        componentes.add(crearComponente("SUSE Linux Enterprise Server 15", "SLES 15 SP5", so));
        componentes.add(crearComponente("openSUSE Leap 15.5", "openSUSE Leap 15.5", so));
        componentes.add(crearComponente("openSUSE Tumbleweed", "openSUSE Tumbleweed (Rolling)", so));

        // Otros Linux
        componentes.add(crearComponente("Linux Mint 21 Cinnamon", "Linux Mint 21 Vanessa Cinnamon", so));
        componentes.add(crearComponente("Arch Linux", "Arch Linux (Rolling Release)", so));
        componentes.add(crearComponente("Manjaro Linux", "Manjaro Linux", so));
        componentes.add(crearComponente("Pop!_OS 22.04", "Pop!_OS 22.04 LTS", so));
        componentes.add(crearComponente("Kali Linux", "Kali Linux (Penetration Testing)", so));

        // macOS / Sin SO
        componentes.add(crearComponente("Sin Sistema Operativo", "Equipo sin sistema operativo preinstalado", so));
        componentes.add(crearComponente("FreeDOS", "Sistema operativo FreeDOS (Open Source)", so));

        // ==================== PROCESADORES INTEL ====================
        // Intel Core i9 - 14va Gen
        componentes.add(crearComponente("Intel Core i9-14900K", "Procesador Intel Core i9-14900K (14va Gen, 24 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-14900KF", "Procesador Intel Core i9-14900KF (14va Gen, 24 núcleos, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i9-14900", "Procesador Intel Core i9-14900 (14va Gen, 24 núcleos)", proc));

        // Intel Core i9 - 13va Gen
        componentes.add(crearComponente("Intel Core i9-13900K", "Procesador Intel Core i9-13900K (13va Gen, 24 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-13900KF", "Procesador Intel Core i9-13900KF (13va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i9-13900", "Procesador Intel Core i9-13900 (13va Gen, 24 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-13900F", "Procesador Intel Core i9-13900F (13va Gen, sin iGPU)", proc));

        // Intel Core i9 - 12va Gen
        componentes.add(crearComponente("Intel Core i9-12900K", "Procesador Intel Core i9-12900K (12va Gen, 16 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-12900KF", "Procesador Intel Core i9-12900KF (12va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i9-12900", "Procesador Intel Core i9-12900 (12va Gen)", proc));

        // Intel Core i9 - 11va Gen
        componentes.add(crearComponente("Intel Core i9-11900K", "Procesador Intel Core i9-11900K (11va Gen, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-11900", "Procesador Intel Core i9-11900 (11va Gen)", proc));

        // Intel Core i9 - 10ma Gen
        componentes.add(crearComponente("Intel Core i9-10900K", "Procesador Intel Core i9-10900K (10ma Gen, 10 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i9-10900", "Procesador Intel Core i9-10900 (10ma Gen)", proc));

        // Intel Core i7 - 14va Gen
        componentes.add(crearComponente("Intel Core i7-14700K", "Procesador Intel Core i7-14700K (14va Gen, 20 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-14700KF", "Procesador Intel Core i7-14700KF (14va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i7-14700", "Procesador Intel Core i7-14700 (14va Gen)", proc));

        // Intel Core i7 - 13va Gen
        componentes.add(crearComponente("Intel Core i7-13700K", "Procesador Intel Core i7-13700K (13va Gen, 16 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-13700KF", "Procesador Intel Core i7-13700KF (13va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i7-13700", "Procesador Intel Core i7-13700 (13va Gen)", proc));
        componentes.add(crearComponente("Intel Core i7-13700F", "Procesador Intel Core i7-13700F (13va Gen, sin iGPU)", proc));

        // Intel Core i7 - 12va Gen (Desktop)
        componentes.add(crearComponente("Intel Core i7-12700K", "Procesador Intel Core i7-12700K (12va Gen, 12 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-12700KF", "Procesador Intel Core i7-12700KF (12va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i7-12700", "Procesador Intel Core i7-12700 (12va Gen)", proc));
        componentes.add(crearComponente("Intel Core i7-12700F", "Procesador Intel Core i7-12700F (12va Gen, sin iGPU)", proc));

        // Intel Core i7 - 11va Gen (Desktop)
        componentes.add(crearComponente("Intel Core i7-11700K", "Procesador Intel Core i7-11700K (11va Gen, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-11700", "Procesador Intel Core i7-11700 (11va Gen)", proc));

        // Intel Core i7 - 11va Gen (Laptop)
        componentes.add(crearComponente("Intel Core i7-1195G7", "Procesador Intel Core i7-1195G7 (11va Gen, Laptop, Iris Xe)", proc));
        componentes.add(crearComponente("Intel Core i7-1185G7", "Procesador Intel Core i7-1185G7 (11va Gen, Laptop, Iris Xe)", proc));
        componentes.add(crearComponente("Intel Core i7-1165G7", "Procesador Intel Core i7-1165G7 (11va Gen, Laptop, Iris Xe)", proc));
        componentes.add(crearComponente("Intel Core i7-11800H", "Procesador Intel Core i7-11800H (11va Gen, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-11600H", "Procesador Intel Core i7-11600H (11va Gen, Laptop)", proc));

        // Intel Core i7 - 10ma Gen
        componentes.add(crearComponente("Intel Core i7-10700K", "Procesador Intel Core i7-10700K (10ma Gen, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i7-10700", "Procesador Intel Core i7-10700 (10ma Gen)", proc));
        componentes.add(crearComponente("Intel Core i7-10510U", "Procesador Intel Core i7-10510U (10ma Gen, Laptop)", proc));

        // Intel Core i5 - 13va Gen
        componentes.add(crearComponente("Intel Core i5-13600K", "Procesador Intel Core i5-13600K (13va Gen, 14 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-13600KF", "Procesador Intel Core i5-13600KF (13va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i5-13600", "Procesador Intel Core i5-13600 (13va Gen)", proc));
        componentes.add(crearComponente("Intel Core i5-13500", "Procesador Intel Core i5-13500 (13va Gen)", proc));
        componentes.add(crearComponente("Intel Core i5-13400", "Procesador Intel Core i5-13400 (13va Gen)", proc));
        componentes.add(crearComponente("Intel Core i5-13400F", "Procesador Intel Core i5-13400F (13va Gen, sin iGPU)", proc));

        // Intel Core i5 - 12va Gen (Desktop)
        componentes.add(crearComponente("Intel Core i5-12600K", "Procesador Intel Core i5-12600K (12va Gen, 10 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-12600KF", "Procesador Intel Core i5-12600KF (12va Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i5-12400", "Procesador Intel Core i5-12400 (12va Gen, 6 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-12400F", "Procesador Intel Core i5-12400F (12va Gen, sin iGPU)", proc));

        // Intel Core i5 - 11va Gen (Desktop)
        componentes.add(crearComponente("Intel Core i5-11600K", "Procesador Intel Core i5-11600K (11va Gen, 6 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-11400", "Procesador Intel Core i5-11400 (11va Gen)", proc));
        componentes.add(crearComponente("Intel Core i5-11400F", "Procesador Intel Core i5-11400F (11va Gen, sin iGPU)", proc));

        // Intel Core i5 - 11va Gen (Laptop)
        componentes.add(crearComponente("Intel Core i5-1155G7", "Procesador Intel Core i5-1155G7 (11va Gen, Laptop, Iris Xe)", proc));
        componentes.add(crearComponente("Intel Core i5-1145G7", "Procesador Intel Core i5-1145G7 (11va Gen, Laptop)", proc));
        componentes.add(crearComponente("Intel Core i5-1135G7", "Procesador Intel Core i5-1135G7 (11va Gen, Laptop, Iris Xe)", proc));
        componentes.add(crearComponente("Intel Core i5-11400H", "Procesador Intel Core i5-11400H (11va Gen, Laptop, 6 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-11300H", "Procesador Intel Core i5-11300H (11va Gen, Laptop)", proc));

        // Intel Core i5 - 10ma Gen
        componentes.add(crearComponente("Intel Core i5-10600K", "Procesador Intel Core i5-10600K (10ma Gen, 6 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i5-10400", "Procesador Intel Core i5-10400 (10ma Gen)", proc));
        componentes.add(crearComponente("Intel Core i5-10400F", "Procesador Intel Core i5-10400F (10ma Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i5-10210U", "Procesador Intel Core i5-10210U (10ma Gen, Laptop)", proc));

        // Intel Core i3 - 12va Gen
        componentes.add(crearComponente("Intel Core i3-12100", "Procesador Intel Core i3-12100 (12va Gen, 4 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i3-12100F", "Procesador Intel Core i3-12100F (12va Gen, sin iGPU)", proc));

        // Intel Core i3 - 11va Gen
        componentes.add(crearComponente("Intel Core i3-1125G4", "Procesador Intel Core i3-1125G4 (11va Gen, Laptop)", proc));
        componentes.add(crearComponente("Intel Core i3-1115G4", "Procesador Intel Core i3-1115G4 (11va Gen, Laptop)", proc));

        // Intel Core i3 - 10ma Gen
        componentes.add(crearComponente("Intel Core i3-10100", "Procesador Intel Core i3-10100 (10ma Gen, 4 núcleos)", proc));
        componentes.add(crearComponente("Intel Core i3-10100F", "Procesador Intel Core i3-10100F (10ma Gen, sin iGPU)", proc));
        componentes.add(crearComponente("Intel Core i3-10110U", "Procesador Intel Core i3-10110U (10ma Gen, Laptop)", proc));

        // Intel Pentium / Celeron
        componentes.add(crearComponente("Intel Pentium Gold G7400", "Procesador Intel Pentium Gold G7400 (12va Gen)", proc));
        componentes.add(crearComponente("Intel Pentium Gold G6400", "Procesador Intel Pentium Gold G6400 (10ma Gen)", proc));
        componentes.add(crearComponente("Intel Celeron G6900", "Procesador Intel Celeron G6900 (12va Gen)", proc));
        componentes.add(crearComponente("Intel Celeron G5900", "Procesador Intel Celeron G5900 (10ma Gen)", proc));
        componentes.add(crearComponente("Intel Celeron N5105", "Procesador Intel Celeron N5105 (Jasper Lake, bajo consumo)", proc));

        // Intel Xeon - Servidores (Scalable 4ta Gen - Sapphire Rapids)
        componentes.add(crearComponente("Intel Xeon Platinum 8480+", "Procesador Intel Xeon Platinum 8480+ (Sapphire Rapids, 56 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Platinum 8462Y+", "Procesador Intel Xeon Platinum 8462Y+ (Sapphire Rapids, 32 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6442Y", "Procesador Intel Xeon Gold 6442Y (Sapphire Rapids, 24 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6438Y+", "Procesador Intel Xeon Gold 6438Y+ (Sapphire Rapids, 32 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Silver 4410Y", "Procesador Intel Xeon Silver 4410Y (Sapphire Rapids, 12 núcleos)", proc));

        // Intel Xeon - Servidores (Scalable 3ra Gen - Ice Lake)
        componentes.add(crearComponente("Intel Xeon Platinum 8380", "Procesador Intel Xeon Platinum 8380 (Ice Lake, 40 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6338", "Procesador Intel Xeon Gold 6338 (Ice Lake, 32 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6330", "Procesador Intel Xeon Gold 6330 (Ice Lake, 28 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Silver 4316", "Procesador Intel Xeon Silver 4316 (Ice Lake, 20 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Silver 4309Y", "Procesador Intel Xeon Silver 4309Y (Ice Lake, 8 núcleos)", proc));

        // Intel Xeon - Servidores (Scalable 2da Gen - Cascade Lake)
        componentes.add(crearComponente("Intel Xeon Gold 6248R", "Procesador Intel Xeon Gold 6248R (Cascade Lake, 24 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6238R", "Procesador Intel Xeon Gold 6238R (Cascade Lake, 28 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Gold 6230R", "Procesador Intel Xeon Gold 6230R (Cascade Lake, 26 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Silver 4214", "Procesador Intel Xeon Silver 4214 (Cascade Lake, 12 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon Silver 4210", "Procesador Intel Xeon Silver 4210 (Cascade Lake, 10 núcleos)", proc));

        // Intel Xeon - Entry (E-series)
        componentes.add(crearComponente("Intel Xeon E-2388G", "Procesador Intel Xeon E-2388G (Entry, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon E-2378G", "Procesador Intel Xeon E-2378G (Entry, 8 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon E-2336", "Procesador Intel Xeon E-2336 (Entry, 6 núcleos)", proc));
        componentes.add(crearComponente("Intel Xeon E-2314", "Procesador Intel Xeon E-2314 (Entry, 4 núcleos)", proc));

        // ==================== PROCESADORES AMD ====================
        // AMD Ryzen 9 - Serie 7000 (Zen 4)
        componentes.add(crearComponente("AMD Ryzen 9 7950X3D", "Procesador AMD Ryzen 9 7950X3D (Zen 4, 16 núcleos, 3D V-Cache)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 7950X", "Procesador AMD Ryzen 9 7950X (Zen 4, 16 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 7900X3D", "Procesador AMD Ryzen 9 7900X3D (Zen 4, 12 núcleos, 3D V-Cache)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 7900X", "Procesador AMD Ryzen 9 7900X (Zen 4, 12 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 7900", "Procesador AMD Ryzen 9 7900 (Zen 4, 12 núcleos)", proc));

        // AMD Ryzen 9 - Serie 5000 (Zen 3)
        componentes.add(crearComponente("AMD Ryzen 9 5950X", "Procesador AMD Ryzen 9 5950X (Zen 3, 16 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 5900X3D", "Procesador AMD Ryzen 9 5900X3D (Zen 3, 12 núcleos, 3D V-Cache)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 5900X", "Procesador AMD Ryzen 9 5900X (Zen 3, 12 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 5900", "Procesador AMD Ryzen 9 5900 (Zen 3, 12 núcleos)", proc));

        // AMD Ryzen 9 - Laptop (Serie 7000/6000)
        componentes.add(crearComponente("AMD Ryzen 9 7940HS", "Procesador AMD Ryzen 9 7940HS (Zen 4, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 6900HX", "Procesador AMD Ryzen 9 6900HX (Zen 3+, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 9 5900HX", "Procesador AMD Ryzen 9 5900HX (Zen 3, Laptop, 8 núcleos)", proc));

        // AMD Ryzen 7 - Serie 7000 (Zen 4)
        componentes.add(crearComponente("AMD Ryzen 7 7800X3D", "Procesador AMD Ryzen 7 7800X3D (Zen 4, 8 núcleos, 3D V-Cache)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 7700X", "Procesador AMD Ryzen 7 7700X (Zen 4, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 7700", "Procesador AMD Ryzen 7 7700 (Zen 4, 8 núcleos)", proc));

        // AMD Ryzen 7 - Serie 5000 (Zen 3)
        componentes.add(crearComponente("AMD Ryzen 7 5800X3D", "Procesador AMD Ryzen 7 5800X3D (Zen 3, 8 núcleos, 3D V-Cache)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5800X", "Procesador AMD Ryzen 7 5800X (Zen 3, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5800", "Procesador AMD Ryzen 7 5800 (Zen 3, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5700X", "Procesador AMD Ryzen 7 5700X (Zen 3, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5700G", "Procesador AMD Ryzen 7 5700G (Zen 3, 8 núcleos, con gráficos Radeon)", proc));

        // AMD Ryzen 7 - Laptop (Serie 7000/6000/5000/4000)
        componentes.add(crearComponente("AMD Ryzen 7 7840HS", "Procesador AMD Ryzen 7 7840HS (Zen 4, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 7735HS", "Procesador AMD Ryzen 7 7735HS (Zen 3+, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 6800H", "Procesador AMD Ryzen 7 6800H (Zen 3+, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5800H", "Procesador AMD Ryzen 7 5800H (Zen 3, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 5700U", "Procesador AMD Ryzen 7 5700U (Zen 2, Laptop, 8 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 7 4800H", "Procesador AMD Ryzen 7 4800H (Zen 2, Laptop, 8 núcleos)", proc));

        // AMD Ryzen 5 - Serie 7000 (Zen 4)
        componentes.add(crearComponente("AMD Ryzen 5 7600X", "Procesador AMD Ryzen 5 7600X (Zen 4, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 7600", "Procesador AMD Ryzen 5 7600 (Zen 4, 6 núcleos)", proc));

        // AMD Ryzen 5 - Serie 5000 (Zen 3)
        componentes.add(crearComponente("AMD Ryzen 5 5600X", "Procesador AMD Ryzen 5 5600X (Zen 3, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 5600", "Procesador AMD Ryzen 5 5600 (Zen 3, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 5600G", "Procesador AMD Ryzen 5 5600G (Zen 3, 6 núcleos, con gráficos Radeon)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 5500", "Procesador AMD Ryzen 5 5500 (Zen 3, 6 núcleos)", proc));

        // AMD Ryzen 5 - Serie 3000 (Zen 2)
        componentes.add(crearComponente("AMD Ryzen 5 3600", "Procesador AMD Ryzen 5 3600 (Zen 2, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 3600X", "Procesador AMD Ryzen 5 3600X (Zen 2, 6 núcleos)", proc));

        // AMD Ryzen 5 - Laptop
        componentes.add(crearComponente("AMD Ryzen 5 7640HS", "Procesador AMD Ryzen 5 7640HS (Zen 4, Laptop, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 5600H", "Procesador AMD Ryzen 5 5600H (Zen 3, Laptop, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 5500U", "Procesador AMD Ryzen 5 5500U (Zen 2, Laptop, 6 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 5 4600H", "Procesador AMD Ryzen 5 4600H (Zen 2, Laptop, 6 núcleos)", proc));

        // AMD Ryzen 3
        componentes.add(crearComponente("AMD Ryzen 3 3300X", "Procesador AMD Ryzen 3 3300X (Zen 2, 4 núcleos)", proc));
        componentes.add(crearComponente("AMD Ryzen 3 3200G", "Procesador AMD Ryzen 3 3200G (Zen+, 4 núcleos, con gráficos Radeon)", proc));
        componentes.add(crearComponente("AMD Ryzen 3 5300U", "Procesador AMD Ryzen 3 5300U (Zen 2, Laptop, 4 núcleos)", proc));

        // AMD Athlon
        componentes.add(crearComponente("AMD Athlon 3000G", "Procesador AMD Athlon 3000G (Zen, 2 núcleos, con gráficos Radeon)", proc));
        componentes.add(crearComponente("AMD Athlon Silver 3050U", "Procesador AMD Athlon Silver 3050U (Zen, Laptop, 2 núcleos)", proc));

        // AMD EPYC - Servidores (Serie 9004 - Genoa, Zen 4)
        componentes.add(crearComponente("AMD EPYC 9654", "Procesador AMD EPYC 9654 (Genoa, 96 núcleos, Zen 4)", proc));
        componentes.add(crearComponente("AMD EPYC 9554", "Procesador AMD EPYC 9554 (Genoa, 64 núcleos, Zen 4)", proc));
        componentes.add(crearComponente("AMD EPYC 9374F", "Procesador AMD EPYC 9374F (Genoa, 32 núcleos, Zen 4)", proc));
        componentes.add(crearComponente("AMD EPYC 9254", "Procesador AMD EPYC 9254 (Genoa, 24 núcleos, Zen 4)", proc));

        // AMD EPYC - Servidores (Serie 7003 - Milan, Zen 3)
        componentes.add(crearComponente("AMD EPYC 7763", "Procesador AMD EPYC 7763 (Milan, 64 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD EPYC 7713", "Procesador AMD EPYC 7713 (Milan, 64 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD EPYC 7543", "Procesador AMD EPYC 7543 (Milan, 32 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD EPYC 7443", "Procesador AMD EPYC 7443 (Milan, 24 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD EPYC 7313", "Procesador AMD EPYC 7313 (Milan, 16 núcleos, Zen 3)", proc));

        // AMD EPYC - Servidores (Serie 7002 - Rome, Zen 2)
        componentes.add(crearComponente("AMD EPYC 7742", "Procesador AMD EPYC 7742 (Rome, 64 núcleos, Zen 2)", proc));
        componentes.add(crearComponente("AMD EPYC 7642", "Procesador AMD EPYC 7642 (Rome, 48 núcleos, Zen 2)", proc));
        componentes.add(crearComponente("AMD EPYC 7542", "Procesador AMD EPYC 7542 (Rome, 32 núcleos, Zen 2)", proc));
        componentes.add(crearComponente("AMD EPYC 7302", "Procesador AMD EPYC 7302 (Rome, 16 núcleos, Zen 2)", proc));

        // AMD Threadripper - Workstation
        componentes.add(crearComponente("AMD Ryzen Threadripper PRO 5995WX", "Procesador AMD Threadripper PRO 5995WX (64 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD Ryzen Threadripper PRO 5975WX", "Procesador AMD Threadripper PRO 5975WX (32 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD Ryzen Threadripper PRO 5965WX", "Procesador AMD Threadripper PRO 5965WX (24 núcleos, Zen 3)", proc));
        componentes.add(crearComponente("AMD Ryzen Threadripper 3990X", "Procesador AMD Ryzen Threadripper 3990X (64 núcleos, Zen 2)", proc));
        componentes.add(crearComponente("AMD Ryzen Threadripper 3970X", "Procesador AMD Ryzen Threadripper 3970X (32 núcleos, Zen 2)", proc));

        // ==================== MEMORIA RAM ====================
        // DDR5 - Alta capacidad y velocidad
        componentes.add(crearComponente("Memoria RAM DDR5 128GB 5600MHz", "Memoria DDR5 128GB 5600MHz (2x64GB o 4x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 64GB 5600MHz", "Memoria DDR5 64GB 5600MHz (2x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 32GB 5600MHz", "Memoria DDR5 32GB 5600MHz (2x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 16GB 5600MHz", "Memoria DDR5 16GB 5600MHz (2x8GB o 1x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 64GB 6000MHz", "Memoria DDR5 64GB 6000MHz (2x32GB, alta velocidad)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 32GB 6000MHz", "Memoria DDR5 32GB 6000MHz (2x16GB, alta velocidad)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 32GB 6400MHz", "Memoria DDR5 32GB 6400MHz (2x16GB, gaming/OC)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 32GB 7200MHz", "Memoria DDR5 32GB 7200MHz (2x16GB, extreme OC)", ram));

        // DDR5 - ECC (Servidores)
        componentes.add(crearComponente("Memoria RAM DDR5 ECC 256GB 4800MHz", "Memoria DDR5 ECC 256GB 4800MHz (Servidor, 8x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 ECC 128GB 4800MHz", "Memoria DDR5 ECC 128GB 4800MHz (Servidor, 4x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR5 ECC 64GB 4800MHz", "Memoria DDR5 ECC 64GB 4800MHz (Servidor, 2x32GB)", ram));

        // DDR4 - Alta capacidad
        componentes.add(crearComponente("Memoria RAM DDR4 128GB 3200MHz", "Memoria DDR4 128GB 3200MHz (4x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 64GB 3200MHz", "Memoria DDR4 64GB 3200MHz (2x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 32GB 3200MHz", "Memoria DDR4 32GB 3200MHz (2x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 16GB 3200MHz", "Memoria DDR4 16GB 3200MHz (2x8GB o 1x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 8GB 3200MHz", "Memoria DDR4 8GB 3200MHz (1x8GB)", ram));

        // DDR4 - Velocidades variadas
        componentes.add(crearComponente("Memoria RAM DDR4 32GB 3600MHz", "Memoria DDR4 32GB 3600MHz (2x16GB, alta velocidad)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 16GB 3600MHz", "Memoria DDR4 16GB 3600MHz (2x8GB, alta velocidad)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 64GB 2666MHz", "Memoria DDR4 64GB 2666MHz (2x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 32GB 2666MHz", "Memoria DDR4 32GB 2666MHz (2x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 16GB 2666MHz", "Memoria DDR4 16GB 2666MHz (2x8GB o 1x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 8GB 2666MHz", "Memoria DDR4 8GB 2666MHz (1x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 16GB 2400MHz", "Memoria DDR4 16GB 2400MHz (2x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 8GB 2400MHz", "Memoria DDR4 8GB 2400MHz (1x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 4GB 2400MHz", "Memoria DDR4 4GB 2400MHz (1x4GB)", ram));

        // DDR4 - ECC (Servidores)
        componentes.add(crearComponente("Memoria RAM DDR4 ECC 256GB 3200MHz", "Memoria DDR4 ECC 256GB 3200MHz (Servidor, 8x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 ECC 128GB 3200MHz", "Memoria DDR4 ECC 128GB 3200MHz (Servidor, 4x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 ECC 64GB 2666MHz", "Memoria DDR4 ECC 64GB 2666MHz (Servidor, 2x32GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR4 ECC 32GB 2666MHz", "Memoria DDR4 ECC 32GB 2666MHz (Servidor, 2x16GB)", ram));

        // DDR3 - Legacy
        componentes.add(crearComponente("Memoria RAM DDR3 32GB 1600MHz", "Memoria DDR3 32GB 1600MHz (4x8GB o 2x16GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 16GB 1600MHz", "Memoria DDR3 16GB 1600MHz (2x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 8GB 1600MHz", "Memoria DDR3 8GB 1600MHz (2x4GB o 1x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 4GB 1600MHz", "Memoria DDR3 4GB 1600MHz (1x4GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 16GB 1333MHz", "Memoria DDR3 16GB 1333MHz (2x8GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 8GB 1333MHz", "Memoria DDR3 8GB 1333MHz (2x4GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 4GB 1333MHz", "Memoria DDR3 4GB 1333MHz (1x4GB)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3 2GB 1333MHz", "Memoria DDR3 2GB 1333MHz (1x2GB)", ram));

        // DDR3L (Bajo voltaje - Laptops)
        componentes.add(crearComponente("Memoria RAM DDR3L 16GB 1600MHz", "Memoria DDR3L 16GB 1600MHz (Laptop, bajo voltaje)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3L 8GB 1600MHz", "Memoria DDR3L 8GB 1600MHz (Laptop, bajo voltaje)", ram));
        componentes.add(crearComponente("Memoria RAM DDR3L 4GB 1600MHz", "Memoria DDR3L 4GB 1600MHz (Laptop, bajo voltaje)", ram));

        // ==================== ALMACENAMIENTO ====================
        // SSD NVMe PCIe 5.0 (Última generación)
        componentes.add(crearComponente("SSD NVMe 4TB PCIe 5.0", "Disco SSD NVMe 4TB PCIe Gen 5 (hasta 14000 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 2TB PCIe 5.0", "Disco SSD NVMe 2TB PCIe Gen 5 (hasta 14000 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 1TB PCIe 5.0", "Disco SSD NVMe 1TB PCIe Gen 5 (hasta 12000 MB/s)", alm));

        // SSD NVMe PCIe 4.0 (Alta velocidad)
        componentes.add(crearComponente("SSD NVMe 4TB PCIe 4.0", "Disco SSD NVMe 4TB PCIe Gen 4 (hasta 7400 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 2TB PCIe 4.0", "Disco SSD NVMe 2TB PCIe Gen 4 (hasta 7400 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 1TB PCIe 4.0", "Disco SSD NVMe 1TB PCIe Gen 4 (hasta 7000 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 512GB PCIe 4.0", "Disco SSD NVMe 512GB PCIe Gen 4 (hasta 5000 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 256GB PCIe 4.0", "Disco SSD NVMe 256GB PCIe Gen 4 (hasta 3500 MB/s)", alm));

        // SSD NVMe PCIe 3.0 (Estándar)
        componentes.add(crearComponente("SSD NVMe 2TB PCIe 3.0", "Disco SSD NVMe 2TB PCIe Gen 3 (hasta 3500 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 1TB PCIe 3.0", "Disco SSD NVMe 1TB PCIe Gen 3 (hasta 3500 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 512GB PCIe 3.0", "Disco SSD NVMe 512GB PCIe Gen 3 (hasta 3000 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 256GB PCIe 3.0", "Disco SSD NVMe 256GB PCIe Gen 3 (hasta 2400 MB/s)", alm));
        componentes.add(crearComponente("SSD NVMe 128GB PCIe 3.0", "Disco SSD NVMe 128GB PCIe Gen 3 (hasta 1800 MB/s)", alm));

        // SSD SATA 2.5" (Compatible con equipos antiguos)
        componentes.add(crearComponente("SSD SATA 4TB", "Disco SSD SATA 2.5\" 4TB (hasta 560 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 2TB", "Disco SSD SATA 2.5\" 2TB (hasta 560 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 1TB", "Disco SSD SATA 2.5\" 1TB (hasta 560 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 500GB", "Disco SSD SATA 2.5\" 500GB (hasta 550 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 256GB", "Disco SSD SATA 2.5\" 256GB (hasta 540 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 128GB", "Disco SSD SATA 2.5\" 128GB (hasta 500 MB/s)", alm));
        componentes.add(crearComponente("SSD SATA 120GB", "Disco SSD SATA 2.5\" 120GB (hasta 500 MB/s)", alm));

        // SSD M.2 SATA (Formato M.2 pero interfaz SATA)
        componentes.add(crearComponente("SSD M.2 SATA 1TB", "Disco SSD M.2 SATA 1TB (hasta 560 MB/s)", alm));
        componentes.add(crearComponente("SSD M.2 SATA 500GB", "Disco SSD M.2 SATA 500GB (hasta 560 MB/s)", alm));
        componentes.add(crearComponente("SSD M.2 SATA 256GB", "Disco SSD M.2 SATA 256GB (hasta 550 MB/s)", alm));

        // HDD 3.5" (Desktop - Alta capacidad)
        componentes.add(crearComponente("HDD 20TB 7200RPM", "Disco duro 3.5\" 20TB 7200RPM (Enterprise)", alm));
        componentes.add(crearComponente("HDD 18TB 7200RPM", "Disco duro 3.5\" 18TB 7200RPM (Enterprise)", alm));
        componentes.add(crearComponente("HDD 16TB 7200RPM", "Disco duro 3.5\" 16TB 7200RPM (NAS/Enterprise)", alm));
        componentes.add(crearComponente("HDD 14TB 7200RPM", "Disco duro 3.5\" 14TB 7200RPM (NAS)", alm));
        componentes.add(crearComponente("HDD 12TB 7200RPM", "Disco duro 3.5\" 12TB 7200RPM (NAS)", alm));
        componentes.add(crearComponente("HDD 10TB 7200RPM", "Disco duro 3.5\" 10TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 8TB 7200RPM", "Disco duro 3.5\" 8TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 6TB 7200RPM", "Disco duro 3.5\" 6TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 4TB 7200RPM", "Disco duro 3.5\" 4TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 3TB 7200RPM", "Disco duro 3.5\" 3TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 2TB 7200RPM", "Disco duro 3.5\" 2TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 1TB 7200RPM", "Disco duro 3.5\" 1TB 7200RPM", alm));
        componentes.add(crearComponente("HDD 500GB 7200RPM", "Disco duro 3.5\" 500GB 7200RPM", alm));

        // HDD 3.5" (Bajo consumo)
        componentes.add(crearComponente("HDD 4TB 5400RPM", "Disco duro 3.5\" 4TB 5400RPM (bajo consumo)", alm));
        componentes.add(crearComponente("HDD 2TB 5400RPM", "Disco duro 3.5\" 2TB 5400RPM (bajo consumo)", alm));
        componentes.add(crearComponente("HDD 1TB 5400RPM", "Disco duro 3.5\" 1TB 5400RPM (bajo consumo)", alm));

        // HDD 2.5" (Laptop)
        componentes.add(crearComponente("HDD 2.5\" 2TB 5400RPM", "Disco duro 2.5\" 2TB 5400RPM (Laptop)", alm));
        componentes.add(crearComponente("HDD 2.5\" 1TB 5400RPM", "Disco duro 2.5\" 1TB 5400RPM (Laptop)", alm));
        componentes.add(crearComponente("HDD 2.5\" 500GB 5400RPM", "Disco duro 2.5\" 500GB 5400RPM (Laptop)", alm));
        componentes.add(crearComponente("HDD 2.5\" 320GB 5400RPM", "Disco duro 2.5\" 320GB 5400RPM (Laptop)", alm));

        // HDD Híbrido (SSHD)
        componentes.add(crearComponente("SSHD 2TB", "Disco híbrido SSHD 2TB (HDD + 8GB caché SSD)", alm));
        componentes.add(crearComponente("SSHD 1TB", "Disco híbrido SSHD 1TB (HDD + 8GB caché SSD)", alm));

        // ==================== TARJETAS DE VIDEO NVIDIA ====================
        // RTX 40 Series (Ada Lovelace)
        componentes.add(crearComponente("NVIDIA GeForce RTX 4090", "GPU NVIDIA GeForce RTX 4090 24GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4080 SUPER", "GPU NVIDIA GeForce RTX 4080 SUPER 16GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4080", "GPU NVIDIA GeForce RTX 4080 16GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4070 Ti SUPER", "GPU NVIDIA GeForce RTX 4070 Ti SUPER 16GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4070 Ti", "GPU NVIDIA GeForce RTX 4070 Ti 12GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4070 SUPER", "GPU NVIDIA GeForce RTX 4070 SUPER 12GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4070", "GPU NVIDIA GeForce RTX 4070 12GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4060 Ti 16GB", "GPU NVIDIA GeForce RTX 4060 Ti 16GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4060 Ti 8GB", "GPU NVIDIA GeForce RTX 4060 Ti 8GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4060", "GPU NVIDIA GeForce RTX 4060 8GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 4050", "GPU NVIDIA GeForce RTX 4050 6GB GDDR6 (Laptop)", gpu));

        // RTX 30 Series (Ampere)
        componentes.add(crearComponente("NVIDIA GeForce RTX 3090 Ti", "GPU NVIDIA GeForce RTX 3090 Ti 24GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3090", "GPU NVIDIA GeForce RTX 3090 24GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3080 Ti", "GPU NVIDIA GeForce RTX 3080 Ti 12GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3080 12GB", "GPU NVIDIA GeForce RTX 3080 12GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3080 10GB", "GPU NVIDIA GeForce RTX 3080 10GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3070 Ti", "GPU NVIDIA GeForce RTX 3070 Ti 8GB GDDR6X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3070", "GPU NVIDIA GeForce RTX 3070 8GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3060 Ti", "GPU NVIDIA GeForce RTX 3060 Ti 8GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3060 12GB", "GPU NVIDIA GeForce RTX 3060 12GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce RTX 3050 8GB", "GPU NVIDIA GeForce RTX 3050 8GB GDDR6", gpu));

        // GTX 16 Series (Turing)
        componentes.add(crearComponente("NVIDIA GeForce GTX 1660 Ti", "GPU NVIDIA GeForce GTX 1660 Ti 6GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1660 SUPER", "GPU NVIDIA GeForce GTX 1660 SUPER 6GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1660", "GPU NVIDIA GeForce GTX 1660 6GB GDDR5", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1650 SUPER", "GPU NVIDIA GeForce GTX 1650 SUPER 4GB GDDR6", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1650", "GPU NVIDIA GeForce GTX 1650 4GB GDDR6", gpu));

        // GTX 10 Series (Pascal - Legacy)
        componentes.add(crearComponente("NVIDIA GeForce GTX 1080 Ti", "GPU NVIDIA GeForce GTX 1080 Ti 11GB GDDR5X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1080", "GPU NVIDIA GeForce GTX 1080 8GB GDDR5X", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1070 Ti", "GPU NVIDIA GeForce GTX 1070 Ti 8GB GDDR5", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1070", "GPU NVIDIA GeForce GTX 1070 8GB GDDR5", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1060 6GB", "GPU NVIDIA GeForce GTX 1060 6GB GDDR5", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1050 Ti", "GPU NVIDIA GeForce GTX 1050 Ti 4GB GDDR5", gpu));
        componentes.add(crearComponente("NVIDIA GeForce GTX 1050", "GPU NVIDIA GeForce GTX 1050 2GB GDDR5", gpu));

        // NVIDIA Quadro / RTX Professional (Workstation)
        componentes.add(crearComponente("NVIDIA RTX 6000 Ada", "GPU NVIDIA RTX 6000 Ada Generation 48GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA RTX 5000 Ada", "GPU NVIDIA RTX 5000 Ada Generation 32GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA RTX A6000", "GPU NVIDIA RTX A6000 48GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA RTX A5000", "GPU NVIDIA RTX A5000 24GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA RTX A4000", "GPU NVIDIA RTX A4000 16GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA RTX A2000", "GPU NVIDIA RTX A2000 12GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA Quadro RTX 8000", "GPU NVIDIA Quadro RTX 8000 48GB (Workstation)", gpu));
        componentes.add(crearComponente("NVIDIA Quadro RTX 6000", "GPU NVIDIA Quadro RTX 6000 24GB (Workstation)", gpu));

        // NVIDIA Tesla / Data Center
        componentes.add(crearComponente("NVIDIA H100 80GB", "GPU NVIDIA H100 Tensor Core 80GB (Data Center)", gpu));
        componentes.add(crearComponente("NVIDIA A100 80GB", "GPU NVIDIA A100 Tensor Core 80GB (Data Center)", gpu));
        componentes.add(crearComponente("NVIDIA A100 40GB", "GPU NVIDIA A100 Tensor Core 40GB (Data Center)", gpu));
        componentes.add(crearComponente("NVIDIA A40", "GPU NVIDIA A40 48GB (Data Center)", gpu));
        componentes.add(crearComponente("NVIDIA A30", "GPU NVIDIA A30 24GB (Data Center)", gpu));

        // ==================== TARJETAS DE VIDEO AMD ====================
        // RX 7000 Series (RDNA 3)
        componentes.add(crearComponente("AMD Radeon RX 7900 XTX", "GPU AMD Radeon RX 7900 XTX 24GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7900 XT", "GPU AMD Radeon RX 7900 XT 20GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7900 GRE", "GPU AMD Radeon RX 7900 GRE 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7800 XT", "GPU AMD Radeon RX 7800 XT 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7700 XT", "GPU AMD Radeon RX 7700 XT 12GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7600 XT", "GPU AMD Radeon RX 7600 XT 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 7600", "GPU AMD Radeon RX 7600 8GB GDDR6", gpu));

        // RX 6000 Series (RDNA 2)
        componentes.add(crearComponente("AMD Radeon RX 6950 XT", "GPU AMD Radeon RX 6950 XT 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6900 XT", "GPU AMD Radeon RX 6900 XT 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6800 XT", "GPU AMD Radeon RX 6800 XT 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6800", "GPU AMD Radeon RX 6800 16GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6750 XT", "GPU AMD Radeon RX 6750 XT 12GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6700 XT", "GPU AMD Radeon RX 6700 XT 12GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6700", "GPU AMD Radeon RX 6700 10GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6650 XT", "GPU AMD Radeon RX 6650 XT 8GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6600 XT", "GPU AMD Radeon RX 6600 XT 8GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6600", "GPU AMD Radeon RX 6600 8GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 6500 XT", "GPU AMD Radeon RX 6500 XT 4GB GDDR6", gpu));

        // RX 5000 Series (RDNA)
        componentes.add(crearComponente("AMD Radeon RX 5700 XT", "GPU AMD Radeon RX 5700 XT 8GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 5700", "GPU AMD Radeon RX 5700 8GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 5600 XT", "GPU AMD Radeon RX 5600 XT 6GB GDDR6", gpu));
        componentes.add(crearComponente("AMD Radeon RX 5500 XT", "GPU AMD Radeon RX 5500 XT 8GB GDDR6", gpu));

        // AMD Radeon PRO (Workstation)
        componentes.add(crearComponente("AMD Radeon PRO W7900", "GPU AMD Radeon PRO W7900 48GB (Workstation)", gpu));
        componentes.add(crearComponente("AMD Radeon PRO W7800", "GPU AMD Radeon PRO W7800 32GB (Workstation)", gpu));
        componentes.add(crearComponente("AMD Radeon PRO W6800", "GPU AMD Radeon PRO W6800 32GB (Workstation)", gpu));
        componentes.add(crearComponente("AMD Radeon PRO W6600", "GPU AMD Radeon PRO W6600 8GB (Workstation)", gpu));

        // AMD Instinct (Data Center)
        componentes.add(crearComponente("AMD Instinct MI300X", "GPU AMD Instinct MI300X 192GB HBM3 (Data Center)", gpu));
        componentes.add(crearComponente("AMD Instinct MI250X", "GPU AMD Instinct MI250X 128GB HBM2e (Data Center)", gpu));
        componentes.add(crearComponente("AMD Instinct MI210", "GPU AMD Instinct MI210 64GB HBM2e (Data Center)", gpu));

        // Gráficos Integrados Intel
        componentes.add(crearComponente("Intel UHD Graphics 770", "Gráficos integrados Intel UHD Graphics 770 (12va/13va Gen)", gpu));
        componentes.add(crearComponente("Intel UHD Graphics 730", "Gráficos integrados Intel UHD Graphics 730 (12va Gen)", gpu));
        componentes.add(crearComponente("Intel UHD Graphics 710", "Gráficos integrados Intel UHD Graphics 710 (12va Gen)", gpu));
        componentes.add(crearComponente("Intel Iris Xe Graphics", "Gráficos integrados Intel Iris Xe (11va Gen)", gpu));
        componentes.add(crearComponente("Intel Iris Plus Graphics", "Gráficos integrados Intel Iris Plus Graphics (10ma Gen)", gpu));
        componentes.add(crearComponente("Intel UHD Graphics 630", "Gráficos integrados Intel UHD Graphics 630 (7ma-10ma Gen)", gpu));

        // Gráficos Integrados AMD
        componentes.add(crearComponente("AMD Radeon Graphics (Ryzen 7000)", "Gráficos integrados AMD Radeon (Ryzen 7000 Series)", gpu));
        componentes.add(crearComponente("AMD Radeon Graphics (Ryzen 5000G)", "Gráficos integrados AMD Radeon (Ryzen 5000G Series)", gpu));
        componentes.add(crearComponente("AMD Radeon Vega 8", "Gráficos integrados AMD Radeon Vega 8", gpu));
        componentes.add(crearComponente("AMD Radeon Vega 11", "Gráficos integrados AMD Radeon Vega 11", gpu));

        // ==================== PANTALLAS ====================
        // Pantallas Laptop (13-14 pulgadas)
        componentes.add(crearComponente("Pantalla 13.3\" Full HD IPS", "Pantalla laptop 13.3\" Full HD (1920x1080) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 13.3\" 2K IPS", "Pantalla laptop 13.3\" 2K (2560x1600) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 13.3\" HD", "Pantalla laptop 13.3\" HD (1366x768)", pantalla));
        componentes.add(crearComponente("Pantalla 14\" Full HD IPS", "Pantalla laptop 14\" Full HD (1920x1080) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 14\" 2.8K OLED", "Pantalla laptop 14\" 2.8K (2880x1800) OLED", pantalla));
        componentes.add(crearComponente("Pantalla 14\" HD", "Pantalla laptop 14\" HD (1366x768)", pantalla));

        // Pantallas Laptop (15.6 pulgadas)
        componentes.add(crearComponente("Pantalla 15.6\" 4K UHD IPS", "Pantalla laptop 15.6\" 4K UHD (3840x2160) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 15.6\" Full HD IPS", "Pantalla laptop 15.6\" Full HD (1920x1080) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 15.6\" Full HD IPS 120Hz", "Pantalla laptop 15.6\" Full HD (1920x1080) IPS 120Hz", pantalla));
        componentes.add(crearComponente("Pantalla 15.6\" Full HD IPS 144Hz", "Pantalla laptop 15.6\" Full HD (1920x1080) IPS 144Hz Gaming", pantalla));
        componentes.add(crearComponente("Pantalla 15.6\" HD", "Pantalla laptop 15.6\" HD (1366x768)", pantalla));

        // Pantallas Laptop (17 pulgadas)
        componentes.add(crearComponente("Pantalla 17.3\" 4K UHD IPS", "Pantalla laptop 17.3\" 4K UHD (3840x2160) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 17.3\" Full HD IPS", "Pantalla laptop 17.3\" Full HD (1920x1080) IPS", pantalla));
        componentes.add(crearComponente("Pantalla 17.3\" Full HD IPS 144Hz", "Pantalla laptop 17.3\" Full HD (1920x1080) IPS 144Hz Gaming", pantalla));

        // Monitores Desktop (21-24 pulgadas)
        componentes.add(crearComponente("Monitor 21.5\" Full HD", "Monitor 21.5\" Full HD (1920x1080) 60Hz", pantalla));
        componentes.add(crearComponente("Monitor 22\" Full HD", "Monitor 22\" Full HD (1920x1080) 75Hz", pantalla));
        componentes.add(crearComponente("Monitor 24\" Full HD", "Monitor 24\" Full HD (1920x1080) 75Hz", pantalla));
        componentes.add(crearComponente("Monitor 24\" Full HD 144Hz", "Monitor 24\" Full HD (1920x1080) 144Hz Gaming", pantalla));
        componentes.add(crearComponente("Monitor 24\" Full HD 165Hz", "Monitor 24\" Full HD (1920x1080) 165Hz Gaming", pantalla));
        componentes.add(crearComponente("Monitor 24\" 2K 165Hz", "Monitor 24\" 2K (2560x1440) 165Hz Gaming", pantalla));

        // Monitores Desktop (27 pulgadas)
        componentes.add(crearComponente("Monitor 27\" Full HD", "Monitor 27\" Full HD (1920x1080) 75Hz", pantalla));
        componentes.add(crearComponente("Monitor 27\" 2K QHD", "Monitor 27\" 2K QHD (2560x1440) 75Hz", pantalla));
        componentes.add(crearComponente("Monitor 27\" 2K QHD 144Hz", "Monitor 27\" 2K QHD (2560x1440) 144Hz Gaming", pantalla));
        componentes.add(crearComponente("Monitor 27\" 2K QHD 165Hz", "Monitor 27\" 2K QHD (2560x1440) 165Hz Gaming", pantalla));
        componentes.add(crearComponente("Monitor 27\" 4K UHD", "Monitor 27\" 4K UHD (3840x2160) 60Hz", pantalla));
        componentes.add(crearComponente("Monitor 27\" 4K UHD 144Hz", "Monitor 27\" 4K UHD (3840x2160) 144Hz", pantalla));

        // Monitores Desktop (32+ pulgadas)
        componentes.add(crearComponente("Monitor 32\" 2K QHD", "Monitor 32\" 2K QHD (2560x1440) 75Hz", pantalla));
        componentes.add(crearComponente("Monitor 32\" 2K QHD 165Hz", "Monitor 32\" 2K QHD (2560x1440) 165Hz", pantalla));
        componentes.add(crearComponente("Monitor 32\" 4K UHD", "Monitor 32\" 4K UHD (3840x2160) 60Hz", pantalla));
        componentes.add(crearComponente("Monitor 32\" 4K UHD 144Hz", "Monitor 32\" 4K UHD (3840x2160) 144Hz", pantalla));
        componentes.add(crearComponente("Monitor 34\" Ultrawide 3440x1440", "Monitor 34\" Ultrawide QHD (3440x1440) 100Hz", pantalla));
        componentes.add(crearComponente("Monitor 49\" Super Ultrawide", "Monitor 49\" Super Ultrawide (5120x1440) 120Hz", pantalla));

        // Monitores Profesionales
        componentes.add(crearComponente("Monitor 27\" 4K IPS 99% Adobe RGB", "Monitor 27\" 4K UHD IPS 99% Adobe RGB (Diseño gráfico)", pantalla));
        componentes.add(crearComponente("Monitor 32\" 4K IPS 99% DCI-P3", "Monitor 32\" 4K UHD IPS 99% DCI-P3 (Video/Foto)", pantalla));

        // ==================== CONECTIVIDAD ====================
        // WiFi
        componentes.add(crearComponente("WiFi 7 (802.11be)", "WiFi 7 (802.11be) hasta 46 Gbps", con));
        componentes.add(crearComponente("WiFi 6E (802.11ax)", "WiFi 6E (802.11ax) 6GHz hasta 2.4 Gbps", con));
        componentes.add(crearComponente("WiFi 6 (802.11ax)", "WiFi 6 (802.11ax) hasta 2.4 Gbps", con));
        componentes.add(crearComponente("WiFi 5 (802.11ac)", "WiFi 5 (802.11ac) hasta 1.3 Gbps", con));
        componentes.add(crearComponente("WiFi 4 (802.11n)", "WiFi 4 (802.11n) hasta 300 Mbps", con));

        // Bluetooth
        componentes.add(crearComponente("Bluetooth 5.4", "Bluetooth versión 5.4", con));
        componentes.add(crearComponente("Bluetooth 5.3", "Bluetooth versión 5.3", con));
        componentes.add(crearComponente("Bluetooth 5.2", "Bluetooth versión 5.2", con));
        componentes.add(crearComponente("Bluetooth 5.1", "Bluetooth versión 5.1", con));
        componentes.add(crearComponente("Bluetooth 5.0", "Bluetooth versión 5.0", con));
        componentes.add(crearComponente("Bluetooth 4.2", "Bluetooth versión 4.2", con));
        componentes.add(crearComponente("Bluetooth 4.1", "Bluetooth versión 4.1", con));

        // Ethernet
        componentes.add(crearComponente("Ethernet Gigabit 10/100/1000", "Puerto Ethernet Gigabit 10/100/1000", con));
        componentes.add(crearComponente("Ethernet 2.5 Gigabit", "Puerto Ethernet 2.5 Gigabit (2500 Mbps)", con));
        componentes.add(crearComponente("Ethernet 5 Gigabit", "Puerto Ethernet 5 Gigabit (5000 Mbps)", con));
        componentes.add(crearComponente("Ethernet 10 Gigabit", "Puerto Ethernet 10 Gigabit (10000 Mbps)", con));
        componentes.add(crearComponente("Ethernet 100Mbps", "Puerto Ethernet Fast Ethernet 10/100", con));

        // NFC / Otras tecnologías
        componentes.add(crearComponente("NFC", "Near Field Communication (NFC)", con));
        componentes.add(crearComponente("Lector de Huella Digital", "Lector biométrico de huella digital", con));

        // ==================== BATERÍA ====================
        // Laptop - Alta capacidad
        componentes.add(crearComponente("Batería 99Wh Li-Polymer", "Batería litio-polímero 99Wh (máximo permitido en aviones)", bat));
        componentes.add(crearComponente("Batería 90Wh Li-ion", "Batería litio-ion 90Wh", bat));
        componentes.add(crearComponente("Batería 86Wh Li-ion", "Batería litio-ion 86Wh", bat));
        componentes.add(crearComponente("Batería 80Wh Li-ion", "Batería litio-ion 80Wh", bat));

        // Laptop - Capacidad media
        componentes.add(crearComponente("Batería 76Wh Li-ion", "Batería litio-ion 76Wh", bat));
        componentes.add(crearComponente("Batería 70Wh Li-ion", "Batería litio-ion 70Wh", bat));
        componentes.add(crearComponente("Batería 65Wh Li-ion", "Batería litio-ion 65Wh", bat));
        componentes.add(crearComponente("Batería 60Wh Li-ion", "Batería litio-ion 60Wh", bat));
        componentes.add(crearComponente("Batería 56Wh Li-ion", "Batería litio-ion 56Wh", bat));
        componentes.add(crearComponente("Batería 52Wh Li-ion", "Batería litio-ion 52Wh", bat));

        // Laptop - Capacidad estándar
        componentes.add(crearComponente("Batería 48Wh Li-ion", "Batería litio-ion 48Wh", bat));
        componentes.add(crearComponente("Batería 45Wh Li-ion", "Batería litio-ion 45Wh", bat));
        componentes.add(crearComponente("Batería 42Wh Li-ion", "Batería litio-ion 42Wh", bat));
        componentes.add(crearComponente("Batería 40Wh Li-ion", "Batería litio-ion 40Wh", bat));
        componentes.add(crearComponente("Batería 37Wh Li-ion", "Batería litio-ion 37Wh", bat));

        // ==================== PUERTOS ====================
        // USB
        componentes.add(crearComponente("Puerto USB 4.0", "Puerto USB 4.0 (hasta 40 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.2 Gen 2x2", "Puerto USB 3.2 Gen 2x2 (20 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.2 Gen 2", "Puerto USB 3.2 Gen 2 (10 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.2 Gen 1", "Puerto USB 3.2 Gen 1 (5 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.1 Gen 2", "Puerto USB 3.1 Gen 2 (10 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.1 Gen 1", "Puerto USB 3.1 Gen 1 (5 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 3.0", "Puerto USB 3.0 (5 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB 2.0", "Puerto USB 2.0 (480 Mbps)", puertos));

        // USB Type-C
        componentes.add(crearComponente("Puerto USB-C 3.2 Gen 2", "Puerto USB Type-C 3.2 Gen 2 (10 Gbps)", puertos));
        componentes.add(crearComponente("Puerto USB-C con PD 100W", "Puerto USB Type-C con Power Delivery 100W", puertos));
        componentes.add(crearComponente("Puerto USB-C con DP Alt Mode", "Puerto USB Type-C con DisplayPort Alt Mode", puertos));

        // Thunderbolt
        componentes.add(crearComponente("Puerto Thunderbolt 4", "Puerto Thunderbolt 4 (40 Gbps, USB4)", puertos));
        componentes.add(crearComponente("Puerto Thunderbolt 3", "Puerto Thunderbolt 3 (40 Gbps)", puertos));

        // Video
        componentes.add(crearComponente("Puerto HDMI 2.1", "Puerto HDMI versión 2.1 (48 Gbps, 8K@60Hz)", puertos));
        componentes.add(crearComponente("Puerto HDMI 2.0", "Puerto HDMI versión 2.0 (18 Gbps, 4K@60Hz)", puertos));
        componentes.add(crearComponente("Puerto HDMI 1.4", "Puerto HDMI versión 1.4 (4K@30Hz)", puertos));
        componentes.add(crearComponente("Puerto DisplayPort 2.1", "Puerto DisplayPort versión 2.1 (80 Gbps)", puertos));
        componentes.add(crearComponente("Puerto DisplayPort 1.4", "Puerto DisplayPort versión 1.4 (32.4 Gbps, 8K@60Hz)", puertos));
        componentes.add(crearComponente("Puerto DisplayPort 1.2", "Puerto DisplayPort versión 1.2 (4K@60Hz)", puertos));
        componentes.add(crearComponente("Puerto Mini DisplayPort", "Puerto Mini DisplayPort", puertos));
        componentes.add(crearComponente("Puerto VGA", "Puerto VGA (D-Sub 15 pines)", puertos));
        componentes.add(crearComponente("Puerto DVI-D", "Puerto DVI-D (Digital)", puertos));

        // Audio
        componentes.add(crearComponente("Puerto Audio 3.5mm Combo", "Puerto de audio combo 3.5mm (auriculares/micrófono)", puertos));
        componentes.add(crearComponente("Puerto Audio 3.5mm Auriculares", "Puerto de audio 3.5mm solo auriculares", puertos));
        componentes.add(crearComponente("Puerto Audio 3.5mm Micrófono", "Puerto de audio 3.5mm solo micrófono", puertos));
        componentes.add(crearComponente("Puerto Audio Óptico", "Puerto de audio óptico S/PDIF", puertos));

        // Otros puertos
        componentes.add(crearComponente("Puerto Ethernet RJ-45", "Puerto Ethernet RJ-45", puertos));
        componentes.add(crearComponente("Lector de Tarjetas SD/SDXC", "Lector de tarjetas SD/SDXC", puertos));
        componentes.add(crearComponente("Lector de Tarjetas microSD", "Lector de tarjetas microSD", puertos));
        componentes.add(crearComponente("Puerto Serial RS-232", "Puerto serial RS-232 (COM)", puertos));
        componentes.add(crearComponente("Puerto Paralelo", "Puerto paralelo LPT (Legacy)", puertos));
        componentes.add(crearComponente("Puerto PS/2 Combo", "Puerto PS/2 combo teclado/mouse", puertos));
        componentes.add(crearComponente("Kensington Lock Slot", "Ranura de seguridad Kensington Lock", puertos));

        // ==================== ENERGÍA ====================
        // Fuentes de poder Desktop - Alta potencia
        componentes.add(crearComponente("Fuente de Poder 1600W 80+ Titanium", "Fuente de poder 1600W certificación 80+ Titanium", ene));
        componentes.add(crearComponente("Fuente de Poder 1200W 80+ Platinum", "Fuente de poder 1200W certificación 80+ Platinum", ene));
        componentes.add(crearComponente("Fuente de Poder 1000W 80+ Gold", "Fuente de poder 1000W certificación 80+ Gold", ene));
        componentes.add(crearComponente("Fuente de Poder 850W 80+ Gold", "Fuente de poder 850W certificación 80+ Gold", ene));
        componentes.add(crearComponente("Fuente de Poder 750W 80+ Gold", "Fuente de poder 750W certificación 80+ Gold", ene));

        // Fuentes de poder Desktop - Media potencia
        componentes.add(crearComponente("Fuente de Poder 700W 80+ Bronze", "Fuente de poder 700W certificación 80+ Bronze", ene));
        componentes.add(crearComponente("Fuente de Poder 650W 80+ Bronze", "Fuente de poder 650W certificación 80+ Bronze", ene));
        componentes.add(crearComponente("Fuente de Poder 600W 80+ Bronze", "Fuente de poder 600W certificación 80+ Bronze", ene));
        componentes.add(crearComponente("Fuente de Poder 550W 80+ Bronze", "Fuente de poder 550W certificación 80+ Bronze", ene));
        componentes.add(crearComponente("Fuente de Poder 500W 80+ Bronze", "Fuente de poder 500W certificación 80+ Bronze", ene));
        componentes.add(crearComponente("Fuente de Poder 450W 80+ Bronze", "Fuente de poder 450W certificación 80+ Bronze", ene));

        // Fuentes de poder Desktop - Básicas
        componentes.add(crearComponente("Fuente de Poder 400W", "Fuente de poder 400W estándar", ene));
        componentes.add(crearComponente("Fuente de Poder 350W", "Fuente de poder 350W estándar", ene));

        // Fuentes modulares
        componentes.add(crearComponente("Fuente de Poder 850W 80+ Gold Modular", "Fuente de poder 850W 80+ Gold totalmente modular", ene));
        componentes.add(crearComponente("Fuente de Poder 750W 80+ Gold Semi-Modular", "Fuente de poder 750W 80+ Gold semi-modular", ene));

        // Cargadores Laptop - Alta potencia
        componentes.add(crearComponente("Cargador 240W", "Cargador AC/DC 240W para laptops gaming", ene));
        componentes.add(crearComponente("Cargador 230W", "Cargador AC/DC 230W para laptops gaming", ene));
        componentes.add(crearComponente("Cargador 180W", "Cargador AC/DC 180W estándar", ene));
        componentes.add(crearComponente("Cargador 150W", "Cargador AC/DC 150W estándar", ene));
        componentes.add(crearComponente("Cargador 135W", "Cargador AC/DC 135W estándar", ene));
        componentes.add(crearComponente("Cargador 120W", "Cargador AC/DC 120W estándar", ene));

        // Cargadores Laptop - Media potencia
        componentes.add(crearComponente("Cargador 90W", "Cargador AC/DC 90W estándar", ene));
        componentes.add(crearComponente("Cargador 65W", "Cargador AC/DC 65W estándar", ene));
        componentes.add(crearComponente("Cargador 45W", "Cargador AC/DC 45W ultrabooks", ene));

        // Cargadores USB-C PD
        componentes.add(crearComponente("Cargador USB-C PD 100W", "Cargador USB-C Power Delivery 100W", ene));
        componentes.add(crearComponente("Cargador USB-C PD 65W", "Cargador USB-C Power Delivery 65W", ene));
        componentes.add(crearComponente("Cargador USB-C PD 45W", "Cargador USB-C Power Delivery 45W", ene));
        componentes.add(crearComponente("Cargador USB-C PD 30W", "Cargador USB-C Power Delivery 30W", ene));

        // UPS (Sistemas de alimentación ininterrumpida)
        componentes.add(crearComponente("UPS 10000VA Online", "UPS 10000VA doble conversión online", ene));
        componentes.add(crearComponente("UPS 6000VA Online", "UPS 6000VA doble conversión online", ene));
        componentes.add(crearComponente("UPS 3000VA Online", "UPS 3000VA doble conversión online", ene));
        componentes.add(crearComponente("UPS 2200VA Interactivo", "UPS 2200VA línea interactiva", ene));
        componentes.add(crearComponente("UPS 1500VA Interactivo", "UPS 1500VA línea interactiva", ene));
        componentes.add(crearComponente("UPS 1000VA Interactivo", "UPS 1000VA línea interactiva", ene));
        componentes.add(crearComponente("UPS 750VA Standby", "UPS 750VA standby básico", ene));
        componentes.add(crearComponente("UPS 600VA Standby", "UPS 600VA standby básico", ene));

        // PDU (Power Distribution Unit - Servidores)
        componentes.add(crearComponente("PDU Rack 16 Tomas", "PDU para rack 16 tomas administrable", ene));
        componentes.add(crearComponente("PDU Rack 8 Tomas", "PDU para rack 8 tomas básico", ene));

        // ==================== TARJETAS MADRE ====================
        // ASUS - Intel Z790 (13va/14va Gen)
        componentes.add(crearComponente("ASUS ROG MAXIMUS Z790 HERO", "Motherboard ASUS ROG MAXIMUS Z790 HERO ATX", tmadre));
        componentes.add(crearComponente("ASUS ROG STRIX Z790-E GAMING", "Motherboard ASUS ROG STRIX Z790-E GAMING ATX", tmadre));
        componentes.add(crearComponente("ASUS TUF Gaming Z790-PLUS", "Motherboard ASUS TUF Gaming Z790-PLUS ATX", tmadre));
        componentes.add(crearComponente("ASUS Prime Z790-P", "Motherboard ASUS Prime Z790-P ATX", tmadre));

        // ASUS - Intel B760/B660 (12va/13va Gen)
        componentes.add(crearComponente("ASUS ROG STRIX B760-F GAMING", "Motherboard ASUS ROG STRIX B760-F GAMING ATX", tmadre));
        componentes.add(crearComponente("ASUS TUF Gaming B660M-PLUS", "Motherboard ASUS TUF Gaming B660M-PLUS Micro-ATX", tmadre));
        componentes.add(crearComponente("ASUS Prime B660M-A", "Motherboard ASUS Prime B660M-A Micro-ATX", tmadre));

        // ASUS - AMD X670E/B650 (Ryzen 7000)
        componentes.add(crearComponente("ASUS ROG CROSSHAIR X670E HERO", "Motherboard ASUS ROG CROSSHAIR X670E HERO ATX", tmadre));
        componentes.add(crearComponente("ASUS ROG STRIX X670E-E GAMING", "Motherboard ASUS ROG STRIX X670E-E GAMING ATX", tmadre));
        componentes.add(crearComponente("ASUS TUF Gaming B650-PLUS", "Motherboard ASUS TUF Gaming B650-PLUS ATX", tmadre));
        componentes.add(crearComponente("ASUS Prime B650M-A", "Motherboard ASUS Prime B650M-A Micro-ATX", tmadre));

        // ASUS - AMD X570/B550 (Ryzen 5000)
        componentes.add(crearComponente("ASUS ROG STRIX X570-E GAMING", "Motherboard ASUS ROG STRIX X570-E GAMING ATX", tmadre));
        componentes.add(crearComponente("ASUS ROG STRIX B550-F GAMING", "Motherboard ASUS ROG STRIX B550-F GAMING ATX", tmadre));
        componentes.add(crearComponente("ASUS TUF Gaming B550M-PLUS", "Motherboard ASUS TUF Gaming B550M-PLUS Micro-ATX", tmadre));
        componentes.add(crearComponente("ASUS Prime B550M-A", "Motherboard ASUS Prime B550M-A Micro-ATX", tmadre));

        // MSI - Intel Z790/B760
        componentes.add(crearComponente("MSI MEG Z790 ACE", "Motherboard MSI MEG Z790 ACE ATX", tmadre));
        componentes.add(crearComponente("MSI MPG Z790 Carbon WiFi", "Motherboard MSI MPG Z790 Carbon WiFi ATX", tmadre));
        componentes.add(crearComponente("MSI MAG Z790 Tomahawk", "Motherboard MSI MAG Z790 Tomahawk ATX", tmadre));
        componentes.add(crearComponente("MSI MAG B760M Mortar WiFi", "Motherboard MSI MAG B760M Mortar WiFi Micro-ATX", tmadre));
        componentes.add(crearComponente("MSI PRO B660M-A", "Motherboard MSI PRO B660M-A Micro-ATX", tmadre));

        // MSI - AMD X670E/B650
        componentes.add(crearComponente("MSI MEG X670E ACE", "Motherboard MSI MEG X670E ACE ATX", tmadre));
        componentes.add(crearComponente("MSI MPG X670E Carbon WiFi", "Motherboard MSI MPG X670E Carbon WiFi ATX", tmadre));
        componentes.add(crearComponente("MSI MAG B650 Tomahawk WiFi", "Motherboard MSI MAG B650 Tomahawk WiFi ATX", tmadre));
        componentes.add(crearComponente("MSI PRO B650M-A", "Motherboard MSI PRO B650M-A Micro-ATX", tmadre));

        // MSI - AMD X570/B550
        componentes.add(crearComponente("MSI MEG X570 UNIFY", "Motherboard MSI MEG X570 UNIFY ATX", tmadre));
        componentes.add(crearComponente("MSI MPG B550 Gaming Plus", "Motherboard MSI MPG B550 Gaming Plus ATX", tmadre));
        componentes.add(crearComponente("MSI MAG B550M Mortar WiFi", "Motherboard MSI MAG B550M Mortar WiFi Micro-ATX", tmadre));
        componentes.add(crearComponente("MSI PRO B450M-A MAX", "Motherboard MSI PRO B450M-A MAX Micro-ATX", tmadre));

        // Gigabyte - Intel Z790/B760
        componentes.add(crearComponente("Gigabyte Z790 AORUS MASTER", "Motherboard Gigabyte Z790 AORUS MASTER ATX", tmadre));
        componentes.add(crearComponente("Gigabyte Z790 AORUS ELITE", "Motherboard Gigabyte Z790 AORUS ELITE ATX", tmadre));
        componentes.add(crearComponente("Gigabyte B760M DS3H", "Motherboard Gigabyte B760M DS3H Micro-ATX", tmadre));
        componentes.add(crearComponente("Gigabyte H610M H", "Motherboard Gigabyte H610M H Micro-ATX", tmadre));

        // Gigabyte - AMD X670E/B650
        componentes.add(crearComponente("Gigabyte X670E AORUS MASTER", "Motherboard Gigabyte X670E AORUS MASTER ATX", tmadre));
        componentes.add(crearComponente("Gigabyte B650 AORUS ELITE", "Motherboard Gigabyte B650 AORUS ELITE ATX", tmadre));
        componentes.add(crearComponente("Gigabyte B650M DS3H", "Motherboard Gigabyte B650M DS3H Micro-ATX", tmadre));

        // Gigabyte - AMD X570/B550
        componentes.add(crearComponente("Gigabyte X570 AORUS MASTER", "Motherboard Gigabyte X570 AORUS MASTER ATX", tmadre));
        componentes.add(crearComponente("Gigabyte B550 AORUS ELITE V2", "Motherboard Gigabyte B550 AORUS ELITE V2 ATX", tmadre));
        componentes.add(crearComponente("Gigabyte B550M DS3H", "Motherboard Gigabyte B550M DS3H Micro-ATX", tmadre));

        // ASRock - Intel/AMD
        componentes.add(crearComponente("ASRock Z790 Taichi", "Motherboard ASRock Z790 Taichi ATX", tmadre));
        componentes.add(crearComponente("ASRock B650E Steel Legend", "Motherboard ASRock B650E Steel Legend ATX", tmadre));
        componentes.add(crearComponente("ASRock B550 Phantom Gaming 4", "Motherboard ASRock B550 Phantom Gaming 4 ATX", tmadre));
        componentes.add(crearComponente("ASRock B450M Steel Legend", "Motherboard ASRock B450M Steel Legend Micro-ATX", tmadre));
        componentes.add(crearComponente("ASRock H610M-HDV", "Motherboard ASRock H610M-HDV Micro-ATX", tmadre));

        // Motherboards Servidor
        componentes.add(crearComponente("ASUS WS C621E SAGE", "Motherboard ASUS WS C621E SAGE (Xeon, Dual Socket)", tmadre));
        componentes.add(crearComponente("Supermicro X12DPi-N6", "Motherboard Supermicro X12DPi-N6 (Xeon, Dual Socket)", tmadre));
        componentes.add(crearComponente("ASRock Rack ROMED8-2T", "Motherboard ASRock Rack ROMED8-2T (EPYC)", tmadre));

        // ==================== IMPRESIÓN ====================
        // Impresoras Láser Monocromáticas
        componentes.add(crearComponente("Impresora Láser Monocromática 50ppm", "Impresora láser monocromática 50 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Monocromática 40ppm", "Impresora láser monocromática 40 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Monocromática 30ppm", "Impresora láser monocromática 30 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Monocromática 20ppm", "Impresora láser monocromática 20 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Monocromática 18ppm", "Impresora láser monocromática 18 páginas por minuto", imp));

        // Impresoras Láser Color
        componentes.add(crearComponente("Impresora Láser Color 35ppm", "Impresora láser a color 35 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Color 27ppm", "Impresora láser a color 27 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Color 20ppm", "Impresora láser a color 20 páginas por minuto", imp));
        componentes.add(crearComponente("Impresora Láser Color 15ppm", "Impresora láser a color 15 páginas por minuto", imp));

        // Impresoras Inyección de Tinta
        componentes.add(crearComponente("Impresora Inyección Tinta Color", "Impresora inyección de tinta a color estándar", imp));
        componentes.add(crearComponente("Impresora Inyección Tinta Fotográfica", "Impresora inyección de tinta fotográfica profesional", imp));
        componentes.add(crearComponente("Impresora Inyección Tinta A3", "Impresora inyección de tinta formato A3", imp));
        componentes.add(crearComponente("Impresora Inyección Tinta Epson EcoTank", "Impresora Epson EcoTank con tanque de tinta", imp));

        // Multifuncionales Láser Monocromáticas
        componentes.add(crearComponente("Multifuncional Láser Mono 40ppm", "Multifuncional láser monocromática 40ppm (imprime/copia/escanea)", imp));
        componentes.add(crearComponente("Multifuncional Láser Mono 30ppm", "Multifuncional láser monocromática 30ppm (imprime/copia/escanea)", imp));
        componentes.add(crearComponente("Multifuncional Láser Mono 20ppm", "Multifuncional láser monocromática 20ppm (imprime/copia/escanea)", imp));

        // Multifuncionales Láser Color
        componentes.add(crearComponente("Multifuncional Láser Color 30ppm", "Multifuncional láser a color 30ppm (imprime/copia/escanea)", imp));
        componentes.add(crearComponente("Multifuncional Láser Color 24ppm", "Multifuncional láser a color 24ppm (imprime/copia/escanea)", imp));
        componentes.add(crearComponente("Multifuncional Láser Color 18ppm", "Multifuncional láser a color 18ppm (imprime/copia/escanea)", imp));

        // Multifuncionales Inyección
        componentes.add(crearComponente("Multifuncional Inyección Color", "Multifuncional inyección de tinta a color (imprime/copia/escanea)", imp));
        componentes.add(crearComponente("Multifuncional Inyección con ADF", "Multifuncional inyección con alimentador automático de documentos", imp));
        componentes.add(crearComponente("Multifuncional Inyección con Fax", "Multifuncional inyección con capacidad de fax", imp));

        // Características de Impresión
        componentes.add(crearComponente("Impresión Duplex Automático", "Función de impresión doble cara automática", imp));
        componentes.add(crearComponente("Impresión WiFi", "Capacidad de impresión inalámbrica WiFi", imp));
        componentes.add(crearComponente("Impresión Ethernet", "Capacidad de impresión por red Ethernet", imp));
        componentes.add(crearComponente("Impresión NFC", "Capacidad de impresión mediante NFC", imp));
        componentes.add(crearComponente("Resolución 4800x1200 dpi", "Resolución de impresión 4800x1200 dpi (fotográfica)", imp));
        componentes.add(crearComponente("Resolución 2400x600 dpi", "Resolución de impresión 2400x600 dpi", imp));
        componentes.add(crearComponente("Resolución 1200x1200 dpi", "Resolución de impresión 1200x1200 dpi", imp));
        componentes.add(crearComponente("Resolución 600x600 dpi", "Resolución de impresión 600x600 dpi", imp));

        // Escáneres
        componentes.add(crearComponente("Escáner Plano A4", "Escáner de cama plana formato A4", imp));
        componentes.add(crearComponente("Escáner con ADF", "Escáner con alimentador automático de documentos", imp));
        componentes.add(crearComponente("Escáner de Alta Velocidad", "Escáner de documentos de alta velocidad (60 ppm)", imp));

        // ==================== RED ====================
        // Switches No Administrables (Unmanaged)
        componentes.add(crearComponente("Switch 5 Puertos Gigabit", "Switch no administrable 5 puertos Gigabit", red));
        componentes.add(crearComponente("Switch 8 Puertos Gigabit", "Switch no administrable 8 puertos Gigabit", red));
        componentes.add(crearComponente("Switch 16 Puertos Gigabit", "Switch no administrable 16 puertos Gigabit", red));
        componentes.add(crearComponente("Switch 24 Puertos Gigabit", "Switch no administrable 24 puertos Gigabit", red));

        // Switches Administrables (Managed)
        componentes.add(crearComponente("Switch 24 Puertos Gigabit Administrable", "Switch administrable 24 puertos Gigabit con VLAN", red));
        componentes.add(crearComponente("Switch 48 Puertos Gigabit Administrable", "Switch administrable 48 puertos Gigabit con VLAN", red));
        componentes.add(crearComponente("Switch 24 Puertos 2.5Gb Administrable", "Switch administrable 24 puertos 2.5 Gigabit", red));
        componentes.add(crearComponente("Switch 48 Puertos 10Gb SFP+", "Switch administrable 48 puertos 10 Gigabit SFP+", red));

        // Switches PoE (Power over Ethernet)
        componentes.add(crearComponente("Switch 8 Puertos PoE 802.3af", "Switch 8 puertos con PoE 802.3af (15.4W por puerto)", red));
        componentes.add(crearComponente("Switch 16 Puertos PoE+ 802.3at", "Switch 16 puertos con PoE+ 802.3at (30W por puerto)", red));
        componentes.add(crearComponente("Switch 24 Puertos PoE+ 802.3at", "Switch 24 puertos con PoE+ 802.3at (30W por puerto)", red));
        componentes.add(crearComponente("Switch 48 Puertos PoE+ 802.3at", "Switch 48 puertos con PoE+ 802.3at (30W por puerto)", red));
        componentes.add(crearComponente("Switch 24 Puertos PoE++ 802.3bt", "Switch 24 puertos con PoE++ 802.3bt (60W por puerto)", red));

        // Routers Empresariales
        componentes.add(crearComponente("Router Empresarial Dual WAN", "Router empresarial con dual WAN para balanceo de carga", red));
        componentes.add(crearComponente("Router VPN Gigabit", "Router VPN con throughput Gigabit", red));
        componentes.add(crearComponente("Router Load Balancer 4 WAN", "Router con balanceo de carga 4 WAN", red));

        // Routers WiFi Residenciales/SOHO
        componentes.add(crearComponente("Router WiFi 6 AX1800", "Router inalámbrico WiFi 6 AX1800 (1800 Mbps)", red));
        componentes.add(crearComponente("Router WiFi 6 AX3000", "Router inalámbrico WiFi 6 AX3000 (3000 Mbps)", red));
        componentes.add(crearComponente("Router WiFi 6 AX5400", "Router inalámbrico WiFi 6 AX5400 (5400 Mbps)", red));
        componentes.add(crearComponente("Router WiFi 6E AX5400", "Router inalámbrico WiFi 6E AX5400 con banda 6GHz", red));
        componentes.add(crearComponente("Router WiFi 6E AX7800", "Router inalámbrico WiFi 6E AX7800 tri-banda", red));
        componentes.add(crearComponente("Router WiFi Mesh Sistema 3 Nodos", "Sistema WiFi Mesh 3 nodos para cobertura total", red));

        // Access Points (Puntos de Acceso)
        componentes.add(crearComponente("Access Point WiFi 5 AC1750", "Punto de acceso WiFi 5 AC1750", red));
        componentes.add(crearComponente("Access Point WiFi 6 AX3000", "Punto de acceso WiFi 6 AX3000", red));
        componentes.add(crearComponente("Access Point WiFi 6E AX5400", "Punto de acceso WiFi 6E AX5400", red));
        componentes.add(crearComponente("Access Point WiFi 6 Ceiling Mount", "Punto de acceso WiFi 6 montaje en techo (PoE)", red));
        componentes.add(crearComponente("Access Point WiFi 6 Outdoor", "Punto de acceso WiFi 6 para exteriores (IP67)", red));

        // Firewalls y Seguridad
        componentes.add(crearComponente("Firewall UTM 500Mbps", "Firewall UTM con throughput 500 Mbps", red));
        componentes.add(crearComponente("Firewall UTM 1Gbps", "Firewall UTM con throughput 1 Gbps", red));
        componentes.add(crearComponente("Firewall Next-Gen 2Gbps", "Firewall de próxima generación con throughput 2 Gbps", red));
        componentes.add(crearComponente("Firewall Next-Gen 10Gbps", "Firewall de próxima generación con throughput 10 Gbps", red));

        // Módems y Convertidores
        componentes.add(crearComponente("Modem Cable DOCSIS 3.1", "Modem de cable DOCSIS 3.1 Gigabit", red));
        componentes.add(crearComponente("Convertidor de Medios Gigabit", "Convertidor de medios fibra/cobre Gigabit", red));
        componentes.add(crearComponente("Módulo SFP+ 10Gb SR", "Módulo transceiver SFP+ 10Gb SR (multimodo)", red));
        componentes.add(crearComponente("Módulo SFP+ 10Gb LR", "Módulo transceiver SFP+ 10Gb LR (monomodo)", red));

        // ==================== AUDIO ====================
        componentes.add(crearComponente("Audio HD Realtek ALC897", "Codec de audio HD Realtek ALC897 7.1 canales", audio));
        componentes.add(crearComponente("Audio HD Realtek ALC1220", "Codec de audio HD Realtek ALC1220 premium", audio));
        componentes.add(crearComponente("Audio HD Realtek ALC4080", "Codec de audio HD Realtek ALC4080 flagship", audio));
        componentes.add(crearComponente("Audio Nahimic 3", "Tecnología de audio Nahimic 3 para gaming", audio));
        componentes.add(crearComponente("Audio DTS:X Ultra", "Tecnología de audio DTS:X Ultra surround", audio));
        componentes.add(crearComponente("Tarjeta de Sonido PCIe 5.1", "Tarjeta de sonido PCIe 5.1 canales", audio));
        componentes.add(crearComponente("Tarjeta de Sonido PCIe 7.1", "Tarjeta de sonido PCIe 7.1 canales profesional", audio));
        componentes.add(crearComponente("Altavoces Estéreo 2.0", "Altavoces estéreo 2.0 integrados", audio));
        componentes.add(crearComponente("Altavoces Estéreo con Subwoofer 2.1", "Sistema de altavoces 2.1 con subwoofer", audio));
        componentes.add(crearComponente("Micrófono Array Dual", "Micrófono array dual con cancelación de ruido", audio));
        componentes.add(crearComponente("Webcam HD 720p", "Cámara web HD 720p integrada", audio));
        componentes.add(crearComponente("Webcam Full HD 1080p", "Cámara web Full HD 1080p con mic dual", audio));
        componentes.add(crearComponente("Webcam 2K con Windows Hello", "Cámara web 2K con reconocimiento facial Windows Hello", audio));

        // ==================== ENFRIAMIENTO ====================
        componentes.add(crearComponente("Ventilador CPU Stock Intel", "Ventilador stock Intel para procesadores non-K", enfriamiento));
        componentes.add(crearComponente("Ventilador CPU Stock AMD Wraith", "Ventilador stock AMD Wraith Stealth/Prism", enfriamiento));
        componentes.add(crearComponente("Cooler CPU Torre Básico", "Cooler de torre básico 120mm", enfriamiento));
        componentes.add(crearComponente("Cooler CPU Torre 120mm", "Cooler de torre 120mm (TDP 150W)", enfriamiento));
        componentes.add(crearComponente("Cooler CPU Torre Dual 140mm", "Cooler de torre dual 140mm (TDP 220W)", enfriamiento));
        componentes.add(crearComponente("Cooler CPU AIO 120mm", "Cooler líquido AIO 120mm", enfriamiento));
        componentes.add(crearComponente("Cooler CPU AIO 240mm", "Cooler líquido AIO 240mm (TDP 250W)", enfriamiento));
        componentes.add(crearComponente("Cooler CPU AIO 280mm", "Cooler líquido AIO 280mm (TDP 280W)", enfriamiento));
        componentes.add(crearComponente("Cooler CPU AIO 360mm", "Cooler líquido AIO 360mm (TDP 350W)", enfriamiento));
        componentes.add(crearComponente("Ventilador Case 120mm", "Ventilador de gabinete 120mm", enfriamiento));
        componentes.add(crearComponente("Ventilador Case 140mm", "Ventilador de gabinete 140mm", enfriamiento));
        componentes.add(crearComponente("Ventilador Case 120mm RGB", "Ventilador de gabinete 120mm con iluminación RGB", enfriamiento));
        componentes.add(crearComponente("Sistema de Refrigeración Pasiva", "Sistema de enfriamiento pasivo sin ventilador", enfriamiento));

        // ==================== CASE/GABINETE ====================
        componentes.add(crearComponente("Case Mini-ITX", "Gabinete Mini-ITX compacto", case_gabinete));
        componentes.add(crearComponente("Case Micro-ATX", "Gabinete Micro-ATX", case_gabinete));
        componentes.add(crearComponente("Case ATX Mid Tower", "Gabinete ATX Mid Tower", case_gabinete));
        componentes.add(crearComponente("Case ATX Full Tower", "Gabinete ATX Full Tower", case_gabinete));
        componentes.add(crearComponente("Case ATX Mid Tower RGB", "Gabinete ATX Mid Tower con panel de vidrio templado y RGB", case_gabinete));
        componentes.add(crearComponente("Case Gaming RGB", "Gabinete gaming con iluminación RGB y ventilación frontal", case_gabinete));
        componentes.add(crearComponente("Rack 19\" 42U", "Rack para servidores 19\" 42U", case_gabinete));
        componentes.add(crearComponente("Rack 19\" 24U", "Rack para servidores 19\" 24U", case_gabinete));
        componentes.add(crearComponente("Rack 19\" 12U", "Rack para servidores 19\" 12U", case_gabinete));
        componentes.add(crearComponente("Chasis Servidor 1U", "Chasis de servidor formato 1U rack mount", case_gabinete));
        componentes.add(crearComponente("Chasis Servidor 2U", "Chasis de servidor formato 2U rack mount", case_gabinete));
        componentes.add(crearComponente("Chasis Servidor 4U", "Chasis de servidor formato 4U rack mount", case_gabinete));

        // ==================== SEGURIDAD ====================
        componentes.add(crearComponente("TPM 2.0", "Módulo de plataforma segura TPM 2.0", seguridad));
        componentes.add(crearComponente("Chip de Seguridad T2", "Chip de seguridad Apple T2", seguridad));
        componentes.add(crearComponente("Lector de Huella Dactilar", "Lector biométrico de huella dactilar", seguridad));
        componentes.add(crearComponente("Reconocimiento Facial IR", "Cámara IR para reconocimiento facial (Windows Hello)", seguridad));
        componentes.add(crearComponente("Smart Card Reader", "Lector de tarjetas inteligentes", seguridad));
        componentes.add(crearComponente("Encriptación Hardware AES 256-bit", "Encriptación por hardware AES 256-bit", seguridad));
        componentes.add(crearComponente("BIOS con Secure Boot", "BIOS UEFI con arranque seguro", seguridad));
        componentes.add(crearComponente("Kensington Lock", "Ranura de seguridad Kensington para cable antirrobo", seguridad));

        componentesRepository.saveAll(componentes);
    }

    private Componente crearComponente(String nombre, String descripcion, CategoriaComponente categoria) {
        return Componente.builder()
                .nombreComponente(nombre)
                .descripcionComponente(descripcion)
                .categoriaComponente(categoria)
                .build();
    }

    private CategoriaComponente getCategoria(String nombre) {
        return categoriaComponenteRepository.findByCategoriaComponente(nombre)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada: " + nombre));
    }
}
