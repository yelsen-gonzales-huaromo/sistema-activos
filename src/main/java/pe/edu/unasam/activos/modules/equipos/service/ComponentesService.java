package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaComponente;
import pe.edu.unasam.activos.modules.equipos.domain.Componente;
import pe.edu.unasam.activos.modules.equipos.dto.ComponenteDTO;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.ComponenteRepository;

import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ComponentesService {

    private final ComponenteRepository componenteRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

    @Transactional(readOnly = true)
    public Page<ComponenteDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return componenteRepository.findByNombreComponenteContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return componenteRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<ComponenteDTO.Response> getAllAsList() {
        return componenteRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ComponenteDTO.Response> getByCategoriaId(Integer idCategoriaComponente) {
        if (idCategoriaComponente == null) {
            return Collections.emptyList();
        }
        return componenteRepository
                .findByCategoriaComponente_IdCategoriaComponente(idCategoriaComponente)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ComponenteDTO.Response getById(Integer id) {
        return componenteRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Componente no encontrado con ID: " + id));
    }

    public ComponenteDTO.Response create(ComponenteDTO.Request request) {
        if (componenteRepository.existsByNombreComponente(request.getNombreComponente())) {
            throw new BusinessException("El componente '" + request.getNombreComponente() + "' ya existe.");
        }
        CategoriaComponente categoria = categoriaComponenteRepository.findById(request.getIdCategoriaComponente())
                .orElseThrow(() -> new NotFoundException(
                        "Categoría no encontrada con ID: " + request.getIdCategoriaComponente()));

        Componente componente = new Componente();
        componente.setNombreComponente(request.getNombreComponente());
        componente.setDescripcionComponente(request.getDescripcionComponente());
        componente.setCategoriaComponente(categoria);
        return toDto(componenteRepository.save(componente));
    }

    public ComponenteDTO.Response update(Integer id, ComponenteDTO.Request request) {
        Componente componente = componenteRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Componente no encontrado con ID: " + id));

        componenteRepository.findByNombreComponente(request.getNombreComponente()).ifPresent(existing -> {
            if (!existing.getIdComponente().equals(id)) {
                throw new BusinessException("El componente '" + request.getNombreComponente() + "' ya existe.");
            }
        });

        CategoriaComponente categoria = categoriaComponenteRepository.findById(request.getIdCategoriaComponente())
                .orElseThrow(() -> new NotFoundException(
                        "Categoría no encontrada con ID: " + request.getIdCategoriaComponente()));

        componente.setNombreComponente(request.getNombreComponente());
        componente.setDescripcionComponente(request.getDescripcionComponente());
        componente.setCategoriaComponente(categoria);
        return toDto(componenteRepository.save(componente));
    }

    public void delete(Integer id) {
        if (!componenteRepository.existsById(id)) {
            throw new NotFoundException("Componente no encontrado con ID: " + id);
        }
        componenteRepository.deleteById(id);
    }

    private ComponenteDTO.Response toDto(Componente componente) {
        return ComponenteDTO.Response.builder()
                .idComponente(componente.getIdComponente())
                .nombreComponente(componente.getNombreComponente())
                .descripcionComponente(componente.getDescripcionComponente())
                .idCategoriaComponente(componente.getCategoriaComponente() != null
                        ? componente.getCategoriaComponente().getIdCategoriaComponente()
                        : null)
                .nombreCategoriaComponente(componente.getCategoriaComponente() != null
                        ? componente.getCategoriaComponente().getCategoriaComponente()
                        : null)
                .build();
    }
}
