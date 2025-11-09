package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.common.enums.TipoRecurso;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.servidores.domain.Recurso;
import pe.edu.unasam.activos.modules.servidores.repository.RecursoRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Carga los recursos específicos disponibles para asignar a servidores.
 * Estos son valores concretos que se pueden medir/asignar.
 */
@Component
@Order(25)
@RequiredArgsConstructor
public class RecursosDataLoader extends AbstractDataLoader {

    private final RecursoRepository recursoRepository;

    @Override
    protected String getLoaderName() {
        return "Recursos de Servidores";
    }

    @Override
    protected boolean shouldLoad() {
        return recursoRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        List<Recurso> recursos = new ArrayList<>();

        // ============== PROCESADORES (CPU) ==============
        // Intel Xeon - Scalable Gen 4 (Sapphire Rapids)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Platinum 8480+")
                .descripcionRecurso("Procesador Intel Xeon Platinum 8480+ (56 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Gold 6438Y+")
                .descripcionRecurso("Procesador Intel Xeon Gold 6438Y+ (32 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Silver 4410Y")
                .descripcionRecurso("Procesador Intel Xeon Silver 4410Y (12 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Intel Xeon - Scalable Gen 3 (Ice Lake)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Platinum 8380")
                .descripcionRecurso("Procesador Intel Xeon Platinum 8380 (40 núcleos, 2.3GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Gold 6338")
                .descripcionRecurso("Procesador Intel Xeon Gold 6338 (32 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Gold 6330")
                .descripcionRecurso("Procesador Intel Xeon Gold 6330 (28 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Silver 4316")
                .descripcionRecurso("Procesador Intel Xeon Silver 4316 (20 núcleos, 2.3GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Silver 4309Y")
                .descripcionRecurso("Procesador Intel Xeon Silver 4309Y (8 núcleos, 2.8GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Intel Xeon - Scalable Gen 2 (Cascade Lake)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Gold 6248R")
                .descripcionRecurso("Procesador Intel Xeon Gold 6248R (24 núcleos, 3.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Gold 6238R")
                .descripcionRecurso("Procesador Intel Xeon Gold 6238R (28 núcleos, 2.2GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Silver 4214")
                .descripcionRecurso("Procesador Intel Xeon Silver 4214 (12 núcleos, 2.2GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon Silver 4210")
                .descripcionRecurso("Procesador Intel Xeon Silver 4210 (10 núcleos, 2.2GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Intel Xeon - Entry Level (E-series)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon E-2388G")
                .descripcionRecurso("Procesador Intel Xeon E-2388G (8 núcleos, 3.2GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon E-2378G")
                .descripcionRecurso("Procesador Intel Xeon E-2378G (8 núcleos, 2.8GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon E-2336")
                .descripcionRecurso("Procesador Intel Xeon E-2336 (6 núcleos, 2.9GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Xeon E-2314")
                .descripcionRecurso("Procesador Intel Xeon E-2314 (4 núcleos, 2.8GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // AMD EPYC - Serie 9004 (Genoa, Zen 4)
        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 9654")
                .descripcionRecurso("Procesador AMD EPYC 9654 (96 núcleos, 2.4GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 9554")
                .descripcionRecurso("Procesador AMD EPYC 9554 (64 núcleos, 3.1GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 9374F")
                .descripcionRecurso("Procesador AMD EPYC 9374F (32 núcleos, 3.85GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 9254")
                .descripcionRecurso("Procesador AMD EPYC 9254 (24 núcleos, 2.9GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // AMD EPYC - Serie 7003 (Milan, Zen 3)
        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7763")
                .descripcionRecurso("Procesador AMD EPYC 7763 (64 núcleos, 2.45GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7713")
                .descripcionRecurso("Procesador AMD EPYC 7713 (64 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7543")
                .descripcionRecurso("Procesador AMD EPYC 7543 (32 núcleos, 2.8GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7443")
                .descripcionRecurso("Procesador AMD EPYC 7443 (24 núcleos, 2.85GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7313")
                .descripcionRecurso("Procesador AMD EPYC 7313 (16 núcleos, 3.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // AMD EPYC - Serie 7002 (Rome, Zen 2)
        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7742")
                .descripcionRecurso("Procesador AMD EPYC 7742 (64 núcleos, 2.25GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7642")
                .descripcionRecurso("Procesador AMD EPYC 7642 (48 núcleos, 2.3GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7542")
                .descripcionRecurso("Procesador AMD EPYC 7542 (32 núcleos, 2.9GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD EPYC 7302")
                .descripcionRecurso("Procesador AMD EPYC 7302 (16 núcleos, 3.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Intel Core (para servidores pequeños)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Core i9-13900")
                .descripcionRecurso("Procesador Intel Core i9-13900 (24 núcleos, 2.0GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Core i7-13700")
                .descripcionRecurso("Procesador Intel Core i7-13700 (16 núcleos, 2.1GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel Core i5-13600")
                .descripcionRecurso("Procesador Intel Core i5-13600 (14 núcleos, 2.7GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // AMD Ryzen (para servidores pequeños)
        recursos.add(Recurso.builder()
                .nombreRecurso("AMD Ryzen 9 7950X")
                .descripcionRecurso("Procesador AMD Ryzen 9 7950X (16 núcleos, 4.5GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD Ryzen 9 5950X")
                .descripcionRecurso("Procesador AMD Ryzen 9 5950X (16 núcleos, 3.4GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AMD Ryzen 7 7700X")
                .descripcionRecurso("Procesador AMD Ryzen 7 7700X (8 núcleos, 4.5GHz base)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // ============== MEMORIA RAM ==============
        // DDR5 ECC (Servidores modernos)
        recursos.add(Recurso.builder()
                .nombreRecurso("DDR5 ECC 512GB 4800MHz")
                .descripcionRecurso("Memoria RAM DDR5 ECC 512GB 4800MHz (16x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR5 ECC 256GB 4800MHz")
                .descripcionRecurso("Memoria RAM DDR5 ECC 256GB 4800MHz (8x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR5 ECC 128GB 4800MHz")
                .descripcionRecurso("Memoria RAM DDR5 ECC 128GB 4800MHz (4x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR5 ECC 64GB 4800MHz")
                .descripcionRecurso("Memoria RAM DDR5 ECC 64GB 4800MHz (2x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR5 ECC 32GB 4800MHz")
                .descripcionRecurso("Memoria RAM DDR5 ECC 32GB 4800MHz (1x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        // DDR4 ECC (Servidores estándar)
        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 512GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 512GB 3200MHz (16x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 256GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 256GB 3200MHz (8x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 128GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 128GB 3200MHz (4x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 64GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 64GB 3200MHz (2x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 32GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 32GB 3200MHz (2x16GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 16GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 16GB 3200MHz (1x16GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        // DDR4 ECC (Velocidad estándar)
        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 256GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 256GB 2666MHz (8x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 128GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 128GB 2666MHz (4x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 64GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 64GB 2666MHz (2x32GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 32GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 32GB 2666MHz (2x16GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 16GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 16GB 2666MHz (2x8GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 ECC 8GB 2666MHz")
                .descripcionRecurso("Memoria RAM DDR4 ECC 8GB 2666MHz (1x8GB)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        // DDR4 No-ECC (Servidores entrada/workstations)
        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 128GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 128GB 3200MHz (4x32GB, sin ECC)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 64GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 64GB 3200MHz (2x32GB, sin ECC)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("DDR4 32GB 3200MHz")
                .descripcionRecurso("Memoria RAM DDR4 32GB 3200MHz (2x16GB, sin ECC)")
                .tipoRecurso(TipoRecurso.MEMORIA_RAM)
                .build());

        // ============== ALMACENAMIENTO ==============
        // SSD NVMe Enterprise (PCIe Gen 4/5)
        recursos.add(Recurso.builder()
                .nombreRecurso("SSD NVMe 7.68TB Enterprise")
                .descripcionRecurso("SSD NVMe Enterprise 7.68TB PCIe Gen 4 (lectura 7000 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD NVMe 3.84TB Enterprise")
                .descripcionRecurso("SSD NVMe Enterprise 3.84TB PCIe Gen 4 (lectura 7000 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD NVMe 1.92TB Enterprise")
                .descripcionRecurso("SSD NVMe Enterprise 1.92TB PCIe Gen 4 (lectura 7000 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD NVMe 960GB Enterprise")
                .descripcionRecurso("SSD NVMe Enterprise 960GB PCIe Gen 4 (lectura 6800 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD NVMe 480GB Enterprise")
                .descripcionRecurso("SSD NVMe Enterprise 480GB PCIe Gen 4 (lectura 6500 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        // SSD SATA Enterprise
        recursos.add(Recurso.builder()
                .nombreRecurso("SSD SATA 3.84TB Enterprise")
                .descripcionRecurso("SSD SATA Enterprise 3.84TB (lectura 560 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD SATA 1.92TB Enterprise")
                .descripcionRecurso("SSD SATA Enterprise 1.92TB (lectura 560 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD SATA 960GB Enterprise")
                .descripcionRecurso("SSD SATA Enterprise 960GB (lectura 560 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD SATA 480GB Enterprise")
                .descripcionRecurso("SSD SATA Enterprise 480GB (lectura 550 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("SSD SATA 240GB Enterprise")
                .descripcionRecurso("SSD SATA Enterprise 240GB (lectura 540 MB/s)")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        // HDD Enterprise (SAS/SATA)
        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 20TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 20TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 18TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 18TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 16TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 16TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 12TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 12TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 10TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 10TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 8TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 8TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 6TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 6TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 4TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 4TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 2TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 2TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SAS 1TB 7200RPM")
                .descripcionRecurso("Disco duro SAS Enterprise 1TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        // HDD SATA Enterprise
        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SATA 16TB 7200RPM")
                .descripcionRecurso("Disco duro SATA Enterprise 16TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SATA 12TB 7200RPM")
                .descripcionRecurso("Disco duro SATA Enterprise 12TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SATA 8TB 7200RPM")
                .descripcionRecurso("Disco duro SATA Enterprise 8TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SATA 4TB 7200RPM")
                .descripcionRecurso("Disco duro SATA Enterprise 4TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("HDD SATA 2TB 7200RPM")
                .descripcionRecurso("Disco duro SATA Enterprise 2TB 7200RPM")
                .tipoRecurso(TipoRecurso.DISCO_DURO)
                .build());

        // ============== TARJETAS DE RED ==============
        // 10 Gigabit Ethernet
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel X710-DA4 10GbE Quad Port")
                .descripcionRecurso("Tarjeta de red Intel X710 10 Gigabit Ethernet 4 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel X710-DA2 10GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Intel X710 10 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Broadcom BCM57810 10GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Broadcom BCM57810 10 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // 25 Gigabit Ethernet
        recursos.add(Recurso.builder()
                .nombreRecurso("Mellanox ConnectX-5 25GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Mellanox ConnectX-5 25 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel XXV710-DA2 25GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Intel XXV710 25 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // 40 Gigabit Ethernet
        recursos.add(Recurso.builder()
                .nombreRecurso("Mellanox ConnectX-3 40GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Mellanox ConnectX-3 40 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // 100 Gigabit Ethernet
        recursos.add(Recurso.builder()
                .nombreRecurso("Mellanox ConnectX-6 100GbE Single Port")
                .descripcionRecurso("Tarjeta de red Mellanox ConnectX-6 100 Gigabit Ethernet 1 puerto")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Mellanox ConnectX-6 100GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Mellanox ConnectX-6 100 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // Gigabit Ethernet (Básico)
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel I350-T4 1GbE Quad Port")
                .descripcionRecurso("Tarjeta de red Intel I350 Gigabit Ethernet 4 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Intel I350-T2 1GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Intel I350 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Broadcom BCM5720 1GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Broadcom BCM5720 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // 2.5 Gigabit Ethernet
        recursos.add(Recurso.builder()
                .nombreRecurso("Intel I225-LM 2.5GbE Single Port")
                .descripcionRecurso("Tarjeta de red Intel I225 2.5 Gigabit Ethernet 1 puerto")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Realtek RTL8125 2.5GbE Dual Port")
                .descripcionRecurso("Tarjeta de red Realtek RTL8125 2.5 Gigabit Ethernet 2 puertos")
                .tipoRecurso(TipoRecurso.ANCHO_BANDA)
                .build());

        // ============== FUENTES DE PODER ==============
        // Alta capacidad redundante
        recursos.add(Recurso.builder()
                .nombreRecurso("PSU Redundante 2000W 80+ Titanium")
                .descripcionRecurso("Fuente de poder redundante 2000W certificación 80+ Titanium (2+1)")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU Redundante 1600W 80+ Platinum")
                .descripcionRecurso("Fuente de poder redundante 1600W certificación 80+ Platinum (2+1)")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU Redundante 1200W 80+ Platinum")
                .descripcionRecurso("Fuente de poder redundante 1200W certificación 80+ Platinum (1+1)")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU Redundante 1000W 80+ Gold")
                .descripcionRecurso("Fuente de poder redundante 1000W certificación 80+ Gold (1+1)")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU Redundante 800W 80+ Gold")
                .descripcionRecurso("Fuente de poder redundante 800W certificación 80+ Gold (1+1)")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        // Capacidad estándar
        recursos.add(Recurso.builder()
                .nombreRecurso("PSU 750W 80+ Gold")
                .descripcionRecurso("Fuente de poder 750W certificación 80+ Gold")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU 650W 80+ Gold")
                .descripcionRecurso("Fuente de poder 650W certificación 80+ Gold")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU 550W 80+ Bronze")
                .descripcionRecurso("Fuente de poder 550W certificación 80+ Bronze")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("PSU 450W 80+ Bronze")
                .descripcionRecurso("Fuente de poder 450W certificación 80+ Bronze")
                .tipoRecurso(TipoRecurso.ENERGIA)
                .build());

        // ============== SISTEMAS OPERATIVOS (temporalmente en CPU) ==============
        // Windows Server
        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2022 Standard")
                .descripcionRecurso("Sistema operativo Windows Server 2022 Standard Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2022 Datacenter")
                .descripcionRecurso("Sistema operativo Windows Server 2022 Datacenter Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2019 Standard")
                .descripcionRecurso("Sistema operativo Windows Server 2019 Standard Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2019 Datacenter")
                .descripcionRecurso("Sistema operativo Windows Server 2019 Datacenter Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2016 Standard")
                .descripcionRecurso("Sistema operativo Windows Server 2016 Standard Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Windows Server 2016 Datacenter")
                .descripcionRecurso("Sistema operativo Windows Server 2016 Datacenter Edition")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Ubuntu Server
        recursos.add(Recurso.builder()
                .nombreRecurso("Ubuntu Server 24.04 LTS")
                .descripcionRecurso("Sistema operativo Ubuntu Server 24.04 LTS (Noble Numbat)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Ubuntu Server 22.04 LTS")
                .descripcionRecurso("Sistema operativo Ubuntu Server 22.04 LTS (Jammy Jellyfish)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Ubuntu Server 20.04 LTS")
                .descripcionRecurso("Sistema operativo Ubuntu Server 20.04 LTS (Focal Fossa)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Debian
        recursos.add(Recurso.builder()
                .nombreRecurso("Debian 12 Bookworm")
                .descripcionRecurso("Sistema operativo Debian 12 (Bookworm)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Debian 11 Bullseye")
                .descripcionRecurso("Sistema operativo Debian 11 (Bullseye)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Red Hat Enterprise Linux
        recursos.add(Recurso.builder()
                .nombreRecurso("Red Hat Enterprise Linux 9")
                .descripcionRecurso("Sistema operativo RHEL 9")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Red Hat Enterprise Linux 8")
                .descripcionRecurso("Sistema operativo RHEL 8")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Red Hat Enterprise Linux 7")
                .descripcionRecurso("Sistema operativo RHEL 7")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // CentOS / Rocky / AlmaLinux
        recursos.add(Recurso.builder()
                .nombreRecurso("CentOS Stream 9")
                .descripcionRecurso("Sistema operativo CentOS Stream 9")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Rocky Linux 9")
                .descripcionRecurso("Sistema operativo Rocky Linux 9")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Rocky Linux 8")
                .descripcionRecurso("Sistema operativo Rocky Linux 8")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AlmaLinux 9")
                .descripcionRecurso("Sistema operativo AlmaLinux 9")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("AlmaLinux 8")
                .descripcionRecurso("Sistema operativo AlmaLinux 8")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // SUSE
        recursos.add(Recurso.builder()
                .nombreRecurso("SUSE Linux Enterprise Server 15")
                .descripcionRecurso("Sistema operativo SLES 15")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("openSUSE Leap 15.5")
                .descripcionRecurso("Sistema operativo openSUSE Leap 15.5")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Hipervisores
        recursos.add(Recurso.builder()
                .nombreRecurso("VMware ESXi 8.0")
                .descripcionRecurso("Hipervisor VMware ESXi versión 8.0")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("VMware ESXi 7.0")
                .descripcionRecurso("Hipervisor VMware ESXi versión 7.0")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Proxmox VE 8")
                .descripcionRecurso("Plataforma de virtualización Proxmox VE 8")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Microsoft Hyper-V Server 2022")
                .descripcionRecurso("Hipervisor Microsoft Hyper-V Server 2022")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("KVM/QEMU")
                .descripcionRecurso("Hipervisor KVM con QEMU")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursos.add(Recurso.builder()
                .nombreRecurso("Citrix Hypervisor 8.2")
                .descripcionRecurso("Hipervisor Citrix (anteriormente XenServer)")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        // Sin Sistema Operativo
        recursos.add(Recurso.builder()
                .nombreRecurso("Sin Sistema Operativo")
                .descripcionRecurso("Servidor sin sistema operativo instalado")
                .tipoRecurso(TipoRecurso.CPU)
                .build());

        recursoRepository.saveAll(recursos);
    }
}
