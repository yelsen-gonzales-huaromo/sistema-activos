package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaComponente;
import pe.edu.unasam.activos.modules.equipos.dto.CategoriaComponenteDTO;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class CategoriaComponenteService {

    private final CategoriaComponenteRepository categoriaComponenteRepository;

    @Transactional(readOnly = true)
    public Page<CategoriaComponenteDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return categoriaComponenteRepository
                    .findByCategoriaComponenteContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return categoriaComponenteRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<CategoriaComponenteDTO.Response> getAllAsList() {
        return categoriaComponenteRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoriaComponenteDTO.Response getById(Integer id) {
        return categoriaComponenteRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Categoría de componente no encontrada con ID: " + id));
    }

    public CategoriaComponenteDTO.Response create(CategoriaComponenteDTO.Request request) {
        if (categoriaComponenteRepository.existsByCategoriaComponente(request.getCategoriaComponente())) {
            throw new BusinessException("La categoría '" + request.getCategoriaComponente() + "' ya existe.");
        }
        CategoriaComponente categoria = new CategoriaComponente();
        categoria.setCategoriaComponente(request.getCategoriaComponente());
        return toDto(categoriaComponenteRepository.save(categoria));
    }

    public CategoriaComponenteDTO.Response update(Integer id, CategoriaComponenteDTO.Request request) {
        CategoriaComponente categoria = categoriaComponenteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría de componente no encontrada con ID: " + id));

        categoriaComponenteRepository.findByCategoriaComponente(request.getCategoriaComponente())
                .ifPresent(existing -> {
                    if (!existing.getIdCategoriaComponente().equals(id)) {
                        throw new BusinessException(
                                "La categoría '" + request.getCategoriaComponente() + "' ya existe.");
                    }
                });

        categoria.setCategoriaComponente(request.getCategoriaComponente());
        return toDto(categoriaComponenteRepository.save(categoria));
    }

    public void delete(Integer id) {
        if (!categoriaComponenteRepository.existsById(id)) {
            throw new NotFoundException("Categoría de componente no encontrada con ID: " + id);
        }
        categoriaComponenteRepository.deleteById(id);
    }

    private CategoriaComponenteDTO.Response toDto(CategoriaComponente categoria) {
        return new CategoriaComponenteDTO.Response(
                categoria.getIdCategoriaComponente(),
                categoria.getCategoriaComponente());
    }
}
