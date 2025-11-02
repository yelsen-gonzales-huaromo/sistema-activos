package pe.edu.unasam.activos.modules.mantenimientos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.mantenimientos.domain.TipoMantenimiento;
import pe.edu.unasam.activos.modules.mantenimientos.dto.TipoMantenimientoDTO;
import pe.edu.unasam.activos.modules.mantenimientos.repository.TipoMantenimientoRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class TipoMantenimientoService {

    private final TipoMantenimientoRepository tipoRepo;

    @Transactional(readOnly = true)
    public Page<TipoMantenimientoDTO.Response> getAllTipos(Pageable pageable) {
        return tipoRepo.findAll(pageable).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public Page<TipoMantenimientoDTO.Response> getAllTipos(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return tipoRepo.findByTipoMantenimientoContainingIgnoreCase(query.trim(), pageable)
                    .map(this::convertToDto);
        }
        return tipoRepo.findAll(pageable).map(this::convertToDto);
    }

    @Transactional(readOnly = true)
    public List<TipoMantenimientoDTO.Response> getAllTiposAsList() {
        return tipoRepo.findAll().stream().map(this::convertToDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TipoMantenimientoDTO.Response getTipoById(Integer id) {
        return tipoRepo.findById(id)
                .map(this::convertToDto)
                .orElseThrow(() -> new NotFoundException("Tipo de mantenimiento no encontrado con ID: " + id));
    }

    public TipoMantenimientoDTO.Response createTipo(TipoMantenimientoDTO.Request request) {
        if (tipoRepo.existsByTipoMantenimiento(request.getTipoMantenimiento())) {
            throw new BusinessException("El tipo de mantenimiento '" + request.getTipoMantenimiento() + "' ya existe.");
        }
        TipoMantenimiento tipo = new TipoMantenimiento();
        tipo.setTipoMantenimiento(request.getTipoMantenimiento());
        return convertToDto(tipoRepo.save(tipo));
    }

    public TipoMantenimientoDTO.Response updateTipo(Integer id, TipoMantenimientoDTO.Request request) {
        TipoMantenimiento tipo = tipoRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipo de mantenimiento no encontrado con ID: " + id));

        tipoRepo.findByTipoMantenimiento(request.getTipoMantenimiento()).ifPresent(existing -> {
            if (!existing.getIdTipoMantenimiento().equals(id)) {
                throw new BusinessException("El tipo de mantenimiento '" + request.getTipoMantenimiento() + "' ya existe.");
            }
        });

        tipo.setTipoMantenimiento(request.getTipoMantenimiento());
        return convertToDto(tipoRepo.save(tipo));
    }

    public void deleteTipo(Integer id) {
        if (!tipoRepo.existsById(id)) {
            throw new NotFoundException("Tipo de mantenimiento no encontrado con ID: " + id);
        }
        tipoRepo.deleteById(id);
    }

    private TipoMantenimientoDTO.Response convertToDto(TipoMantenimiento tipo) {
        return new TipoMantenimientoDTO.Response(tipo.getIdTipoMantenimiento(), tipo.getTipoMantenimiento());
    }
}
