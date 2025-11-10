package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaEquipo;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.equipos.domain.Modelo;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoDTO;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.service.AsignacionActivoService;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaEquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ModeloRepository;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class EquipoService {

    private final EquipoRepository equipoRepository;
    private final CategoriaEquipoRepository categoriaEquipoRepository;
    private final ModeloRepository modeloRepository;
    private final ActivoRepository activoRepository;
    private final AsignacionActivoService asignacionActivoService;

    @Transactional(readOnly = true)
    public Page<EquipoDTO.Response> getAll(String query, Integer oficinaId, Integer origenId, Integer proveedorId,
            EstadoEquipo estado, Pageable pageable) {
        return equipoRepository.searchWithFilters(
                (query != null ? query.trim() : null),
                oficinaId,
                origenId,
                proveedorId,
                estado,
                pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<EquipoDTO.Response> getAllAsList() {
        return equipoRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EquipoDTO.Response getById(Integer id) {
        return equipoRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + id));
    }

    public EquipoDTO.Response create(EquipoDTO.Request request) {
        if (equipoRepository.existsByCodigoEquipo(request.getCodigoEquipo())) {
            throw new BusinessException("El código de equipo '" + request.getCodigoEquipo() + "' ya existe.");
        }

        CategoriaEquipo categoria = categoriaEquipoRepository.findById(request.getIdCategoriaEquipo())
                .orElseThrow(() -> new NotFoundException(
                        "Categoría de equipo no encontrada con ID: " + request.getIdCategoriaEquipo()));
        Modelo modelo = modeloRepository.findById(request.getIdModelo())
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + request.getIdModelo()));

        Equipo equipo = new Equipo();
        equipo.setCodigoEquipo(request.getCodigoEquipo());
        equipo.setNumSerie(request.getNumSerie());
        equipo.setDetalleEquipo(request.getDetalleEquipo());
        equipo.setEstadoEquipo(request.getEstadoEquipo() != null ? request.getEstadoEquipo() : EstadoEquipo.OPERATIVO);
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);

        // Asociar activo si fue proporcionado
        if (request.getIdActivo() != null) {
            Activo activo = activoRepository.findById(request.getIdActivo())
                    .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));
            equipo.setActivo(activo);
        }
        return toDto(equipoRepository.save(equipo));
    }

    public EquipoDTO.Response update(Integer id, EquipoDTO.Request request) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + id));

        if (!equipo.getCodigoEquipo().equals(request.getCodigoEquipo()) &&
                equipoRepository.existsByCodigoEquipo(request.getCodigoEquipo())) {
            throw new BusinessException("El código de equipo '" + request.getCodigoEquipo() + "' ya existe.");
        }

        CategoriaEquipo categoria = categoriaEquipoRepository.findById(request.getIdCategoriaEquipo())
                .orElseThrow(() -> new NotFoundException(
                        "Categoría de equipo no encontrada con ID: " + request.getIdCategoriaEquipo()));
        Modelo modelo = modeloRepository.findById(request.getIdModelo())
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + request.getIdModelo()));

        equipo.setCodigoEquipo(request.getCodigoEquipo());
        equipo.setNumSerie(request.getNumSerie());
        equipo.setDetalleEquipo(request.getDetalleEquipo());
        if (request.getEstadoEquipo() != null) {
            equipo.setEstadoEquipo(request.getEstadoEquipo());
        }
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);

        // Actualizar asociación con activo si se envía, sino conservar
        if (request.getIdActivo() != null) {
            Activo activo = activoRepository.findById(request.getIdActivo())
                    .orElseThrow(() -> new NotFoundException("Activo no encontrado con ID: " + request.getIdActivo()));
            equipo.setActivo(activo);
        }
        return toDto(equipoRepository.save(equipo));
    }

    public void delete(Integer id) {
        if (!equipoRepository.existsById(id)) {
            throw new NotFoundException("Equipo no encontrado con ID: " + id);
        }
        equipoRepository.deleteById(id);
    }

    @Transactional    
    public EquipoDTO.Response cambiarEstado(Integer id, String observacion) {
        Equipo equipo = equipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Equipo no encontrado con ID: " + id));

        // Lógica de transición de estado centralizada en el backend
        EstadoEquipo estadoActual = equipo.getEstadoEquipo();
        EstadoEquipo nuevoEstado = (estadoActual == EstadoEquipo.INOPERATIVO) 
                                    ? EstadoEquipo.OPERATIVO 
                                    : EstadoEquipo.INOPERATIVO;
        equipo.setEstadoEquipo(nuevoEstado);

        if (equipo.getActivo() != null) {
            Activo activo = equipo.getActivo();
            activo.setObservaciones(observacion);
            activoRepository.save(activo);
        }
        return toDto(equipoRepository.save(equipo));
    }
    private EquipoDTO.Response toDto(Equipo equipo) {
        String nombreCategoria = (equipo.getCategoriaEquipo() != null ? equipo.getCategoriaEquipo().getCategoriaEquipo()
                : null);
        String nombreMarca = (equipo.getModelo() != null && equipo.getModelo().getMarca() != null
                ? equipo.getModelo().getMarca().getNombreMarca()
                : null);
        String nombreModelo = (equipo.getModelo() != null ? equipo.getModelo().getNombreModelo() : null);
        String nombreOrigen = null;
        String nombreProveedor = null;
        String nombreOficinaActual = null;
        if (equipo.getActivo() != null) {
            if (equipo.getActivo().getOrigen() != null) {
                nombreOrigen = equipo.getActivo().getOrigen().getNombreOrigen();
            }
            if (equipo.getActivo().getProveedor() != null) {
                nombreProveedor = equipo.getActivo().getProveedor().getNombreProveedor();
                if (nombreProveedor == null || nombreProveedor.isBlank()) {
                    nombreProveedor = equipo.getActivo().getProveedor().getRazonSocial();
                }
            }

            nombreOficinaActual = asignacionActivoService.obtenerNombreOficinaActualPorActivo(
                    equipo.getActivo().getIdActivo());
        }

        return EquipoDTO.Response.builder()
                .idEquipo(equipo.getIdEquipo())
                .codigoEquipo(equipo.getCodigoEquipo())
                .numSerie(equipo.getNumSerie())
                .detalleEquipo(equipo.getDetalleEquipo())
                .estadoEquipo(equipo.getEstadoEquipo())
                .idActivo(equipo.getActivo() != null ? equipo.getActivo().getIdActivo() : null)
                .idCategoriaEquipo(
                        equipo.getCategoriaEquipo() != null ? equipo.getCategoriaEquipo().getIdCategoriaEquipos()
                                : null)
                .idModelo(equipo.getModelo() != null ? equipo.getModelo().getIdModelo() : null)
                .nombreCategoriaEquipo(nombreCategoria)
                .nombreMarca(nombreMarca)
                .nombreModelo(nombreModelo)
                .nombreOrigen(nombreOrigen)
                .nombreProveedor(nombreProveedor)
                .rutaDocumento(equipo.getActivo() != null ? equipo.getActivo().getRutaDocumento() : null)
                .rutaImagen(equipo.getActivo() != null ? equipo.getActivo().getRutaImagen() : null)
                .precioActivo(equipo.getActivo() != null && equipo.getActivo().getPrecioActivo() != null
                        ? equipo.getActivo().getPrecioActivo().doubleValue() // Safe conversion
                        : null)
                .fechaAdquisicionActivo(equipo.getActivo() != null ? equipo.getActivo().getFechaAdquisicion() : null)
                .fechaExpiracionActivo(equipo.getActivo() != null ? equipo.getActivo().getFechaExpiracion() : null)
                .observacionesActivo(equipo.getActivo() != null ? equipo.getActivo().getObservaciones() : null)
                .nombreOficinaActual(nombreOficinaActual)
                .build();
    }
}
