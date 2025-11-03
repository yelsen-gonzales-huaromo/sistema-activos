package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.modules.equipos.domain.Unidad;
import pe.edu.unasam.activos.modules.equipos.dto.UnidadDTO;
import pe.edu.unasam.activos.modules.equipos.repository.UnidadRepository;
import pe.edu.unasam.activos.common.enums.TipoUnidad;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UnidadService {

    private final UnidadRepository unidadRepository;

    @Transactional(readOnly = true)
    public Page<UnidadDTO.Response> getAll(Pageable pageable) {
        return unidadRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<UnidadDTO.Response> getAllAsList() {
        return unidadRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UnidadDTO.Response> getByTipo(TipoUnidad tipo) {
        return unidadRepository.findByTipoUnidad(tipo).stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Optional<UnidadDTO.Response> getById(Integer id) {
        return unidadRepository.findById(id).map(this::toDto);
    }

    private UnidadDTO.Response toDto(Unidad unidad) {
        return UnidadDTO.Response.builder()
                .idUnidad(unidad.getIdUnidad())
                .nombreUnidad(unidad.getNombreUnidad())
                .simboloUnidad(unidad.getSimboloUnidad())
                .tipoUnidad(unidad.getTipoUnidad())
                .build();
    }
}
