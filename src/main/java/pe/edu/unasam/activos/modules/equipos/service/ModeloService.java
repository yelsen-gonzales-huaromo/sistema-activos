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

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ModeloService {

    private final ModeloRepository modeloRepository;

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

    public ModeloDTO.Response create(ModeloDTO.Request request) {
        if (modeloRepository.existsByNombreModelo(request.getNombreModelo())) {
            throw new BusinessException("El modelo '" + request.getNombreModelo() + "' ya existe.");
        }
        Modelo modelo = new Modelo();
        modelo.setNombreModelo(request.getNombreModelo());
        modelo.setDescripcionModelo(request.getDescripcionModelo());
        modelo.setAnoLanzamiento(request.getAnoLanzamiento());
        return toDto(modeloRepository.save(modelo));
    }

    public ModeloDTO.Response update(Integer id, ModeloDTO.Request request) {
        Modelo modelo = modeloRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Modelo no encontrado con ID: " + id));

        modeloRepository.findByNombreModelo(request.getNombreModelo()).ifPresent(existing -> {
            if (!existing.getIdModelo().equals(id)) {
                throw new BusinessException("El modelo '" + request.getNombreModelo() + "' ya existe.");
            }
        });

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
                modelo.getAnoLanzamiento());
    }
}
