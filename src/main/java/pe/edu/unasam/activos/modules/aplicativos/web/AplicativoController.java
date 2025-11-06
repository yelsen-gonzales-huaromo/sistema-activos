package pe.edu.unasam.activos.modules.aplicativos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.modules.aplicativos.dto.AplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.service.AplicativoService;
import pe.edu.unasam.activos.modules.apis.repository.ApiRepository;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;
import pe.edu.unasam.activos.common.enums.UsoApi;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import pe.edu.unasam.activos.modules.aplicativos.dto.ApiAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.service.ApiAplicativoService;
import pe.edu.unasam.activos.modules.aplicativos.service.ServidorAplicativoService;
import pe.edu.unasam.activos.modules.servidores.service.ServidorService;
import pe.edu.unasam.activos.modules.apis.service.ApiService;
import pe.edu.unasam.activos.modules.apis.dto.ApiDto;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;
import java.util.*;
import java.nio.file.*;
import java.security.MessageDigest;

@Controller
@RequestMapping({ "/software/aplicativos" })
@RequiredArgsConstructor
public class AplicativoController {

    private final AplicativoService aplicativoService;
    private final TipoAplicativoRepository tipoAplicativoRepository;
    private final PaginationProperties paginationProperties;
    private final ApiRepository apiRepository;
    private final ServidorRepository servidorRepository;
    private final ApiAplicativoService apiAplicativoService;
    private final ServidorAplicativoService servidorAplicativoService;
    private final ServidorService servidorService;
    private final ApiService apiService;

    @GetMapping
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String index(@RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "tipo", required = false) Integer idTipo,
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "fragment", required = false) Boolean fragment,
            @PageableDefault(size = 10) Pageable pageable,
            Model model) {
        EstadoAplicativo estadoEnum = parseEstadoAplicativo(estado);
        Page<AplicativoDTO.Response> page = aplicativoService.listar(query, idTipo, estadoEnum, pageable);

        model.addAttribute("aplicativosPage", page);
        model.addAttribute("query", query);
        model.addAttribute("tipo", idTipo);
        model.addAttribute("estado", estadoEnum);
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        // Atributos requeridos por los modales incluidos en la vista
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());

        model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
        model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
        // Si la solicitud indica que solo se necesita el fragmento, devolver la lista
        if (Boolean.TRUE.equals(fragment)) {
            return "software/aplicativos/aplicativos-list :: aplicativosList";
        }
        return "software/aplicativos/index";
    }

    @GetMapping("/fragment/list")
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String listFragment(@RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "tipo", required = false) Integer idTipo,
            @RequestParam(value = "estado", required = false) String estado,
            @PageableDefault(size = 10) Pageable pageable,
            Model model) {
        EstadoAplicativo estadoEnum = parseEstadoAplicativo(estado);
        Page<AplicativoDTO.Response> page = aplicativoService.listar(query, idTipo, estadoEnum, pageable);
        model.addAttribute("aplicativosPage", page);
        // Atributos utilizados por el fragmento de paginación
        model.addAttribute("query", query);
        model.addAttribute("tipo", idTipo);
        model.addAttribute("estado", estadoEnum);
        model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
        model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
        return "software/aplicativos/aplicativos-list :: aplicativosList";
    }

    /**
     * Convierte el parámetro de estado del request. Devuelve null si es "todos" o
     * vacío.
     */
    private EstadoAplicativo parseEstadoAplicativo(String estadoParam) {
        if (estadoParam == null)
            return null;
        String v = estadoParam.trim();
        if (v.isEmpty() || v.equalsIgnoreCase("todos"))
            return null;
        try {
            return EstadoAplicativo.valueOf(v.toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String detalle(@PathVariable Integer id, Model model) {
        AplicativoDTO.Response app = aplicativoService.obtener(id);
        model.addAttribute("aplicativo", app);

        // Integraciones de APIs con detalles de la API (descripcion, url, version,
        // auth)
        List<ApiAplicativoDTO.Response> integraciones = apiAplicativoService.listarPorAplicativo(id);
        List<Map<String, Object>> apiCards = new ArrayList<>();
        for (ApiAplicativoDTO.Response it : integraciones) {
            Map<String, Object> m = new HashMap<>();
            ApiDto.Response api = null;
            try {
                if (it.getIdApi() != null) {
                    api = apiService.getById(it.getIdApi());
                }
            } catch (Exception ignore) {
            }
            m.put("nombreApi", api != null ? api.getNombreApi() : it.getNombreApi());
            m.put("descripcionApi", api != null ? api.getDescripcionApi() : null);
            m.put("urlApi", api != null ? api.getUrlApi() : null);
            m.put("versionApi", api != null ? api.getVersionApi() : null);
            m.put("metodoAutenticacion", api != null ? api.getMetodoAutenticacion() : null);
            m.put("uso", it.getUso());
            m.put("versionIntegracion", it.getVersionIntegracion());
            apiCards.add(m);
        }
        model.addAttribute("apiCards", apiCards);

        // Servidores asociados con detalles y estado de instalación
        var rels = servidorAplicativoService.listarPorAplicativo(id);
        Map<Integer, pe.edu.unasam.activos.common.enums.EstadoInstalacion> estadoPorServidor = new HashMap<>();
        for (var r : rels) {
            try {
                Integer sid = r.getServidor() != null ? r.getServidor().getIdServidor() : null;
                if (sid != null)
                    estadoPorServidor.put(sid, r.getEstadoInstalacion());
            } catch (Exception ignore) {
            }
        }

        List<Map<String, Object>> servidoresCards = new ArrayList<>();
        if (app.getServidorIds() != null) {
            for (Integer idSrv : app.getServidorIds()) {
                Optional<ServidorDTO.Response> opt = servidorService.getById(idSrv);
                if (opt.isPresent()) {
                    ServidorDTO.Response s = opt.get();
                    Map<String, Object> m = new HashMap<>();
                    m.put("idServidor", s.getIdServidor());
                    m.put("nombreServidor", s.getNombreServidor());
                    m.put("hosting", s.getHosting());
                    m.put("direccionIp", s.getDireccionIp());
                    m.put("puertoPrincipal", s.getPuertoPrincipal());
                    m.put("usuarioAdmin", s.getUsuarioAdmin());
                    m.put("tipoServidor", s.getTipoServidor());
                    m.put("rolServidorNombre", s.getRolServidorNombre());
                    m.put("estadoInstalacion", estadoPorServidor.get(idSrv));
                    servidoresCards.add(m);
                }
            }
        }
        model.addAttribute("servidoresCards", servidoresCards);
        return "software/aplicativos/modal/detalleModal :: detalle";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_EDITAR')")
    public String editar(@PathVariable Integer id, Model model) {
        AplicativoDTO.Response res = aplicativoService.obtener(id);
        AplicativoDTO.Request req = AplicativoDTO.Request.builder()
                .nombreAplicativo(res.getNombreAplicativo())
                .descripcionAplicativo(res.getDescripcionAplicativo())
                .urlAplicativo(res.getUrlAplicativo())
                .versionActual(res.getVersionActual())
                .rutaImagen(res.getRutaImagen())
                .estadoAplicativo(res.getEstadoAplicativo())
                .idTipoAplicativo(res.getIdTipoAplicativo())
                .apiIds(res.getApiIds())
                .servidorIds(res.getServidorIds())
                .build();
        model.addAttribute("aplicativoId", id);
        model.addAttribute("aplicativo", req);
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());
        // Integraciones de API actuales para prellenar tarjetas
        model.addAttribute("apiIntegraciones", apiAplicativoService.listarPorAplicativo(id));
        return "software/aplicativos/modal/editarModal :: editarForm";
    }

    @GetMapping("/crear")
    @PreAuthorize("hasAuthority('APLICATIVOS_CREAR')")
    public String crear(Model model) {
        model.addAttribute("aplicativo", new AplicativoDTO.Request());
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());
        return "software/aplicativos/modal/crearModal :: modalCrearAplicativo";
    }

    @GetMapping("/eliminar/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ELIMINAR')")
    public String eliminar(@PathVariable Integer id, Model model) {
        model.addAttribute("aplicativo", aplicativoService.obtener(id));
        return "software/aplicativos/modal/eliminarModal :: eliminar";
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APLICATIVOS_CREAR')")
    public String crearPost(@Validated @ModelAttribute("aplicativo") AplicativoDTO.Request request,
            BindingResult binding,
            @RequestParam(value = "apisIntegracion", required = false) String apisIntegracion,
            RedirectAttributes ra) {
        if (binding.hasErrors()) {
            ra.addFlashAttribute("error", "Corrige los errores del formulario");
            ra.addFlashAttribute("modalCrearError", true);
            return "redirect:/software/aplicativos";
        }
        try {
            // Finalizar imagen si viene desde carpeta temporal
            request.setRutaImagen(finalizeTmpIfNeeded(request.getRutaImagen(), "imagenes"));
            Integer id = aplicativoService.crear(request);
            // Adjuntar integraciones de API si se enviaron desde el frontend
            if (apisIntegracion != null && !apisIntegracion.isBlank()) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    java.util.List<ApiAplicativoDTO.Request> items = mapper.readValue(
                            apisIntegracion,
                            new TypeReference<java.util.List<ApiAplicativoDTO.Request>>() {
                            });
                    if (items != null && !items.isEmpty()) {
                        // Permitir misma API para distintos usos; deduplicar por par (api, uso)
                        java.util.Set<String> vistosClave = new java.util.HashSet<>();
                        for (ApiAplicativoDTO.Request it : items) {
                            Integer idApiItem = it.getIdApi();
                            if (idApiItem == null)
                                continue; // ignora nulos
                            UsoApi uso = java.util.Optional.ofNullable(it.getUso()).orElse(UsoApi.INTEGRACION);
                            String clave = String.valueOf(idApiItem) + "|" + String.valueOf(uso);
                            if (!vistosClave.add(clave))
                                continue; // ignora duplicados exactos
                            it.setIdAplicativo(id);
                            it.setUso(uso);
                            apiAplicativoService.attach(it);
                        }
                    }
                } catch (Exception parseEx) {
                    ra.addFlashAttribute("error", "Integraciones de API inválidas. Verifica los datos ingresados.");
                }
            }
            ra.addFlashAttribute("success", "Aplicativo creado correctamente");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/software/aplicativos";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_EDITAR')")
    public String actualizarPost(@PathVariable Integer id,
            @Validated @ModelAttribute("aplicativo") AplicativoDTO.Request request,
            BindingResult binding,
            @RequestParam(value = "apisIntegracion", required = false) String apisIntegracion,
            RedirectAttributes ra) {
        if (binding.hasErrors()) {
            ra.addFlashAttribute("error", "Corrige los errores del formulario");
            ra.addFlashAttribute("openEditAplicativoId", id);
            ra.addFlashAttribute("errorAplicativoId", id);
            return "redirect:/software/aplicativos";
        }
        try {
            // Finalizar imagen si viene desde carpeta temporal
            request.setRutaImagen(finalizeTmpIfNeeded(request.getRutaImagen(), "imagenes"));
            aplicativoService.actualizar(id, request);
            // Sincronizar integraciones de APIs detalladas si el frontend envió tarjetas
            if (apisIntegracion != null && !apisIntegracion.isBlank()) {
                try {
                    ObjectMapper mapper = new ObjectMapper();
                    java.util.List<ApiAplicativoDTO.Request> items = mapper.readValue(
                            apisIntegracion,
                            new TypeReference<java.util.List<ApiAplicativoDTO.Request>>() {
                            });
                    if (items != null) {
                        // Asignar idAplicativo y defaults
                        for (ApiAplicativoDTO.Request it : items) {
                            it.setIdAplicativo(id);
                            if (it.getUso() == null)
                                it.setUso(UsoApi.INTEGRACION);
                        }
                        apiAplicativoService.sincronizarConDetalles(id, items);
                    }
                } catch (Exception parseEx) {
                    ra.addFlashAttribute("error", "Integraciones de API inválidas. Verifica los datos ingresados.");
                }
            }
            ra.addFlashAttribute("success", "Aplicativo actualizado");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("openEditAplicativoId", id);
            ra.addFlashAttribute("errorAplicativoId", id);
        }
        return "redirect:/software/aplicativos";
    }

    // ==================== Subida de archivos (Imagen del Aplicativo)
    // ====================
    @PostMapping("/upload/imagen")
    @PreAuthorize("hasAnyAuthority('APLICATIVOS_CREAR','APLICATIVOS_EDITAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadImagen(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    private ResponseEntity<Map<String, String>> handleUpload(MultipartFile file, String subfolder) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Archivo vacío"));
            }
            String original = file.getOriginalFilename();
            String sanitized = (original == null ? "file" : original.replaceAll("[^A-Za-z0-9._-]", "_"));
            String uid = java.util.UUID.randomUUID().toString();
            Path base = Paths.get("src", "main", "resources", "static", "uploads", "aplicativos", subfolder);
            Files.createDirectories(base);
            String flatName = uid + "__" + sanitized;
            Path target = base.resolve(flatName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String servedPath = "/uploads/aplicativos/" + subfolder + "/" + flatName;
            return ResponseEntity.ok(Map.of("storedPath", servedPath));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Falló subida: " + ex.getMessage()));
        }
    }

    private String finalizeTmpIfNeeded(String servedPath, String targetSubfolder) {
        try {
            if (servedPath == null || servedPath.isBlank())
                return servedPath;
            String prefix = "/uploads/aplicativos/tmp/";
            if (!servedPath.startsWith(prefix))
                return servedPath;
            String remainder = servedPath.substring(prefix.length());

            Path tmpPath = Paths.get("src", "main", "resources", "static", "uploads", "aplicativos", "tmp", remainder);
            String fileName = remainder;
            if (remainder.contains("__")) {
                String[] parts = remainder.split("__", 2);
                fileName = parts.length == 2 ? parts[1] : remainder;
            }

            if (!Files.exists(tmpPath))
                return servedPath;

            Path finalBase = Paths.get("src", "main", "resources", "static", "uploads", "aplicativos", targetSubfolder);
            Files.createDirectories(finalBase);
            Path finalPath = finalBase.resolve(fileName);

            if (Files.exists(finalPath)) {
                String srcHash = computeSha256Hex(tmpPath);
                String dstHash = computeSha256Hex(finalPath);
                if (srcHash.equals(dstHash)) {
                    try {
                        Files.deleteIfExists(tmpPath);
                    } catch (Exception ignored) {
                    }
                } else {
                    String newName = generateNonConflictName(finalBase, fileName);
                    finalPath = finalBase.resolve(newName);
                    Files.move(tmpPath, finalPath, StandardCopyOption.REPLACE_EXISTING);
                    fileName = newName;
                }
            } else {
                Files.move(tmpPath, finalPath, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/aplicativos/" + targetSubfolder + "/" + fileName;
        } catch (Exception ex) {
            return servedPath;
        }
    }

    private String computeSha256Hex(Path p) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Files.readAllBytes(p));
            StringBuilder sb = new StringBuilder();
            for (byte b : md.digest())
                sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception ex) {
            return "";
        }
    }

    private String generateNonConflictName(Path base, String originalName) {
        String name = originalName;
        int dot = name.lastIndexOf('.');
        String baseName = dot >= 0 ? name.substring(0, dot) : name;
        String ext = dot >= 0 ? name.substring(dot) : "";
        int i = 1;
        while (Files.exists(base.resolve(name))) {
            name = baseName + "_" + (i++) + ext;
        }
        return name;
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ELIMINAR')")
    public String eliminarPost(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            aplicativoService.eliminar(id);
            ra.addFlashAttribute("success", "Aplicativo eliminado");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("openDeleteAplicativoId", id);
            ra.addFlashAttribute("errorAplicativoDeleteId", id);
            ra.addFlashAttribute("errorAplicativoDeleteNombre", "ID " + id);
        }
        return "redirect:/software/aplicativos";
    }
}
