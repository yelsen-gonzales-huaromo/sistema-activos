package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.Modelo;
import pe.edu.unasam.activos.modules.equipos.dto.ModeloDTO;
import pe.edu.unasam.activos.modules.equipos.repository.ModeloRepository;
import pe.edu.unasam.activos.modules.equipos.domain.Marca;
import pe.edu.unasam.activos.modules.equipos.repository.MarcaRepository;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ModeloService {

    private final ModeloRepository modeloRepository;
    private final MarcaRepository marcaRepository;

    @Transactional(readOnly = true)
    public Page<ModeloDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return modeloRepository.findByNombreModeloContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return modeloRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<ModeloDTO.Response> getAllAsList() {
        return modeloRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ModeloDTO.Response getById(Integer id) {
        return modeloRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<ModeloDTO.Response> getByMarcaId(Integer idMarca) {
        if (idMarca == null) {
            return Collections.emptyList();
        }
        return modeloRepository
                .findByMarca_IdMarca(idMarca)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ModeloDTO.Response create(ModeloDTO.Request request) {
        Integer idMarca = request.getIdMarca();
        if (idMarca == null) {
            throw new BusinessException("Debe seleccionar una marca para el modelo.");
        }
        if (modeloRepository.existsByNombreModeloAndMarca_IdMarca(request.getNombreModelo(), idMarca)) {
            throw new BusinessException("El modelo '" + request.getNombreModelo() + "' ya existe para la marca seleccionada.");
        }

        Marca marca = marcaRepository.findById(idMarca)
                .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + idMarca));

        Modelo modelo = new Modelo();
        modelo.setNombreModelo(request.getNombreModelo());
        modelo.setDescripcionModelo(request.getDescripcionModelo());
        modelo.setAnoLanzamiento(request.getAnoLanzamiento());
        modelo.setMarca(marca);
        return toDto(modeloRepository.save(modelo));
    }

    public ModeloDTO.Response update(Integer id, ModeloDTO.Request request) {
        Modelo modelo = modeloRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + id));

        Integer idMarca = request.getIdMarca();
        if (idMarca != null) {
            Marca marca = marcaRepository.findById(idMarca)
                    .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + idMarca));
            modelo.setMarca(marca);
        }

        // Validación de unicidad por nombre dentro de la marca
        if (modelo.getMarca() != null && modeloRepository.existsByNombreModeloAndMarca_IdMarca(request.getNombreModelo(), modelo.getMarca().getIdMarca())) {
            // Permitir si el encontrado es el mismo registro
            Modelo encontrado = modeloRepository.findByNombreModelo(request.getNombreModelo()).orElse(null);
            if (encontrado != null && !encontrado.getIdModelo().equals(id)) {
                throw new BusinessException("El modelo '" + request.getNombreModelo() + "' ya existe para la marca seleccionada.");
            }
        }

        modelo.setNombreModelo(request.getNombreModelo());
        modelo.setDescripcionModelo(request.getDescripcionModelo());
        modelo.setAnoLanzamiento(request.getAnoLanzamiento());
        return toDto(modeloRepository.save(modelo));
    }

    public void delete(Integer id) {
        if (!modeloRepository.existsById(id)) {
            throw new NotFoundException("Modelo no encontrado con ID: " + id);
        }
        modeloRepository.deleteById(id);
    }

    private ModeloDTO.Response toDto(Modelo modelo) {
        return new ModeloDTO.Response(
                modelo.getIdModelo(),
                modelo.getNombreModelo(),
                modelo.getDescripcionModelo(),
                modelo.getAnoLanzamiento(),
                modelo.getMarca() != null ? modelo.getMarca().getIdMarca() : null,
                modelo.getMarca() != null ? modelo.getMarca().getNombreMarca() : null);
    }
}
