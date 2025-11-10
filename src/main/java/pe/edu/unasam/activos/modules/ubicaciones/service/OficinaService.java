package pe.edu.unasam.activos.modules.ubicaciones.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoOficina;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.ubicaciones.dto.OficinaDTO;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Departamento;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.ubicaciones.domain.TipoOficina;
import pe.edu.unasam.activos.modules.ubicaciones.repository.DepartamentoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.TipoOficinaRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class OficinaService {

    private final OficinaRepository oficinaRepository;
    private final DepartamentoRepository departamentoRepository;
    private final TipoOficinaRepository tipoOficinaRepository;

    @Transactional(readOnly = true)
    public List<OficinaDTO.Response> getAllOficinasAsList() {
        return oficinaRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<OficinaDTO.Response> listarPaginado(String query, EstadoOficina estado, Pageable pageable) {
        String q = trimToNull(query);
        Page<Oficina> page = oficinaRepository.searchByQueryAndEstado(q, estado, pageable);
        return page.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public OficinaDTO.Response getById(Integer id) {
        Oficina oficina = oficinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Oficina no encontrada con ID: " + id));
        return toDto(oficina);
    }

    public OficinaDTO.Response create(OficinaDTO.Request request) {
        String nombre = trimToNull(request.getNombreOficina());
        if (nombre == null) {
            throw new BusinessException("El nombre de la oficina es obligatorio.");
        }
        if (oficinaRepository.existsByNombreOficinaIgnoreCase(nombre)) {
            throw new BusinessException("Ya existe una oficina con el nombre '" + nombre + "'.");
        }

        Departamento departamento = departamentoRepository.findById(request.getIdDepartamento())
                .orElseThrow(() -> new NotFoundException(
                        "Departamento no encontrado con ID: " + request.getIdDepartamento()));
        TipoOficina tipoOficina = tipoOficinaRepository.findById(request.getIdTipoOficina())
                .orElseThrow(() -> new NotFoundException(
                        "Tipo de oficina no encontrado con ID: " + request.getIdTipoOficina()));

        Oficina oficina = Oficina.builder()
                .nombreOficina(nombre)
                .direccionOficina(request.getDireccionOficina())
                .telefonoOficina(request.getTelefonoOficina())
                .estadoOficina(EstadoOficina.ACTIVO)
                .departamento(departamento)
                .tipoOficina(tipoOficina)
                .build();
        return toDto(oficinaRepository.save(oficina));
    }

    public OficinaDTO.Response update(Integer id, OficinaDTO.Request request) {
        Oficina oficina = oficinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Oficina no encontrada con ID: " + id));

        String nombre = trimToNull(request.getNombreOficina());
        if (nombre == null) {
            throw new BusinessException("El nombre de la oficina es obligatorio.");
        }
        if (!oficina.getNombreOficina().equalsIgnoreCase(nombre)
                && oficinaRepository.existsByNombreOficinaIgnoreCase(nombre)) {
            throw new BusinessException("Ya existe una oficina con el nombre '" + nombre + "'.");
        }

        Departamento departamento = departamentoRepository.findById(request.getIdDepartamento())
                .orElseThrow(() -> new NotFoundException(
                        "Departamento no encontrado con ID: " + request.getIdDepartamento()));
        TipoOficina tipoOficina = tipoOficinaRepository.findById(request.getIdTipoOficina())
                .orElseThrow(() -> new NotFoundException(
                        "Tipo de oficina no encontrado con ID: " + request.getIdTipoOficina()));

        oficina.setNombreOficina(nombre);
        oficina.setDireccionOficina(request.getDireccionOficina());
        oficina.setTelefonoOficina(request.getTelefonoOficina());
        oficina.setDepartamento(departamento);
        oficina.setTipoOficina(tipoOficina);
        if (oficina.getEstadoOficina() == EstadoOficina.INACTIVO) {
            oficina.setEstadoOficina(EstadoOficina.ACTIVO);
        }

        return toDto(oficinaRepository.save(oficina));
    }

    public void delete(Integer id) {
        try {
            oficinaRepository.deleteById(id);
        } catch (EmptyResultDataAccessException ex) {
            throw new NotFoundException("Oficina no encontrada con ID: " + id);
        }
    }

    public OficinaDTO.Response marcarEnRemodelacion(Integer id) {
        Oficina oficina = oficinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Oficina no encontrada con ID: " + id));
        if (oficina.getEstadoOficina() != EstadoOficina.ACTIVO) {
            throw new BusinessException("Solo puede marcarse en remodelación una oficina ACTIVA.");
        }
        oficina.setEstadoOficina(EstadoOficina.EN_REMODELACION);
        return toDto(oficinaRepository.save(oficina));
    }

    public OficinaDTO.Response toggleEstado(Integer id) {
        Oficina oficina = oficinaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Oficina no encontrada con ID: " + id));
        if (oficina.getEstadoOficina() == EstadoOficina.INACTIVO) {
            throw new BusinessException("No se puede cambiar el estado de una oficina inactiva.");
        }
        EstadoOficina nuevoEstado = (oficina.getEstadoOficina() == EstadoOficina.ACTIVO)
                ? EstadoOficina.EN_REMODELACION
                : EstadoOficina.ACTIVO;
        oficina.setEstadoOficina(nuevoEstado);
        return toDto(oficinaRepository.save(oficina));
    }

    private OficinaDTO.Response toDto(Oficina oficina) {
        return OficinaDTO.Response.builder()
                .idOficina(oficina.getIdOficina())
                .nombreOficina(oficina.getNombreOficina())
                .direccionOficina(oficina.getDireccionOficina())
                .telefonoOficina(oficina.getTelefonoOficina())
                .estadoOficina(oficina.getEstadoOficina())
                .idDepartamento(
                        oficina.getDepartamento() != null ? oficina.getDepartamento().getIdDepartamento() : null)
                .nombreDepartamento(
                        oficina.getDepartamento() != null ? oficina.getDepartamento().getNombreDepartamento() : null)
                .idTipoOficina(oficina.getTipoOficina() != null ? oficina.getTipoOficina().getIdTipoOficina() : null)
                .nombreTipoOficina(oficina.getTipoOficina() != null ? oficina.getTipoOficina().getTipoOficina() : null)
                .build();
    }

    private static String trimToNull(String s) {
        if (s == null)
            return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
