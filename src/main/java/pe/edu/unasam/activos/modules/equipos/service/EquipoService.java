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
import pe.edu.unasam.activos.modules.equipos.domain.Marca;
import pe.edu.unasam.activos.modules.equipos.domain.Modelo;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoDTO;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.activos.service.AsignacionActivoService;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaEquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.MarcaRepository;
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
    private final MarcaRepository marcaRepository;
    private final ActivoRepository activoRepository;
    private final AsignacionActivoService asignacionActivoService;

    @Transactional(readOnly = true)
    public Page<EquipoDTO.Response> getAll(String query, Integer oficinaId, Integer origenId, Integer proveedorId, EstadoEquipo estado, Pageable pageable) {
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
                .orElseThrow(() -> new NotFoundException("Categoría de equipo no encontrada con ID: " + request.getIdCategoriaEquipo()));
        Modelo modelo = modeloRepository.findById(request.getIdModelo())
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + request.getIdModelo()));
        Marca marca = marcaRepository.findById(request.getIdMarca())
                .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + request.getIdMarca()));

        Equipo equipo = new Equipo();
        equipo.setCodigoEquipo(request.getCodigoEquipo());
        equipo.setNumSerie(request.getNumSerie());
        equipo.setDetalleEquipo(request.getDetalleEquipo());
        equipo.setEstadoEquipo(request.getEstadoEquipo());
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);
        equipo.setMarca(marca);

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
                .orElseThrow(() -> new NotFoundException("Categoría de equipo no encontrada con ID: " + request.getIdCategoriaEquipo()));
        Modelo modelo = modeloRepository.findById(request.getIdModelo())
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + request.getIdModelo()));
        Marca marca = marcaRepository.findById(request.getIdMarca())
                .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + request.getIdMarca()));

        equipo.setCodigoEquipo(request.getCodigoEquipo());
        equipo.setNumSerie(request.getNumSerie());
        equipo.setDetalleEquipo(request.getDetalleEquipo());
        equipo.setEstadoEquipo(request.getEstadoEquipo());
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);
        equipo.setMarca(marca);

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

    private EquipoDTO.Response toDto(Equipo equipo) {
        String nombreCategoria = (equipo.getCategoriaEquipo() != null ? equipo.getCategoriaEquipo().getCategoriaEquipo() : null);
        String nombreMarca = (equipo.getMarca() != null ? equipo.getMarca().getNombreMarca() : null);
        String nombreModelo = (equipo.getModelo() != null ? equipo.getModelo().getNombreModelo() : null);
        String nombreOrigen = null;
        String nombreProveedor = null;
        String rutaDocumento = null;
        String rutaImagen = null;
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
            rutaDocumento = equipo.getActivo().getRutaDocumento();
            rutaImagen = equipo.getActivo().getRutaImagen();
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
                .idCategoriaEquipo(equipo.getCategoriaEquipo() != null ? equipo.getCategoriaEquipo().getIdCategoriaEquipos() : null)
                .idModelo(equipo.getModelo() != null ? equipo.getModelo().getIdModelo() : null)
                .idMarca(equipo.getMarca() != null ? equipo.getMarca().getIdMarca() : null)
                .rutaDocumento(rutaDocumento)
                .rutaImagen(rutaImagen)
                .nombreCategoriaEquipo(nombreCategoria)
                .nombreMarca(nombreMarca)
                .nombreModelo(nombreModelo)
                .nombreOrigen(nombreOrigen)
                .nombreProveedor(nombreProveedor)
                .nombreOficinaActual(nombreOficinaActual)
                .build();
    }
}
