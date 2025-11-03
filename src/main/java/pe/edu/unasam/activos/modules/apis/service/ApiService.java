package pe.edu.unasam.activos.modules.apis.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.apis.domain.Api;
import pe.edu.unasam.activos.modules.apis.dto.ApiDto;
import pe.edu.unasam.activos.modules.apis.repository.ApiRepository;

@Service
@Transactional
@RequiredArgsConstructor
public class ApiService {

    private final ApiRepository repo;

    @Transactional(readOnly = true)
    public Page<ApiDto.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return repo.findByNombreApiContainingIgnoreCase(query.trim(), pageable).map(this::toDto);
        }
        return repo.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public ApiDto.Response getById(Integer id) {
        return repo.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("API no encontrada con ID: " + id));
    }

    public ApiDto.Response create(ApiDto.Request request) {
        if (repo.existsByNombreApi(request.getNombreApi())) {
            throw new BusinessException("La API '" + request.getNombreApi() + "' ya existe.");
        }
        Api entity = new Api();
        entity.setNombreApi(request.getNombreApi());
        entity.setDescripcionApi(request.getDescripcionApi());
        entity.setUrlApi(request.getUrlApi());
        entity.setVersionApi(request.getVersionApi());
        entity.setMetodoAutenticacion(request.getMetodoAutenticacion());
        return toDto(repo.save(entity));
    }

    public ApiDto.Response update(Integer id, ApiDto.Request request) {
        Api entity = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("API no encontrada con ID: " + id));
        repo.findByNombreApi(request.getNombreApi()).ifPresent(existing -> {
            if (!existing.getIdApi().equals(id)) {
                throw new BusinessException("La API '" + request.getNombreApi() + "' ya existe.");
            }
        });
        entity.setNombreApi(request.getNombreApi());
        entity.setDescripcionApi(request.getDescripcionApi());
        entity.setUrlApi(request.getUrlApi());
        entity.setVersionApi(request.getVersionApi());
        entity.setMetodoAutenticacion(request.getMetodoAutenticacion());
        return toDto(repo.save(entity));
    }

    public void delete(Integer id) {
        if (!repo.existsById(id)) {
            throw new NotFoundException("API no encontrada con ID: " + id);
        }
        repo.deleteById(id);
    }

    private ApiDto.Response toDto(Api entity) {
        return ApiDto.Response.builder()
                .idApi(entity.getIdApi())
                .nombreApi(entity.getNombreApi())
                .descripcionApi(entity.getDescripcionApi())
                .urlApi(entity.getUrlApi())
                .versionApi(entity.getVersionApi())
                .metodoAutenticacion(entity.getMetodoAutenticacion())
                .build();
    }
}
