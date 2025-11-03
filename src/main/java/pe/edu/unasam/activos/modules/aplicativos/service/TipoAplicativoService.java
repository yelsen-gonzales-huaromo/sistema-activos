package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.aplicativos.domain.TipoAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.dto.TipoAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class TipoAplicativoService {

    private final TipoAplicativoRepository repo;

    @Transactional(readOnly = true)
    public Page<TipoAplicativoDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return repo.findByTipoAplicativoContainingIgnoreCase(query.trim(), pageable).map(this::toDto);
        }
        return repo.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public TipoAplicativoDTO.Response getById(Integer id) {
        return repo.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Tipo de aplicativo no encontrado con ID: " + id));
    }

    public TipoAplicativoDTO.Response create(TipoAplicativoDTO.Request request) {
        if (repo.existsByTipoAplicativo(request.getTipoAplicativo())) {
            throw new BusinessException("El tipo de aplicativo '" + request.getTipoAplicativo() + "' ya existe.");
        }
        TipoAplicativo entity = new TipoAplicativo();
        entity.setTipoAplicativo(request.getTipoAplicativo());
        entity.setRequiereLicencia(Boolean.TRUE.equals(request.getRequiereLicencia()));
        return toDto(repo.save(entity));
    }

    public TipoAplicativoDTO.Response update(Integer id, TipoAplicativoDTO.Request request) {
        TipoAplicativo entity = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipo de aplicativo no encontrado con ID: " + id));
        repo.findByTipoAplicativo(request.getTipoAplicativo()).ifPresent(existing -> {
            if (!existing.getIdTipoAplicativo().equals(id)) {
                throw new BusinessException("El tipo de aplicativo '" + request.getTipoAplicativo() + "' ya existe.");
            }
        });
        entity.setTipoAplicativo(request.getTipoAplicativo());
        entity.setRequiereLicencia(Boolean.TRUE.equals(request.getRequiereLicencia()));
        return toDto(repo.save(entity));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("Tipo de aplicativo no encontrado con ID: " + id);
        }
        repo.deleteById(id);
    }

    private TipoAplicativoDTO.Response toDto(TipoAplicativo entity) {
        return TipoAplicativoDTO.Response.builder()
                .idTipoAplicativo(entity.getIdTipoAplicativo())
                .tipoAplicativo(entity.getTipoAplicativo())
                .requiereLicencia(entity.getRequiereLicencia())
                .build();
    }
}
