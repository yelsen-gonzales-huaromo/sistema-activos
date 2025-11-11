package pe.edu.unasam.activos.modules.servidores.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.servidores.domain.RolServidor;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorRecursoDTO;
import pe.edu.unasam.activos.modules.servidores.repository.RolServidorRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;
import pe.edu.unasam.activos.common.enums.TipoServidor;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class ServidorService {

    private final ServidorRepository servidorRepository;
    private final RolServidorRepository rolServidorRepository;
    private final ServidorRecursoService servidorRecursoService;

    @Transactional(readOnly = true)
    public Page<ServidorDTO.Response> listar(String query, TipoServidor tipo, Integer idRol, Pageable pageable) {
        String q = trimToNull(query);
        Page<Servidor> page = servidorRepository.searchByQueryAndTipo(q, tipo, idRol, pageable);
        return page.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<ServidorDTO.Response> getAllAsList() {
        return servidorRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<ServidorDTO.Response> getById(Integer id) {
        return servidorRepository.findById(id).map(servidor -> {
            ServidorDTO.Response dto = toDto(servidor);
            List<Integer> recursoIds = servidorRecursoService.getRecursosByServidor(id).stream()
                    .map(ServidorRecursoDTO.Response::getIdRecurso).collect(Collectors.toList());
            dto.setRecursoIds(recursoIds);
            return dto;
        });
    }

    @Transactional(readOnly = true)
    public List<ServidorRecursoDTO.Response> getRecursosByServidorId(Integer id) {
        return servidorRecursoService.getRecursosByServidor(id);
    }

    public ServidorDTO.Response crear(ServidorDTO.Request request) {
        String nombre = trimToNull(request.getNombreServidor());
        if (nombre == null) {
            throw new BusinessException("El nombre del servidor es obligatorio.");
        }
        servidorRepository.findByNombreServidor(nombre).ifPresent(existing -> {
            throw new BusinessException("Ya existe un servidor con el nombre '" + nombre + "'.");
        });

        RolServidor rol = rolServidorRepository.findById(request.getIdRolServidor())
                .orElseThrow(() -> new NotFoundException(
                        "Rol de servidor no encontrado con ID: " + request.getIdRolServidor()));

        Servidor s = Servidor.builder()
                .nombreServidor(nombre)
                .hosting(request.getHosting())
                .direccionIp(request.getDireccionIp())
                .puertoPrincipal(request.getPuertoPrincipal())
                .usuarioAdmin(request.getUsuarioAdmin())
                .tipoServidor(request.getTipoServidor())
                .rolServidor(rol)
                .build();

        Servidor saved = servidorRepository.save(s);
        servidorRecursoService.asignarRecursosAServidor(saved.getIdServidor(), request.getRecursoIds());

        return toDto(saved);
    }

    public ServidorDTO.Response actualizar(Integer id, ServidorDTO.Request request) {
        Servidor s = servidorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + id));

        String nombre = trimToNull(request.getNombreServidor());
        if (nombre == null) {
            throw new BusinessException("El nombre del servidor es obligatorio.");
        }

        servidorRepository.findByNombreServidor(nombre).ifPresent(existing -> {
            if (!existing.getIdServidor().equals(id)) {
                throw new BusinessException("Ya existe un servidor con el nombre '" + nombre + "'.");
            }
        });

        if (request.getIdRolServidor() != null) {
            RolServidor rol = rolServidorRepository.findById(request.getIdRolServidor())
                    .orElseThrow(() -> new NotFoundException(
                            "Rol de servidor no encontrado con ID: " + request.getIdRolServidor()));
            s.setRolServidor(rol);
        }

        s.setNombreServidor(nombre);
        s.setHosting(request.getHosting());
        s.setDireccionIp(request.getDireccionIp());
        s.setPuertoPrincipal(request.getPuertoPrincipal());
        s.setUsuarioAdmin(request.getUsuarioAdmin());
        s.setTipoServidor(request.getTipoServidor());

        Servidor updated = servidorRepository.save(s);
        servidorRecursoService.asignarRecursosAServidor(updated.getIdServidor(), request.getRecursoIds());
        return toDto(updated);
    }

    public void eliminar(Integer id) {
        if (!servidorRepository.existsById(id)) {
            throw new NotFoundException("Servidor no encontrado con ID: " + id);
        }
        servidorRepository.deleteById(id);
    }

    public ServidorDTO.Response toDto(Servidor s) {
        return ServidorDTO.Response.builder()
                .idServidor(s.getIdServidor())
                .nombreServidor(s.getNombreServidor())
                .hosting(s.getHosting())
                .direccionIp(s.getDireccionIp())
                .puertoPrincipal(s.getPuertoPrincipal())
                .usuarioAdmin(s.getUsuarioAdmin())
                .tipoServidor(s.getTipoServidor())
                .idRolServidor(s.getRolServidor() != null ? s.getRolServidor().getIdRolServidor() : null)
                .rolServidorNombre(s.getRolServidor() != null ? s.getRolServidor().getRolServidor() : null)
                .recursoIds(Collections.emptyList()) // Default, se llena en getById si es necesario
                .build();
    }

    private static String trimToNull(String s) {
        if (s == null)
            return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
