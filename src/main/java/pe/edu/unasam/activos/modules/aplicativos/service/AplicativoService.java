package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.dto.ApiAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.domain.TipoAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.dto.AplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.ServidorAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativo;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;
import pe.edu.unasam.activos.modules.servidores.service.ServidorService;
import pe.edu.unasam.activos.modules.aplicativos.repository.ServidorAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.ApiAplicativoRepository;
import pe.edu.unasam.activos.modules.apis.domain.Api;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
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
    private final ServidorService servidorService;
    private final ServidorAplicativoService servidorRelService;
    private final ActivoRepository activoRepository;
    private final ActivoService activoService;

    @Transactional(readOnly = true)
    public Page<AplicativoDTO.Response> listar(String query, Integer idTipo, EstadoAplicativo estado,
            Pageable pageable) {
        Page<Aplicativo> page = aplicativoRepository.searchWithFilters(idTipo, estado, normalizeQuery(query),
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

        // Guardar el ID del activo antes de eliminar el aplicativo
        Integer idActivo = Optional.ofNullable(entity.getActivo()).map(Activo::getIdActivo).orElse(null);

        // 1. Eliminar relaciones explícitamente para mayor seguridad
        apiRelService.sincronizarPorIds(entity, java.util.Collections.emptyList());
        servidorRelService.sincronizarPorIds(entity, java.util.Collections.emptyList());

        // 2. Eliminar el aplicativo
        aplicativoRepository.delete(entity);

        // 3. Eliminar el activo asociado, si existe
        if (idActivo != null) {
            activoService.delete(idActivo);
        }
    }

    @Transactional
    public AplicativoDTO.Response cambiarEstado(Integer id, String observacion) {
        Aplicativo aplicativo = aplicativoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aplicativo no encontrado con ID: " + id));

        EstadoAplicativo estadoActual = aplicativo.getEstadoAplicativo();
        EstadoAplicativo nuevoEstado = (estadoActual == EstadoAplicativo.INACTIVO)
                ? EstadoAplicativo.ACTIVO
                : EstadoAplicativo.INACTIVO;
        aplicativo.setEstadoAplicativo(nuevoEstado);

        if (aplicativo.getActivo() != null) {
            aplicativo.getActivo().setObservaciones(observacion);
        }
        return toDto(aplicativoRepository.save(aplicativo));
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

        Integer idTipo = request.getIdTipoAplicativo();
        TipoAplicativo tipo = tipoAplicativoRepository.findById(idTipo)
                .orElseThrow(() -> new IllegalArgumentException("Tipo de aplicativo no encontrado"));
        entity.setTipoAplicativo(tipo);

        // Asignación obligatoria de Activo
        if (request.getIdActivo() == null) {
            throw new IllegalArgumentException("El activo asociado es obligatorio");
        }
        Activo act = activoRepository.findById(request.getIdActivo())
                .orElseThrow(() -> new IllegalArgumentException("Activo no encontrado"));
        entity.setActivo(act);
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
        Boolean requiereLic = Optional.ofNullable(a.getTipoAplicativo()).map(TipoAplicativo::getRequiereLicencia)
                .orElse(Boolean.FALSE);
        Integer idActivo = Optional.ofNullable(a.getActivo()).map(Activo::getIdActivo).orElse(null);
        String rutaImagenActivo = Optional.ofNullable(a.getActivo()).map(Activo::getRutaImagen).orElse(null);
        String rutaDocumentoActivo = Optional.ofNullable(a.getActivo()).map(Activo::getRutaDocumento).orElse(null);
        java.math.BigDecimal precioActivo = Optional.ofNullable(a.getActivo()).map(Activo::getPrecioActivo)
                .orElse(null);
        java.time.LocalDate fechaAdquisicion = Optional.ofNullable(a.getActivo()).map(Activo::getFechaAdquisicion)
                .orElse(null);
        java.time.LocalDate fechaExpiracion = Optional.ofNullable(a.getActivo()).map(Activo::getFechaExpiracion)
                .orElse(null);
        String observaciones = Optional.ofNullable(a.getActivo()).map(Activo::getObservaciones).orElse(null);
        String nombreOrigen = Optional.ofNullable(a.getActivo()).map(Activo::getOrigen)
                .map(pe.edu.unasam.activos.modules.ubicaciones.domain.Origen::getNombreOrigen).orElse(null);
        String nombreProveedor = Optional.ofNullable(a.getActivo()).map(Activo::getProveedor).map(p -> {
            String name = p.getNombreProveedor();
            return (name != null && !name.isBlank()) ? name : p.getRazonSocial();
        }).orElse(null);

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
        List<ApiAplicativoDTO.Response> apiIntegraciones = apiRels.stream()
                .map(apiRelService::toDto)
                .collect(Collectors.toList());
        List<ServidorDTO.Response> servidores = srvRels.stream()
                .map(rel -> Optional.ofNullable(rel.getServidor()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(servidorService::toDto)
                .collect(Collectors.toList());
        return AplicativoDTO.Response.builder()
                .idAplicativo(a.getIdAplicativo())
                .nombreAplicativo(a.getNombreAplicativo())
                .descripcionAplicativo(a.getDescripcionAplicativo())
                .urlAplicativo(a.getUrlAplicativo())
                .versionActual(a.getVersionActual())
                .estadoAplicativo(a.getEstadoAplicativo())
                .requiereLicencia(requiereLic)
                .idTipoAplicativo(idTipo)
                .nombreTipoAplicativo(nombreTipo)
                .idActivo(idActivo)
                .rutaImagen(rutaImagenActivo)
                .rutaDocumento(rutaDocumentoActivo)
                .apiIds(apiIds)
                .servidorIds(servidorIds)
                .apiIntegraciones(apiIntegraciones)
                .servidores(servidores)
                .precioActivo(precioActivo).fechaAdquisicion(fechaAdquisicion).fechaExpiracion(fechaExpiracion)
                .observaciones(observaciones).nombreOrigen(nombreOrigen).nombreProveedor(nombreProveedor)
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
