package pe.edu.unasam.activos.modules.equipos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.domain.Marca;
import pe.edu.unasam.activos.modules.equipos.dto.MarcaDTO;
import pe.edu.unasam.activos.modules.equipos.repository.MarcaRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class MarcaService {

    private final MarcaRepository marcaRepository;

    @Transactional(readOnly = true)
    public Page<MarcaDTO.Response> getAll(String query, Pageable pageable) {
        if (query != null && !query.isBlank()) {
            return marcaRepository.findByNombreMarcaContainingIgnoreCase(query.trim(), pageable)
                    .map(this::toDto);
        }
        return marcaRepository.findAll(pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<MarcaDTO.Response> getAllAsList() {
        return marcaRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public MarcaDTO.Response getById(Integer id) {
        return marcaRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + id));
    }

    public MarcaDTO.Response create(MarcaDTO.Request request) {
        if (marcaRepository.existsByNombreMarca(request.getNombreMarca())) {
            throw new BusinessException("La marca '" + request.getNombreMarca() + "' ya existe.");
        }
        Marca marca = new Marca();
        marca.setNombreMarca(request.getNombreMarca());
        marca.setDescripcionMarca(request.getDescripcionMarca());
        return toDto(marcaRepository.save(marca));
    }

    public MarcaDTO.Response update(Integer id, MarcaDTO.Request request) {
        Marca marca = marcaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Marca no encontrada con ID: " + id));

        marcaRepository.findByNombreMarca(request.getNombreMarca()).ifPresent(existing -> {
            if (!existing.getIdMarca().equals(id)) {
                throw new BusinessException("La marca '" + request.getNombreMarca() + "' ya existe.");
            }
        });

        marca.setNombreMarca(request.getNombreMarca());
        marca.setDescripcionMarca(request.getDescripcionMarca());
        return toDto(marcaRepository.save(marca));
    }

    public void delete(Integer id) {
        if (!marcaRepository.existsById(id)) {
            throw new NotFoundException("Marca no encontrada con ID: " + id);
        }
        marcaRepository.deleteById(id);
    }

    private MarcaDTO.Response toDto(Marca marca) {
        return new MarcaDTO.Response(marca.getIdMarca(), marca.getNombreMarca(), marca.getDescripcionMarca());
    }
}
