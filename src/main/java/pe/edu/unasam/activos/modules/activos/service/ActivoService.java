package pe.edu.unasam.activos.modules.activos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class ActivoService {

    private final ActivoRepository activoRepository;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;
    private final AsignacionActivoService asignacionActivoService;

    @Transactional(readOnly = true)
    public Page<ActivoDTO.Response> getAllActivos(Pageable pageable) {
        return activoRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public ActivoDTO.Response getActivoById(Integer id) {
        return activoRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + id));
    }

    public ActivoDTO.Response create(ActivoDTO.Request request) {
        Activo entity = new Activo();
        entity.setObservaciones(trimToNull(request.getObservaciones()));
        entity.setFechaAdquisicion(request.getFechaAdquisicion());
        entity.setFechaExpiracion(request.getFechaExpiracion());
        entity.setPrecioActivo(request.getPrecioActivo());
        entity.setRutaDocumento(trimToNull(request.getRutaDocumento()));
        entity.setRutaImagen(trimToNull(request.getRutaImagen()));

        // Asociaciones opcionales
        if (request.getIdOrigen() != null) {
            var origen = origenRepository.findById(request.getIdOrigen())
                    .orElseThrow(() -> new NotFoundException("Origen no encontrado con ID: " + request.getIdOrigen()));
            entity.setOrigen(origen);
        } else {
            entity.setOrigen(null);
        }
        if (request.getIdProveedor() != null) {
            var proveedor = proveedorRepository.findById(request.getIdProveedor())
                    .orElseThrow(
                            () -> new NotFoundException("Proveedor no encontrado con ID: " + request.getIdProveedor()));
            entity.setProveedor(proveedor);
        } else {
            entity.setProveedor(null);
        }

        Activo saved = activoRepository.save(entity);
        return toDto(saved);
    }

    public ActivoDTO.Response update(Integer id, ActivoDTO.Request request) {
        Activo entity = activoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + id));
        entity.setObservaciones(trimToNull(request.getObservaciones()));
        entity.setFechaAdquisicion(request.getFechaAdquisicion());
        entity.setFechaExpiracion(request.getFechaExpiracion());
        entity.setPrecioActivo(request.getPrecioActivo());
        entity.setRutaDocumento(trimToNull(request.getRutaDocumento()));
        entity.setRutaImagen(trimToNull(request.getRutaImagen()));

        // Asociaciones opcionales
        if (request.getIdOrigen() != null) {
            var origen = origenRepository.findById(request.getIdOrigen())
                    .orElseThrow(() -> new NotFoundException("Origen no encontrado con ID: " + request.getIdOrigen()));
            entity.setOrigen(origen);
        } else {
            entity.setOrigen(null);
        }
        if (request.getIdProveedor() != null) {
            var proveedor = proveedorRepository.findById(request.getIdProveedor())
                    .orElseThrow(
                            () -> new NotFoundException("Proveedor no encontrado con ID: " + request.getIdProveedor()));
            entity.setProveedor(proveedor);
        } else {
            entity.setProveedor(null);
        }

        Activo updated = activoRepository.save(entity);
        return toDto(updated);
    }

    public void updateRutas(Integer id, String rutaDocumento, String rutaImagen) {
        Activo entity = activoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + id));
        entity.setRutaDocumento(trimToNull(rutaDocumento));
        entity.setRutaImagen(trimToNull(rutaImagen));
        activoRepository.save(entity);
    }

    @Transactional
    public void gestionarAsignacion(Integer idActivo, Integer idOficina) {
        asignacionActivoService.gestionarAsignacion(idActivo, idOficina);
    }

    public void delete(Integer id) {
        Activo entity = activoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + id));
        activoRepository.delete(entity);
    }

    private ActivoDTO.Response toDto(Activo a) {
        return ActivoDTO.Response.builder()
                .idActivo(a.getIdActivo())
                .observaciones(a.getObservaciones())
                .fechaAdquisicion(a.getFechaAdquisicion())
                .fechaExpiracion(a.getFechaExpiracion())
                .precioActivo(a.getPrecioActivo())
                .idOrigen(a.getOrigen() != null ? a.getOrigen().getIdOrigen() : null)
                .idProveedor(a.getProveedor() != null ? a.getProveedor().getIdProveedor() : null)
                .rutaDocumento(a.getRutaDocumento())
                .rutaImagen(a.getRutaImagen())
                .build();
    }

    private String trimToNull(String s) {
        if (s == null)
            return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
