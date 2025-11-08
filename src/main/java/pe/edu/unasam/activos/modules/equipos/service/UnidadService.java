package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaComponente;
import pe.edu.unasam.activos.modules.equipos.domain.Unidad;
import pe.edu.unasam.activos.modules.equipos.dto.UnidadDTO;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.UnidadRepository;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UnidadService {

    private final UnidadRepository unidadRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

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
    public List<UnidadDTO.Response> getByCategoriaId(Integer idCategoriaComponente) {
        if (idCategoriaComponente == null) {
            return Collections.emptyList();
        }
        return unidadRepository
                .findByCategoriaComponente_IdCategoriaComponente(idCategoriaComponente)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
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
        if (request.getIdCategoriaComponente() != null) {
            CategoriaComponente cat = categoriaComponenteRepository.findById(request.getIdCategoriaComponente())
                    .orElseThrow(() -> new NotFoundException("Categoría no encontrada con ID: " + request.getIdCategoriaComponente()));
            unidad.setCategoriaComponente(cat);
        } else {
            unidad.setCategoriaComponente(null);
        }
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

        if (request.getIdCategoriaComponente() != null) {
            CategoriaComponente cat = categoriaComponenteRepository.findById(request.getIdCategoriaComponente())
                    .orElseThrow(() -> new NotFoundException("Categoría no encontrada con ID: " + request.getIdCategoriaComponente()));
            unidad.setCategoriaComponente(cat);
        }
        // Si no se envía categoría, se preserva la existente

        return toDto(unidadRepository.save(unidad));
    }

    public void delete(Integer id) {
        if (!unidadRepository.existsById(id)) {
            throw new NotFoundException("Unidad no encontrada con ID: " + id);
        }
        unidadRepository.deleteById(id);
    }

    private UnidadDTO.Response toDto(Unidad unidad) {
        Integer idCat = (unidad.getCategoriaComponente() != null) ? unidad.getCategoriaComponente().getIdCategoriaComponente() : null;
        String catNombre = (unidad.getCategoriaComponente() != null) ? unidad.getCategoriaComponente().getCategoriaComponente() : null;
        return UnidadDTO.Response.builder()
                .idUnidad(unidad.getIdUnidad())
                .nombreUnidad(unidad.getNombreUnidad())
                .simboloUnidad(unidad.getSimboloUnidad())
                .idCategoriaComponente(idCat)
                .categoriaNombre(catNombre)
                .build();
    }
}
