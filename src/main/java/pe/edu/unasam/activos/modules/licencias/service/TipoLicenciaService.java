package pe.edu.unasam.activos.modules.licencias.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.dto.TipoLicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class TipoLicenciaService {

    private final TipoLicenciaRepository repo;

    @Transactional(readOnly = true)
    public Page<TipoLicenciaDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return repo.findByTipoLicenciaContainingIgnoreCase(query.trim(), pageable).map(this::toDto);
        }
        return repo.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public TipoLicenciaDTO.Response getById(Integer id) {
        return repo.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Tipo de licencia no encontrado con ID: " + id));
    }

    public TipoLicenciaDTO.Response create(TipoLicenciaDTO.Request request) {
        if (repo.existsByTipoLicencia(request.getTipoLicencia())) {
            throw new BusinessException("El tipo de licencia '" + request.getTipoLicencia() + "' ya existe.");
        }
        TipoLicencia entity = new TipoLicencia();
        entity.setTipoLicencia(request.getTipoLicencia());
        entity.setDescripcionTipoLicencia(request.getDescripcionTipoLicencia());
        entity.setRequiereRenovacion(Boolean.TRUE.equals(request.getRequiereRenovacion()));
        return toDto(repo.save(entity));
    }

    public TipoLicenciaDTO.Response update(Integer id, TipoLicenciaDTO.Request request) {
        TipoLicencia entity = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipo de licencia no encontrado con ID: " + id));
        repo.findByTipoLicencia(request.getTipoLicencia()).ifPresent(existing -> {
            if (!existing.getIdTipoLicencia().equals(id)) {
                throw new BusinessException("El tipo de licencia '" + request.getTipoLicencia() + "' ya existe.");
            }
        });
        entity.setTipoLicencia(request.getTipoLicencia());
        entity.setDescripcionTipoLicencia(request.getDescripcionTipoLicencia());
        entity.setRequiereRenovacion(Boolean.TRUE.equals(request.getRequiereRenovacion()));
        return toDto(repo.save(entity));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Tipo de licencia no encontrado con ID: " + id);
        }
        repo.deleteById(id);
    }

    private TipoLicenciaDTO.Response toDto(TipoLicencia entity) {
        return TipoLicenciaDTO.Response.builder()
                .idTipoLicencia(entity.getIdTipoLicencia())
                .tipoLicencia(entity.getTipoLicencia())
                .descripcionTipoLicencia(entity.getDescripcionTipoLicencia())
                .requiereRenovacion(entity.getRequiereRenovacion())
                .build();
    }
}
