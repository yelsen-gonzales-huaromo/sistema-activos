package pe.edu.unasam.activos.modules.aplicativos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.FieldError;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.http.ResponseEntity;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.common.enums.UsoApi;
import pe.edu.unasam.activos.common.enums.EstadoAplicativo;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.aplicativos.repository.TipoAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.service.AplicativoService;
import pe.edu.unasam.activos.modules.aplicativos.dto.AplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.dto.ApiAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.service.ApiAplicativoService;
import pe.edu.unasam.activos.modules.apis.repository.ApiRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.*;
import java.nio.file.*;
import java.util.stream.Collectors;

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
    private final ActivoRepository activoRepository;
    private final ActivoService activoService;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining("\n"));
    }

    private ObjectMapper buildMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    private EstadoAplicativo parseEstadoAplicativo(String estadoParam) {
        if (estadoParam != null && !estadoParam.isBlank() && !"todos".equalsIgnoreCase(estadoParam)) {
            try {
                return EstadoAplicativo.valueOf(estadoParam.trim().toUpperCase());
            } catch (IllegalArgumentException ignored) {
            }
        }
        return null;
    }

    private Integer parseIntegerParam(String param, String placeholderValue) {
        if (param != null && !param.isBlank() && !placeholderValue.equalsIgnoreCase(param.trim())) {
            try {
                return Integer.valueOf(param.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return null;
    }

    private void loadFormModelData(Model model) {
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
    }

    @GetMapping
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String index(@RequestParam(value = "query", required = false) String query, //
            @RequestParam(value = "tipo", required = false) String tipoParam,
            @RequestParam(value = "estado", required = false) String estado,
            @RequestParam(value = "fragment", required = false, defaultValue = "false") boolean fragment,
            @PageableDefault(size = 10) Pageable pageable,
            Model model) {
        int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
        Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
        EstadoAplicativo estadoEnum = parseEstadoAplicativo(estado);
        Integer idTipo = parseIntegerParam(tipoParam, "todos"); // "todos" es el valor del placeholder en el HTML

        Page<AplicativoDTO.Response> page = aplicativoService.listar(query, idTipo, estadoEnum, normalizedPageable);

        model.addAttribute("aplicativosPage", page);
        model.addAttribute("query", query);
        model.addAttribute("tipo", idTipo);
        model.addAttribute("estado", estadoEnum);
        model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
        model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

        // Cargar datos para los formularios solo si no es una petición de fragmento
        if (!fragment) {
            loadFormModelData(model);
            // Objetos base para el formulario de crear
            if (!model.containsAttribute("activo")) {
                model.addAttribute("activo", new ActivoDTO.Request());
            }
            if (!model.containsAttribute("aplicativo")) {
                model.addAttribute("aplicativo", new AplicativoDTO.Request());
            }
            return "software/aplicativos/index";
        } else {
            // Si es un fragmento, solo se devuelve la lista
            return "software/aplicativos/aplicativos-list :: aplicativosList";
        }
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String detalle(@PathVariable Integer id, Model model) {
        AplicativoDTO.Response app = aplicativoService.obtener(id);
        model.addAttribute("aplicativo", app);
    
        return "software/aplicativos/modal/detalleModal :: detalle";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_EDITAR')")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        AplicativoDTO.Response app = aplicativoService.obtener(id);
    
        // El DTO del activo se usa para pre-poblar el formulario, pero los valores
        // principales vienen del DTO de aplicativo enriquecido.
        ActivoDTO.Request activoReq = new ActivoDTO.Request(); 
        if (app.getIdActivo() != null) {
            try {
                ActivoDTO.Response activoDetails = activoService.getActivoById(app.getIdActivo());
                activoReq.setIdOrigen(activoDetails.getIdOrigen());
                activoReq.setIdProveedor(activoDetails.getIdProveedor());
            } catch (Exception ex) {
                model.addAttribute("warning",
                        "No se pudieron cargar los datos del activo asociado: " + ex.getMessage());
            }
        }

        model.addAttribute("aplicativoId", id);
        model.addAttribute("aplicativo", app);
        model.addAttribute("activo", activoReq);
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("activos", activoRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        // Integraciones de API actuales para prellenar tarjetas
        model.addAttribute("apiIntegraciones", apiAplicativoService.listarPorAplicativo(id));
        return "software/aplicativos/modal/editarModal :: editarForm";
    }

    @GetMapping("/crear")
    @PreAuthorize("hasAuthority('APLICATIVOS_CREAR')")
    public String crear(Model model) {
        model.addAttribute("activo", new ActivoDTO.Request());
        model.addAttribute("aplicativo", new AplicativoDTO.Request());
        model.addAttribute("tiposAplicativo", tipoAplicativoRepository.findAll());
        model.addAttribute("apis", apiRepository.findAll());
        model.addAttribute("servidores", servidorRepository.findAll());
        model.addAttribute("activos", activoRepository.findAll());
        model.addAttribute("estados", EstadoAplicativo.values());
        model.addAttribute("usosApi", UsoApi.values());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        return "software/aplicativos/modal/crearModal :: modalCrearAplicativo";
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APLICATIVOS_CREAR')")
    public String crearPost(@Validated @ModelAttribute("activo") ActivoDTO.Request activoRequest,
            BindingResult activoBinding,
            @Validated @ModelAttribute("aplicativo") AplicativoDTO.Request aplicativoRequest,
            BindingResult aplicativoBinding,
            @RequestParam(value = "apisIntegracion", required = false) String apisIntegracion,
            @RequestParam(value = "servidorIds", required = false) List<Integer> servidorIds,
            RedirectAttributes ra) {
        if (aplicativoBinding.hasErrors() || activoBinding.hasErrors()) {
            if (activoBinding.hasErrors()) {
                ra.addFlashAttribute("org.springframework.validation.BindingResult.activo", activoBinding);
                ra.addFlashAttribute("activo", activoRequest);
            }
            if (aplicativoBinding.hasErrors()) {
                ra.addFlashAttribute("org.springframework.validation.BindingResult.aplicativo", aplicativoBinding);
                ra.addFlashAttribute("aplicativo", aplicativoRequest);
            }
            String mensaje = (activoBinding.hasErrors() ? buildErrorMessage(activoBinding) : "") +
                    (aplicativoBinding.hasErrors() ? (activoBinding.hasErrors() ? "\n" : "") + buildErrorMessage(aplicativoBinding) : "");
            ra.addFlashAttribute("error", mensaje.isBlank() ? "Validación fallida al registrar el aplicativo." : mensaje);
            ra.addFlashAttribute("modalCrearError", true);
            return "redirect:/software/aplicativos";
        }
        try {
            activoRequest.setRutaDocumento(finalizeTmpIfNeeded(activoRequest.getRutaDocumento(), "documentos"));
            activoRequest.setRutaImagen(finalizeTmpIfNeeded(activoRequest.getRutaImagen(), "imagenes"));

            // 1. Crear el activo primero
            ActivoDTO.Response activoCreado = activoService.create(activoRequest);

            // 2. Asignar el ID del activo al DTO del aplicativo
            aplicativoRequest.setIdActivo(activoCreado.getIdActivo());
            aplicativoRequest.setServidorIds(servidorIds);

            Integer id = aplicativoService.crear(aplicativoRequest);

            if (apisIntegracion != null && !apisIntegracion.isBlank()) {
                try {
                    ObjectMapper mapper = buildMapper();
                    java.util.List<ApiAplicativoDTO.Request> items = mapper.readValue(
                            apisIntegracion,
                            new TypeReference<java.util.List<ApiAplicativoDTO.Request>>() {
                            });
                    if (items != null && !items.isEmpty()) {
                        java.util.Set<String> vistosClave = new java.util.HashSet<>();
                        for (ApiAplicativoDTO.Request it : items) {
                            Integer idApiItem = it.getIdApi();
                            if (idApiItem == null)
                                continue;
                            UsoApi uso = java.util.Optional.ofNullable(it.getUso()).orElse(UsoApi.INTEGRACION);
                            String clave = String.valueOf(idApiItem) + "|" + String.valueOf(uso);
                            if (!vistosClave.add(clave))
                                continue;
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
            @Validated @ModelAttribute("activo") ActivoDTO.Request activoRequest,
            BindingResult activoBinding,
            @Validated @ModelAttribute("aplicativo") AplicativoDTO.Request aplicativoRequest,
            BindingResult aplicativoBinding,
            @RequestParam(value = "apisIntegracion", required = false) String apisIntegracion,
            @RequestParam(value = "servidorIds", required = false) List<Integer> servidorIds,
            RedirectAttributes ra) {
        if (aplicativoBinding.hasErrors() || activoBinding.hasErrors()) {
            if (activoBinding.hasErrors()) {
                ra.addFlashAttribute("org.springframework.validation.BindingResult.activo", activoBinding);
                ra.addFlashAttribute("activo", activoRequest);
            }
            if (aplicativoBinding.hasErrors()) {
                ra.addFlashAttribute("org.springframework.validation.BindingResult.aplicativo", aplicativoBinding);
                ra.addFlashAttribute("aplicativo", aplicativoRequest);
            }
            String mensaje = (activoBinding.hasErrors() ? buildErrorMessage(activoBinding) : "") +
                    (aplicativoBinding.hasErrors() ? (activoBinding.hasErrors() ? "\n" : "") + buildErrorMessage(aplicativoBinding) : "");
            ra.addFlashAttribute("error", mensaje.isBlank() ? "Validación fallida al actualizar." : mensaje);
            ra.addFlashAttribute("openEditAplicativoId", id);
            ra.addFlashAttribute("errorAplicativoId", id);
            return "redirect:/software/aplicativos";
        }
        try {
            AplicativoDTO.Response app = aplicativoService.obtener(id);
            if (app.getIdActivo() != null) {
                activoRequest.setRutaDocumento(finalizeTmpIfNeeded(activoRequest.getRutaDocumento(), "documentos"));
                activoRequest.setRutaImagen(finalizeTmpIfNeeded(activoRequest.getRutaImagen(), "imagenes"));
                activoService.update(app.getIdActivo(), activoRequest);
            }
            aplicativoService.actualizar(id, aplicativoRequest);
            if (apisIntegracion != null && !apisIntegracion.isBlank()) {
                try {
                    ObjectMapper mapper = buildMapper();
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
    @PreAuthorize("hasAnyAuthority('APLICATIVOS_CREAR', 'APLICATIVOS_EDITAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadImagen(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    @PostMapping("/upload/documento")
    @PreAuthorize("hasAnyAuthority('APLICATIVOS_CREAR', 'APLICATIVOS_EDITAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadDocumento(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    private ResponseEntity<Map<String, String>> handleUpload(MultipartFile file, String subfolder) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Archivo vacio"));
            }
            String original = file.getOriginalFilename();
            String fileName = (original == null || original.isBlank()) ? "file" : original;
            Path base = Paths.get("src", "main", "resources", "static", "uploads", "aplicativos", subfolder);
            Files.createDirectories(base);
            Path target = base.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String servedPath = "/uploads/aplicativos/" + subfolder + "/" + fileName;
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

            Path finalTarget = finalBase.resolve(fileName);
            if (Files.exists(finalTarget)) {
                String name = fileName;
                String ext = "";
                int dot = fileName.lastIndexOf('.');
                if (dot > 0) {
                    name = fileName.substring(0, dot);
                    ext = fileName.substring(dot);
                }
                finalTarget = finalBase.resolve(name + "-" + System.currentTimeMillis() + ext);
            }

            Files.move(tmpPath, finalTarget, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/aplicativos/" + targetSubfolder + "/" + finalTarget.getFileName().toString();
        } catch (Exception ex) {
            return servedPath;
        }
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ELIMINAR')")
    public String eliminarPost(@PathVariable Integer id, RedirectAttributes ra) {
        String nombreAplicativo = "ID " + id;
        try {
            nombreAplicativo = aplicativoService.obtener(id).getNombreAplicativo();
            aplicativoService.eliminar(id);
            ra.addFlashAttribute("success", "Aplicativo '" + nombreAplicativo + "' eliminado correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("openDeleteAplicativoId", id);
            ra.addFlashAttribute("errorAplicativoDeleteId", id);
        }
        return "redirect:/software/aplicativos";
    }

    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_EDITAR')")
    public String cambiarEstado(@PathVariable Integer id, @RequestParam("observacion") String observacion,
            RedirectAttributes ra) {
        try {
            aplicativoService.cambiarEstado(id, observacion);
            ra.addFlashAttribute("success", "El estado del aplicativo ha sido actualizado correctamente.");
        } catch (NotFoundException | BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo cambiar el estado del aplicativo: " + ex.getMessage());
        }
        return "redirect:/software/aplicativos";
    }
}
