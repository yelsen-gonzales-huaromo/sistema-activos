package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaEquipo;
import pe.edu.unasam.activos.modules.equipos.dto.CategoriaEquipoDTO;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaEquipoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoriaEquipoService {

    private final CategoriaEquipoRepository categoriaEquipoRepository;

    @Transactional(readOnly = true)
    public Page<CategoriaEquipoDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return categoriaEquipoRepository.findByCategoriaEquipoContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return categoriaEquipoRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<CategoriaEquipoDTO.Response> getAllAsList() {
        return categoriaEquipoRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaEquipoDTO.Response getById(Integer id) {
        return categoriaEquipoRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Categoría de equipo no encontrada con ID: " + id));
    }

    public CategoriaEquipoDTO.Response create(CategoriaEquipoDTO.Request request) {
        if (categoriaEquipoRepository.existsByCategoriaEquipo(request.getCategoriaEquipo())) {
            throw new BusinessException("La categoría '" + request.getCategoriaEquipo() + "' ya existe.");
        }
        CategoriaEquipo categoria = new CategoriaEquipo();
        categoria.setCategoriaEquipo(request.getCategoriaEquipo());
        categoria.setDescripcionCategoriaEquipo(request.getDescripcionCategoriaEquipo());
        return toDto(categoriaEquipoRepository.save(categoria));
    }

    public CategoriaEquipoDTO.Response update(Integer id, CategoriaEquipoDTO.Request request) {
        CategoriaEquipo categoria = categoriaEquipoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría de equipo no encontrada con ID: " + id));

        categoriaEquipoRepository.findByCategoriaEquipo(request.getCategoriaEquipo()).ifPresent(existing -> {
            if (!existing.getIdCategoriaEquipos().equals(id)) {
                throw new BusinessException("La categoría '" + request.getCategoriaEquipo() + "' ya existe.");
            }
        });

        categoria.setCategoriaEquipo(request.getCategoriaEquipo());
        categoria.setDescripcionCategoriaEquipo(request.getDescripcionCategoriaEquipo());
        return toDto(categoriaEquipoRepository.save(categoria));
    }

    public void delete(Integer id) {
        if (!categoriaEquipoRepository.existsById(id)) {
            throw new NotFoundException("Categoría de equipo no encontrada con ID: " + id);
        }
        categoriaEquipoRepository.deleteById(id);
    }

    private CategoriaEquipoDTO.Response toDto(CategoriaEquipo categoria) {
        return new CategoriaEquipoDTO.Response(
                categoria.getIdCategoriaEquipos(),
                categoria.getCategoriaEquipo(),
                categoria.getDescripcionCategoriaEquipo());
    }
}
