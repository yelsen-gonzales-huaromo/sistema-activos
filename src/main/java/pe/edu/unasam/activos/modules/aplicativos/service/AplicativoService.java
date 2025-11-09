package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.TipoAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.dto.AplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.ServidorAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.ServidorAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.ApiAplicativoRepository;
import pe.edu.unasam.activos.modules.apis.domain.Api;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.activos.domain.Activo;

import java.util.Optional;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AplicativoService {

    private final AplicativoRepository aplicativoRepository;
    private final TipoAplicativoRepository tipoAplicativoRepository;
    private final ApiAplicativoRepository apiAplicativoRepository;
    private final ServidorAplicativoRepository servidorAplicativoRepository;
    private final ApiAplicativoService apiRelService;
    private final ServidorAplicativoService servidorRelService;
    private final ActivoRepository activoRepository;

    @Transactional(readOnly = true)
    public Page<AplicativoDTO.Response> listar(String query, Integer idTipo, EstadoAplicativo estado,
            Pageable pageable) {
        Page<Aplicativo> page = aplicativoRepository.searchByQueryAndTipo(idTipo, estado, normalizeQuery(query),
                pageable);
        return page.map(this::toDto);
    }

    @Transactional(readOnly = true)
    public AplicativoDTO.Response obtener(Integer id) {
        Aplicativo app = aplicativoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aplicativo no encontrado"));
        return toDto(app);
    }

    @Transactional
    public Integer crear(AplicativoDTO.Request request) {
        validarNombreUnico(request.getNombreAplicativo());
        Aplicativo entity = new Aplicativo();
        applyRequest(entity, request);
        aplicativoRepository.save(entity);
        if (request.getApiIds() != null) {
            apiRelService.sincronizarPorIds(entity, request.getApiIds());
        }
        servidorRelService.sincronizarPorIds(entity, request.getServidorIds());
        return entity.getIdAplicativo();
    }

    @Transactional
    public void actualizar(Integer id, AplicativoDTO.Request request) {
        Aplicativo entity = aplicativoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aplicativo no encontrado"));

        if (!entity.getNombreAplicativo().equalsIgnoreCase(request.getNombreAplicativo())) {
            validarNombreUnico(request.getNombreAplicativo());
        }
        applyRequest(entity, request);
        aplicativoRepository.save(entity);
        // Sincronizar relaciones opcionales delegando a servicios
        apiRelService.sincronizarPorIds(entity, request.getApiIds());
        servidorRelService.sincronizarPorIds(entity, request.getServidorIds());
    }

    @Transactional
    public void eliminar(Integer id) {
        Aplicativo entity = aplicativoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Aplicativo no encontrado"));
        aplicativoRepository.delete(entity);
    }

    private void validarNombreUnico(String nombre) {
        if (aplicativoRepository.existsByNombreAplicativoIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe un aplicativo con ese nombre");
        }
    }

    private void applyRequest(Aplicativo entity, AplicativoDTO.Request request) {
        entity.setNombreAplicativo(request.getNombreAplicativo());
        entity.setDescripcionAplicativo(request.getDescripcionAplicativo());
        entity.setUrlAplicativo(request.getUrlAplicativo());
        entity.setVersionActual(request.getVersionActual());
        // Establecer estado por defecto como ACTIVO si no se proporciona
        entity.setEstadoAplicativo(Optional.ofNullable(request.getEstadoAplicativo()).orElse(EstadoAplicativo.ACTIVO));
        // Nuevo: persistir flag de licencia (por defecto false)
        entity.setRequiereLicencia(Optional.ofNullable(request.getRequiereLicencia()).orElse(Boolean.FALSE));

        Integer idTipo = request.getIdTipoAplicativo();
        TipoAplicativo tipo = tipoAplicativoRepository.findById(idTipo)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de aplicativo no encontrado"));
        entity.setTipoAplicativo(tipo);

        // Asignar Activo si se envía desde frontend
        if (request.getIdActivo() != null) {
            Activo act = activoRepository.findById(request.getIdActivo())
                    .orElseThrow(() -> new IllegalArgumentException("Activo no encontrado"));
            entity.setActivo(act);
        } else {
            entity.setActivo(null);
        }
    }

    private String normalizeQuery(String q) {
        if (q == null)
            return null;
        String t = q.trim();
        return t.isEmpty() ? null : t;
    }

    private AplicativoDTO.Response toDto(Aplicativo a) {
        Integer idTipo = Optional.ofNullable(a.getTipoAplicativo()).map(TipoAplicativo::getIdTipoAplicativo)
                .orElse(null);
        String nombreTipo = Optional.ofNullable(a.getTipoAplicativo()).map(TipoAplicativo::getTipoAplicativo)
                .orElse(null);
        Integer idActivo = Optional.ofNullable(a.getActivo()).map(Activo::getIdActivo).orElse(null);
        String rutaImagenActivo = Optional.ofNullable(a.getActivo()).map(Activo::getRutaImagen).orElse(null);
        List<ApiAplicativo> apiRels = apiAplicativoRepository.findByAplicativo_IdAplicativo(a.getIdAplicativo());
        List<ServidorAplicativo> srvRels = servidorAplicativoRepository
                .findByAplicativo_IdAplicativo(a.getIdAplicativo());
        List<Integer> apiIds = apiRels.stream()
                .map(rel -> Optional.ofNullable(rel.getApi()).map(Api::getIdApi).orElse(null))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        List<Integer> servidorIds = srvRels.stream()
                .map(rel -> Optional.ofNullable(rel.getServidor()).map(Servidor::getIdServidor).orElse(null))
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());
        List<String> apiNombres = apiRels.stream()
                .map(rel -> Optional.ofNullable(rel.getApi()).map(Api::getNombreApi).orElse(""))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        List<String> servidorNombres = srvRels.stream()
                .map(rel -> Optional.ofNullable(rel.getServidor()).map(Servidor::getNombreServidor).orElse(""))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        return AplicativoDTO.Response.builder()
                .idAplicativo(a.getIdAplicativo())
                .nombreAplicativo(a.getNombreAplicativo())
                .descripcionAplicativo(a.getDescripcionAplicativo())
                .urlAplicativo(a.getUrlAplicativo())
                .versionActual(a.getVersionActual())
                .estadoAplicativo(a.getEstadoAplicativo())
                .requiereLicencia(Optional.ofNullable(a.getRequiereLicencia()).orElse(Boolean.FALSE))
                .idTipoAplicativo(idTipo)
                .nombreTipoAplicativo(nombreTipo)
                .idActivo(idActivo)
                .rutaImagenActivo(rutaImagenActivo)
                .apiIds(apiIds)
                .servidorIds(servidorIds)
                .apiNombres(apiNombres)
                .servidorNombres(servidorNombres)
                .build();
    }

    // Helpers para controladores (separar lógica de obtención/transformación)
    @Transactional(readOnly = true)
    public Set<String> parseTiposInstalables(String tiposProp) {
        if (tiposProp == null) {
            return java.util.Collections.emptySet();
        }
        return java.util.Arrays.stream(tiposProp.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(java.util.stream.Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public java.util.List<Aplicativo> listarInstalablesActivos(Set<String> tiposInstalables) {
        if (tiposInstalables == null || tiposInstalables.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return aplicativoRepository.findByTipoNombreInAndEstado(tiposInstalables, EstadoAplicativo.ACTIVO);
    }
}
