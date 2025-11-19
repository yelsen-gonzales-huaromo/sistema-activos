package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Origen;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(18)
@RequiredArgsConstructor
@Slf4j
public class ActivosDataLoader extends AbstractDataLoader {

    private final ActivoRepository activoRepository;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;

    @Override
    protected String getLoaderName() {
        return "Activos";
    }

    @Override
    protected boolean shouldLoad() {
        return activoRepository.findAll().stream()
                .noneMatch(a -> "SEED_ACTIVOS_LOADER".equals(String.valueOf(a.getObservaciones())));
    }

    @Override
    @Transactional
    protected void loadData() {
        List<Activo> activos = new ArrayList<>();

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusYears(2))
                .fechaExpiracion(LocalDate.now().plusYears(1))
                .precioActivo(new BigDecimal("4500.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20100070970")) // Dell Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusYears(1))
                .fechaExpiracion(LocalDate.now().plusYears(2))
                .precioActivo(new BigDecimal("3500.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20331066703")) // HP Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusMonths(18))
                .fechaExpiracion(LocalDate.now().plusMonths(6))
                .precioActivo(new BigDecimal("12000.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20100070970")) // Dell Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusMonths(8))
                .fechaExpiracion(LocalDate.now().plusMonths(16))
                .precioActivo(new BigDecimal("950.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20100169178")) // Epson Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusMonths(10))
                .fechaExpiracion(LocalDate.now().plusMonths(20))
                .precioActivo(new BigDecimal("650.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20269532933")) // Cisco Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusMonths(14))
                .fechaExpiracion(LocalDate.now().plusMonths(12))
                .precioActivo(new BigDecimal("780.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20517486836")) // TP-Link Perú
                .build());

        activos.add(Activo.builder()
                .fechaAdquisicion(LocalDate.now().minusMonths(6))
                .fechaExpiracion(LocalDate.now().plusMonths(30))
                .precioActivo(new BigDecimal("1200.00"))
                .observaciones("SEED_ACTIVOS_LOADER")
                .rutaDocumento(null)
                .rutaImagen(null)
                .origen(getOrigen("Compra"))
                .proveedor(getProveedorByRuc("20508565934")) // Lenovo Perú
                .build());

        activoRepository.saveAll(activos);
        log.info("Activos sembrados: {}", activos.size());
    }

    private Origen getOrigen(String nombre) {
        return origenRepository.findByNombreOrigen(nombre).orElseGet(() -> origenRepository.findAll().stream().findFirst().orElse(null));
    }

    private Proveedor getProveedorByRuc(String ruc) {
        return proveedorRepository.findByRucProveedor(ruc).orElseGet(() -> proveedorRepository.findAll().stream().findFirst().orElse(null));
    }
}