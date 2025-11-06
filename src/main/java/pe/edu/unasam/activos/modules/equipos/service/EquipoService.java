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
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaEquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.EquipoRepository;
import pe.edu.unasam.activos.modules.equipos.repository.MarcaRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ModeloRepository;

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

    @Transactional(readOnly = true)
    public Page<EquipoDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return equipoRepository.findByCodigoEquipoContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return equipoRepository.findAll(pageable).map(this::toDto);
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
        equipo.setRutaImagen(request.getRutaImagen());
        equipo.setEstadoEquipo(request.getEstadoEquipo());
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);
        equipo.setMarca(marca);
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
        equipo.setRutaImagen(request.getRutaImagen());
        equipo.setEstadoEquipo(request.getEstadoEquipo());
        equipo.setCategoriaEquipo(categoria);
        equipo.setModelo(modelo);
        equipo.setMarca(marca);
        return toDto(equipoRepository.save(equipo));
    }

    public void delete(Integer id) {
        if (!equipoRepository.existsById(id)) {
            throw new NotFoundException("Equipo no encontrado con ID: " + id);
        }
        equipoRepository.deleteById(id);
    }

    private EquipoDTO.Response toDto(Equipo equipo) {
        return EquipoDTO.Response.builder()
                .idEquipo(equipo.getIdEquipo())
                .codigoEquipo(equipo.getCodigoEquipo())
                .numSerie(equipo.getNumSerie())
                .detalleEquipo(equipo.getDetalleEquipo())
                .rutaImagen(equipo.getRutaImagen())
                .estadoEquipo(equipo.getEstadoEquipo())
                .idActivo(equipo.getActivo() != null ? equipo.getActivo().getIdActivo() : null)
                .idCategoriaEquipo(equipo.getCategoriaEquipo() != null ? equipo.getCategoriaEquipo().getIdCategoriaEquipos() : null)
                .idModelo(equipo.getModelo() != null ? equipo.getModelo().getIdModelo() : null)
                .idMarca(equipo.getMarca() != null ? equipo.getMarca().getIdMarca() : null)
                .build();
    }
}
