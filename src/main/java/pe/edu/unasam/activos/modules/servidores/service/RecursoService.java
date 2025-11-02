package pe.edu.unasam.activos.modules.servidores.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.servidores.domain.Recurso;
import pe.edu.unasam.activos.modules.servidores.dto.RecursoDTO;
import pe.edu.unasam.activos.modules.servidores.repository.RecursoRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RecursoService {

    private final RecursoRepository recursoRepository;

    @Transactional(readOnly = true)
    public Page<RecursoDTO.Response> getAll(Pageable pageable) {
        return getAll(null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<RecursoDTO.Response> getAll(String query, Pageable pageable) {
        Page<Recurso> page;
        if (query != null && !query.trim().isEmpty()) {
            page = recursoRepository.findByNombreRecursoContainingIgnoreCase(query.trim(), pageable);
        } else {
            page = recursoRepository.findAll(pageable);
        }
        return page.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<RecursoDTO.Response> getAllAsList() {
        return recursoRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<RecursoDTO.Response> getById(Integer id) {
        return recursoRepository.findById(id).map(this::toDto);
    }

    public RecursoDTO.Response create(RecursoDTO.Request request) {
        if (request.getNombreRecurso() != null
                && recursoRepository.findByNombreRecurso(request.getNombreRecurso()).isPresent()) {
            throw new BusinessException("El nombre de recurso '" + request.getNombreRecurso() + "' ya existe.");
        }
        Recurso recurso = new Recurso();
        recurso.setNombreRecurso(request.getNombreRecurso());
        recurso.setDescripcionRecurso(request.getDescripcionRecurso());
        recurso.setTipoRecurso(request.getTipoRecurso());
        Recurso saved = recursoRepository.save(recurso);
        return toDto(saved);
    }

    public RecursoDTO.Response update(Integer id, RecursoDTO.Request request) {
        Recurso recurso = recursoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Recurso no encontrado con ID: " + id));

        if (request.getNombreRecurso() != null) {
            recursoRepository.findByNombreRecurso(request.getNombreRecurso()).ifPresent(existing -> {
                if (!existing.getIdRecurso().equals(id)) {
                    throw new BusinessException("El nombre de recurso '" + request.getNombreRecurso() + "' ya existe.");
                }
            });
        }

        recurso.setNombreRecurso(request.getNombreRecurso());
        recurso.setDescripcionRecurso(request.getDescripcionRecurso());
        recurso.setTipoRecurso(request.getTipoRecurso());
        Recurso updated = recursoRepository.save(recurso);
        return toDto(updated);
    }

    public void delete(Integer id) {
        if (!recursoRepository.existsById(id)) {
            throw new NotFoundException("Recurso no encontrado con ID: " + id);
        }
        recursoRepository.deleteById(id);
    }

    private RecursoDTO.Response toDto(Recurso r) {
        return RecursoDTO.Response.builder()
                .idRecurso(r.getIdRecurso())
                .nombreRecurso(r.getNombreRecurso())
                .descripcionRecurso(r.getDescripcionRecurso())
                .tipoRecurso(r.getTipoRecurso())
                .build();
    }
}
