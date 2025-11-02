package pe.edu.unasam.activos.modules.servidores.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.servidores.domain.RolServidor;
import pe.edu.unasam.activos.modules.servidores.dto.RolServidorDTO;
import pe.edu.unasam.activos.modules.servidores.repository.RolServidorRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class RolServidorService {

    private final RolServidorRepository rolServidorRepository;

    @Transactional(readOnly = true)
    public Page<RolServidorDTO.Response> getAll(Pageable pageable) {
        return getAll(null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<RolServidorDTO.Response> getAll(String query, Pageable pageable) {
        Page<RolServidor> page;
        if (query != null && !query.trim().isEmpty()) {
            page = rolServidorRepository.findByRolServidorContainingIgnoreCase(query.trim(), pageable);
        } else {
            page = rolServidorRepository.findAll(pageable);
        }
        return page.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<RolServidorDTO.Response> getAllAsList() {
        return rolServidorRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<RolServidorDTO.Response> getById(Integer id) {
        return rolServidorRepository.findById(id).map(this::toDto);
    }

    public RolServidorDTO.Response create(RolServidorDTO.Request request) {
        if (request.getRolServidor() != null
                && rolServidorRepository.findByRolServidor(request.getRolServidor()).isPresent()) {
            throw new BusinessException("El rol '" + request.getRolServidor() + "' ya existe.");
        }
        RolServidor rol = new RolServidor();
        rol.setRolServidor(request.getRolServidor());
        rol.setDescripcionRol(request.getDescripcionRol());
        rol.setNivelCriticidad(request.getNivelCriticidad());
        RolServidor saved = rolServidorRepository.save(rol);
        return toDto(saved);
    }

    public RolServidorDTO.Response update(Integer id, RolServidorDTO.Request request) {
        RolServidor rol = rolServidorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Rol de servidor no encontrado con ID: " + id));

        if (request.getRolServidor() != null) {
            rolServidorRepository.findByRolServidor(request.getRolServidor()).ifPresent(existing -> {
                if (!existing.getIdRolServidor().equals(id)) {
                    throw new BusinessException("El rol '" + request.getRolServidor() + "' ya existe.");
                }
            });
        }

        rol.setRolServidor(request.getRolServidor());
        rol.setDescripcionRol(request.getDescripcionRol());
        rol.setNivelCriticidad(request.getNivelCriticidad());
        RolServidor updated = rolServidorRepository.save(rol);
        return toDto(updated);
    }

    public void delete(Integer id) {
        if (!rolServidorRepository.existsById(id)) {
            throw new NotFoundException("Rol de servidor no encontrado con ID: " + id);
        }
        rolServidorRepository.deleteById(id);
    }

    private RolServidorDTO.Response toDto(RolServidor r) {
        return RolServidorDTO.Response.builder()
                .idRolServidor(r.getIdRolServidor())
                .rolServidor(r.getRolServidor())
                .descripcionRol(r.getDescripcionRol())
                .nivelCriticidad(r.getNivelCriticidad())
                .build();
    }
}
