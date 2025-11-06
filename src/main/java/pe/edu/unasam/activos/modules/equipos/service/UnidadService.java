package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.modules.equipos.domain.Unidad;
import pe.edu.unasam.activos.modules.equipos.dto.UnidadDTO;
import pe.edu.unasam.activos.modules.equipos.repository.UnidadRepository;
import pe.edu.unasam.activos.common.enums.TipoUnidad;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UnidadService {

    private final UnidadRepository unidadRepository;

    @Transactional(readOnly = true)
    public Page<UnidadDTO.Response> getAll(Pageable pageable) {
        return unidadRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public Page<UnidadDTO.Response> getAll(String query, Pageable pageable) {
        String q = (query == null) ? "" : query.trim();
        if (q.isEmpty()) {
            return unidadRepository.findAll(pageable).map(this::toDto);
        }
        return unidadRepository.findByNombreUnidadContainingIgnoreCase(q, pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<UnidadDTO.Response> getAllAsList() {
        return unidadRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UnidadDTO.Response> getByTipo(TipoUnidad tipo) {
        return unidadRepository.findByTipoUnidad(tipo).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<UnidadDTO.Response> getById(Integer id) {
        return unidadRepository.findById(id).map(this::toDto);
    }

    public UnidadDTO.Response create(UnidadDTO.Request request) {
        unidadRepository.findByNombreUnidad(request.getNombreUnidad()).ifPresent(u -> {
            throw new BusinessException("La unidad '" + request.getNombreUnidad() + "' ya existe.");
        });
        if (request.getSimboloUnidad() != null && unidadRepository.existsBySimboloUnidad(request.getSimboloUnidad())) {
            throw new BusinessException("El símbolo de unidad '" + request.getSimboloUnidad() + "' ya existe.");
        }
        Unidad unidad = new Unidad();
        unidad.setNombreUnidad(request.getNombreUnidad());
        unidad.setSimboloUnidad(request.getSimboloUnidad());
        unidad.setTipoUnidad(request.getTipoUnidad());
        return toDto(unidadRepository.save(unidad));
    }

    public UnidadDTO.Response update(Integer id, UnidadDTO.Request request) {
        Unidad unidad = unidadRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + id));

        unidadRepository.findByNombreUnidad(request.getNombreUnidad()).ifPresent(existing -> {
            if (!existing.getIdUnidad().equals(id)) {
                throw new BusinessException("La unidad '" + request.getNombreUnidad() + "' ya existe.");
            }
        });
        if (request.getSimboloUnidad() != null) {
            unidadRepository.findBySimboloUnidad(request.getSimboloUnidad()).ifPresent(existing -> {
                if (!existing.getIdUnidad().equals(id)) {
                    throw new BusinessException("El símbolo de unidad '" + request.getSimboloUnidad() + "' ya existe.");
                }
            });
        }

        unidad.setNombreUnidad(request.getNombreUnidad());
        unidad.setSimboloUnidad(request.getSimboloUnidad());
        unidad.setTipoUnidad(request.getTipoUnidad());
        return toDto(unidadRepository.save(unidad));
    }

    public void delete(Integer id) {
        if (!unidadRepository.existsById(id)) {
            throw new NotFoundException("Unidad no encontrada con ID: " + id);
        }
        unidadRepository.deleteById(id);
    }

    private UnidadDTO.Response toDto(Unidad unidad) {
        return UnidadDTO.Response.builder()
                .idUnidad(unidad.getIdUnidad())
                .nombreUnidad(unidad.getNombreUnidad())
                .simboloUnidad(unidad.getSimboloUnidad())
                .tipoUnidad(unidad.getTipoUnidad())
                .build();
    }
}
