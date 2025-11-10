package pe.edu.unasam.activos.modules.equipos.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.*;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
import pe.edu.unasam.activos.modules.activos.service.AsignacionActivoService;
import pe.edu.unasam.activos.modules.aplicativos.service.AplicativoService;
import pe.edu.unasam.activos.modules.aplicativos.dto.InstalacionAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.service.InstalacionAplicativoService;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoDTO;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoEspecificacionDTO;
import pe.edu.unasam.activos.modules.equipos.repository.*;
import pe.edu.unasam.activos.modules.equipos.service.EquipoService;
import pe.edu.unasam.activos.modules.equipos.service.EquipoEspecificacionService;
import pe.edu.unasam.activos.common.enums.EstadoEquipo;
import pe.edu.unasam.activos.common.enums.EstadoInstalacion;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.licencias.service.LicenciaService;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/equipos")
public class EquipoController {

    private final EquipoService equipoService;
    private final ActivoService activoService;
    private final InstalacionAplicativoService instalacionAplicativoService;
    private final EquipoEspecificacionService equipoEspecificacionService;
    private final AsignacionActivoService asignacionActivoService;

    private final CategoriaEquipoRepository categoriaEquipoRepository;
    private final MarcaRepository marcaRepository;
    private final ModeloRepository modeloRepository;
    private final ComponenteRepository componenteRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;
    private final AplicativoService aplicativoService;
    private final PaginationProperties paginationProperties;
    private final OficinaRepository oficinaRepository;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;
    private final LicenciaService licenciaService;
    @org.springframework.beans.factory.annotation.Value("${app.installable.tipos:Ofimática,Navegador,Desarrollo,Utilidad,Seguridad,Antivirus,Middleware}")
    private String installableTiposProp;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining("\n"));
    }

    private void loadFormModelData(Model model) {
        // Datos para formularios
        model.addAttribute("categorias", categoriaEquipoRepository.findAll());
        model.addAttribute("modelos", modeloRepository.findAll());
        model.addAttribute("marcas", marcaRepository.findAll());
        model.addAttribute("componentes", componenteRepository.findAll());
        model.addAttribute("categoriasComponentes", categoriaComponenteRepository.findAll());
        Set<String> tiposInstalables = aplicativoService.parseTiposInstalables(installableTiposProp);
        var aplicativosFiltrados = aplicativoService.listarInstalablesActivos(tiposInstalables);
        model.addAttribute("aplicativos", aplicativosFiltrados);
        model.addAttribute("oficinas", oficinaRepository.findAll());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        var licencias = licenciaService.listarTodasConRelaciones();
        model.addAttribute("licencias", licencias);
        Map<Integer, String> licenciasPorApp = licenciaService.mapLicenciasPorAplicativos(aplicativosFiltrados);
        model.addAttribute("licenciasPorApp", licenciasPorApp);
        // Estados para el selector
        model.addAttribute("estadoEquipos", EstadoEquipo.values());
        model.addAttribute("estadoInstalaciones", EstadoInstalacion.values());
    }

    // Mapper configurado para soportar Java Time (LocalDate) y ser tolerante con
    // payloads
    private ObjectMapper buildMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return mapper;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('EQUIPOS_ACCEDER')")
    public String listar(@RequestParam(value = "query", required = false) String query,
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(value = "oficina", required = false) String oficinaParam,
            @RequestParam(value = "origen", required = false) String origenParam,
            @RequestParam(value = "proveedorId", required = false) Integer proveedorId,
            @RequestParam(value = "estado", required = false) String estadoParam,
            @RequestParam(value = "fragment", required = false) Boolean fragment,
            Model model) {
        try {
            // Parseo robusto del filtro de estado (evita errores con valores vacíos)
            EstadoEquipo estado = null;
            if (estadoParam != null && !estadoParam.isBlank()) {
                try {
                    estado = EstadoEquipo.valueOf(estadoParam.trim());
                } catch (IllegalArgumentException ignored) {
                    estado = null;
                }
            }

            // Soporte para valores placeholder en selects ("oficinas", "origenes")
            Integer oficina = null;
            if (oficinaParam != null && !oficinaParam.isBlank() && !"oficinas".equalsIgnoreCase(oficinaParam.trim())) {
                try {
                    oficina = Integer.valueOf(oficinaParam.trim());
                } catch (NumberFormatException ignored) {
                    oficina = null;
                }
            }

            Integer origen = null;
            if (origenParam != null && !origenParam.isBlank() && !"origenes".equalsIgnoreCase(origenParam.trim())) {
                try {
                    origen = Integer.valueOf(origenParam.trim());
                } catch (NumberFormatException ignored) {
                    origen = null;
                }
            }
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<EquipoDTO.Response> page;
            try {
                page = equipoService.getAll(query, oficina, origen, proveedorId, estado, normalizedPageable);
            } catch (Exception exListado) {
                model.addAttribute("warning", "No se pudo cargar la lista de equipos: " + exListado.getMessage());
                page = Page.empty(normalizedPageable);
            }
            model.addAttribute("equipoPage", page);
            model.addAttribute("query", query);
            model.addAttribute("oficinaId", oficina);
            model.addAttribute("origenId", origen);
            model.addAttribute("proveedorId", proveedorId);
            model.addAttribute("estado", estado);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            loadFormModelData(model);

            // Objetos base separados para registro
            if (!model.containsAttribute("activo")) {
                model.addAttribute("activo", new ActivoDTO.Request());
            }
            if (!model.containsAttribute("equipo")) {
                model.addAttribute("equipo", new EquipoDTO.Request());
            }

            if (Boolean.TRUE.equals(fragment)) {
                return "inventario/equipos/equipos-list :: equipoList";
            }
            return "inventario/equipos/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar equipos", e);
        }
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('EQUIPOS_CREAR')")
    @Transactional
    public String crear(@Valid @ModelAttribute("activo") ActivoDTO.Request activo,
            BindingResult activoResult,
            @Valid @ModelAttribute("equipo") EquipoDTO.Request equipo,
            BindingResult equipoResult,
            @RequestParam(value = "especificacionesJson", required = false) String especificacionesJson,
            @RequestParam(value = "instalacionesJson", required = false) String instalacionesJson,
            @RequestParam(value = "idOficina", required = false) Integer idOficina,
            RedirectAttributes ra) {
        try {
            if (activoResult.hasErrors() || equipoResult.hasErrors()) {
                if (activoResult.hasErrors()) {
                    ra.addFlashAttribute("org.springframework.validation.BindingResult.activo", activoResult);
                    ra.addFlashAttribute("activo", activo);
                }
                if (equipoResult.hasErrors()) {
                    ra.addFlashAttribute("org.springframework.validation.BindingResult.equipo", equipoResult);
                    ra.addFlashAttribute("equipo", equipo);
                }
                String mensaje = (activoResult.hasErrors() ? buildErrorMessage(activoResult) : "") +
                        (equipoResult.hasErrors()
                                ? (activoResult.hasErrors() ? "\n" : "") + buildErrorMessage(equipoResult)
                                : "");
                ra.addFlashAttribute("error",
                        mensaje.isBlank() ? "Validación fallida al registrar el equipo." : mensaje);
                ra.addFlashAttribute("modalCrearError", true);
                return "redirect:/equipos/equipos";
            }

            // Finalizar rutas temporales si corresponde
            try {
                if (activo != null) {
                    activo.setRutaDocumento(finalizeTmpIfNeeded(activo.getRutaDocumento(), "documentos"));
                    activo.setRutaImagen(finalizeTmpIfNeeded(activo.getRutaImagen(), "imagenes"));
                }
            } catch (Exception ignored) {
            }

            // 1) Crear Activo
            ActivoDTO.Response activoResp = activoService.create(activo);

            // 2) Crear Equipo vinculado al activo
            equipo.setIdActivo(activoResp.getIdActivo());
            EquipoDTO.Response equipoResp = equipoService.create(equipo);

            // 2.1) Asignar a oficina si se seleccionó en el formulario (opcional)
            try {
                if (idOficina != null) {
                    asignacionActivoService.gestionarAsignacion(activoResp.getIdActivo(), idOficina);
                }
            } catch (Exception exAsignacion) {
                // Registrar advertencia sin bloquear registro principal
                Object existingWarningObj = ra.getFlashAttributes().get("warning");
                String existingWarning = existingWarningObj instanceof String ? (String) existingWarningObj : "";
                String newWarning = (existingWarning.isBlank() ? "" : existingWarning + "\n")
                        + "No se pudo asignar oficina: " + exAsignacion.getMessage();
                ra.addFlashAttribute("warning", newWarning);
            }

            // 3) Procesar especificaciones e instalaciones enviadas como JSON opcional
            StringBuilder warnings = new StringBuilder();
            ObjectMapper mapper = buildMapper();

            // Especificaciones
            List<EquipoEspecificacionDTO.Request> especReqs = Collections.emptyList();
            try {
                if (especificacionesJson != null && !especificacionesJson.isBlank()) {
                    especReqs = mapper.readValue(especificacionesJson,
                            new TypeReference<List<EquipoEspecificacionDTO.Request>>() {
                            });
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer especificaciones: ").append(parseEx.getMessage()).append("\n");
            }
            for (EquipoEspecificacionDTO.Request s : especReqs) {
                try {
                    s.setIdEquipo(equipoResp.getIdEquipo());
                    equipoEspecificacionService.crear(s);
                } catch (Exception ex) {
                    warnings.append("Especificación falló (comp ").append(s.getIdComponente()).append("): ")
                            .append(ex.getMessage()).append("\n");
                }
            }

            // Instalaciones
            List<InstalacionAplicativoDTO.Request> instReqs = Collections.emptyList();
            try {
                if (instalacionesJson != null && !instalacionesJson.isBlank()) {
                    instReqs = mapper.readValue(instalacionesJson,
                            new TypeReference<List<InstalacionAplicativoDTO.Request>>() {
                            });
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer instalaciones: ").append(parseEx.getMessage()).append("\n");
            }
            for (InstalacionAplicativoDTO.Request i : instReqs) {
                try {
                    i.setIdEquipo(equipoResp.getIdEquipo());
                    instalacionAplicativoService.crear(i);
                } catch (Exception ex) {
                    warnings.append("Instalación falló (licencia ").append(i.getIdLicencia()).append("): ")
                            .append(ex.getMessage()).append("\n");
                }
            }

            ra.addFlashAttribute("success", "Equipo registrado correctamente.");
            if (warnings.length() > 0) {
                ra.addFlashAttribute("warning", warnings.toString());
            }
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al registrar el equipo: " + ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/equipos/equipos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public String editarEquipo(@PathVariable Integer id, Model model) {
        try {
            // Cargar DTO para edición
            EquipoDTO.Response editForm = equipoService.getById(id);
            model.addAttribute("editForm", editForm);
            loadFormModelData(model);
            // Mapa seguro: idComponente -> idCategoriaComponente (evita indexación en
            // plantilla)
            try {
                var comps = componenteRepository.findAll();
                java.util.Map<Integer, Integer> categoriaPorComponente = comps.stream()
                        .filter(c -> c != null)
                        .collect(java.util.stream.Collectors.toMap(
                                c -> c.getIdComponente(),
                                c -> {
                                    var cat = c.getCategoriaComponente();
                                    return (cat != null) ? cat.getIdCategoriaComponente() : null;
                                },
                                (a, b) -> a // si hay duplicados, mantener el primero
                        ));
                model.addAttribute("categoriaPorComponente", categoriaPorComponente);
            } catch (Exception ignored) {
            }
            // Datos del activo asociado para prellenar en el modal de edición
            if (editForm != null && editForm.getIdActivo() != null) {
                try {
                    ActivoDTO.Response activoEdit = activoService.getActivoById(editForm.getIdActivo());
                    model.addAttribute("activoEdit", activoEdit);
                } catch (Exception ignored) {
                    // Si no se puede cargar el activo, se omite sin romper la vista
                }
                // Preselección de oficina actual del activo (si hay asignación abierta)
                try {
                    Integer oficinaActualId = asignacionActivoService
                            .obtenerIdOficinaActualPorActivo(editForm.getIdActivo());
                    model.addAttribute("oficinaActualId", oficinaActualId);
                } catch (Exception ignored) {
                }
            }

            // Preselección segura de marca basada en el modelo actual (evitar indexación en
            // plantilla)
            Integer marcaActualId = null;
            try {
                if (editForm != null && editForm.getIdModelo() != null) {
                    var modeloSel = modeloRepository.findById(editForm.getIdModelo()).orElse(null);
                    if (modeloSel != null && modeloSel.getMarca() != null) {
                        marcaActualId = modeloSel.getMarca().getIdMarca();
                    }
                }
            } catch (Exception ignored) {
            }
            model.addAttribute("marcaActualId", marcaActualId);

            // Listas existentes para el equipo
            var especificaciones = equipoEspecificacionService.listarTodasPorEquipo(id);
            if (especificaciones == null)
                especificaciones = java.util.Collections.emptyList();
            model.addAttribute("especificaciones", especificaciones);
            var instalaciones = instalacionAplicativoService.listarPorEquipo(id);
            if (instalaciones == null)
                instalaciones = java.util.Collections.emptyList();
            model.addAttribute("instalaciones", instalaciones);
            // Corregido: nombre de plantilla con mayúsculas para coincidir con el archivo
            return "inventario/equipos/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar equipo: " + e.getMessage(), e);
        }
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('APLICATIVOS_ACCEDER')")
    public String detalleEquipo(@PathVariable Integer id, Model model) {
        try {
            EquipoDTO.Response equipo = equipoService.getById(id);
            model.addAttribute("equipo", equipo);
            List<EquipoEspecificacionDTO.Response> especificaciones;
            try {
                especificaciones = equipoEspecificacionService.listarPorEquipo(id);
            } catch (Exception e) {
                especificaciones = Collections.emptyList();
            }
            model.addAttribute("especificaciones",
                    especificaciones != null ? especificaciones : Collections.emptyList());

            List<InstalacionAplicativoDTO.Response> instalaciones;
            try {
                instalaciones = instalacionAplicativoService.listarPorEquipo(id);
            } catch (Exception e) {
                instalaciones = Collections.emptyList();
            }
            model.addAttribute("instalaciones", instalaciones != null ? instalaciones : Collections.emptyList());

            return "inventario/equipos/modal/DetalleModal :: detalle";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar detalle del equipo: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public String actualizarEquipo(@PathVariable Integer id,
            @Valid @ModelAttribute("equipo") EquipoDTO.Request request,
            BindingResult bindingResult,
            @ModelAttribute("activo") ActivoDTO.Request activo,
            @RequestParam(value = "especificacionesJson", required = false) String especificacionesJson,
            @RequestParam(value = "instalacionesJson", required = false) String instalacionesJson,
            @RequestParam(value = "idOficina", required = false) Integer idOficina,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("org.springframework.validation.BindingResult.equipo", bindingResult);
                ra.addFlashAttribute("equipo", request);
                ra.addFlashAttribute("errorEquipoId", id);
                ra.addFlashAttribute("error", buildErrorMessage(bindingResult));
                return "redirect:/equipos/equipos";
            }
            // 1) Actualizar equipo
            EquipoDTO.Response equipoActualizado = equipoService.update(id, request);

            // 2) Actualizar datos del activo asociado (si existe)
            if (equipoActualizado.getIdActivo() != null) {
                try {
                    // Finalizar rutas temporales si se subieron nuevos archivos
                    activo.setRutaDocumento(finalizeTmpIfNeeded(activo.getRutaDocumento(), "documentos"));
                    activo.setRutaImagen(finalizeTmpIfNeeded(activo.getRutaImagen(), "imagenes"));

                    // Llamar al método de actualización principal del activo.
                    // El servicio se encargará de manejar los campos nulos o vacíos.
                    activoService.update(equipoActualizado.getIdActivo(), activo);
                } catch (Exception exActivo) {
                    // Registrar advertencia sin bloquear actualización principal del equipo
                    Object existingWarningObj = ra.getFlashAttributes().get("warning");
                    String existingWarning = existingWarningObj instanceof String ? (String) existingWarningObj : ""; //
                    String newWarning = (existingWarning.isBlank() ? "" : existingWarning + "\n")
                            + "No se pudo actualizar datos del activo: " + exActivo.getMessage();
                    ra.addFlashAttribute("warning", newWarning);
                }
                // Asignación opcional de oficina durante la edición
                // El nuevo método gestiona la asignación, cambio o desasignación.
                try {
                    asignacionActivoService.gestionarAsignacion(equipoActualizado.getIdActivo(), idOficina);
                } catch (Exception exAsignacion) {
                    Object existingWarningObj = ra.getFlashAttributes().get("warning");
                    String existingWarning = existingWarningObj instanceof String ? (String) existingWarningObj : "";
                    String newWarning = (existingWarning.isBlank() ? "" : existingWarning + "\n")
                            + "No se pudo gestionar la asignación de oficina: " + exAsignacion.getMessage();
                    ra.addFlashAttribute("warning", newWarning);
                }
            }

            // 3. Sincronizar colecciones (Especificaciones e Instalaciones)
            StringBuilder warnings = new StringBuilder();
            ObjectMapper mapper = buildMapper();

            // Sincronizar Especificaciones: el frontend solo envía la lista deseada
            try {
                if (especificacionesJson != null && !especificacionesJson.isBlank()) {
                    List<EquipoEspecificacionDTO.Request> specs = mapper.readValue(especificacionesJson,
                            new TypeReference<List<EquipoEspecificacionDTO.Request>>() {
                            });
                    equipoEspecificacionService.sincronizar(id, specs);
                } else {
                    // Si no se envía JSON, significa que se deben eliminar todas
                    equipoEspecificacionService.sincronizar(id, Collections.emptyList());
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer especificaciones: ").append(parseEx.getMessage()).append("\n");
            }

            // Sincronizar Instalaciones
            try {
                if (instalacionesJson != null && !instalacionesJson.isBlank()) {
                    List<InstalacionAplicativoDTO.Request> installs = mapper.readValue(instalacionesJson,
                            new TypeReference<List<InstalacionAplicativoDTO.Request>>() {
                            });
                    instalacionAplicativoService.sincronizar(id, installs);
                } else {
                    // Si no se envía JSON, significa que se deben desactivar todas
                    instalacionAplicativoService.sincronizar(id, Collections.emptyList());
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer instalaciones: ").append(parseEx.getMessage()).append("\n");
            }

            ra.addFlashAttribute("success", "Equipo actualizado correctamente.");
            if (warnings.length() > 0) {
                ra.addFlashAttribute("warning", warnings.toString());
            }
        } catch (NotFoundException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorEquipoId", id);
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorEquipoId", id);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al actualizar el equipo: " + ex.getMessage());
            ra.addFlashAttribute("errorEquipoId", id);
        }
        return "redirect:/equipos/equipos";
    }

    // ==================== Subida de archivos (Imagen del Equipo)
    @ResponseBody
    @PostMapping("/upload/imagen")
    @PreAuthorize("hasAnyAuthority('EQUIPOS_CREAR','EQUIPOS_EDITAR')")
    public ResponseEntity<Map<String, String>> uploadImagen(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    @ResponseBody
    @PostMapping("/upload/documento")
    @PreAuthorize("hasAnyAuthority('EQUIPOS_CREAR','EQUIPOS_EDITAR')")
    public ResponseEntity<Map<String, String>> uploadDocumento(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    private ResponseEntity<Map<String, String>> handleUpload(MultipartFile file, String subfolder) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Archivo vacío"));
            }
            String original = file.getOriginalFilename();
            String fileName = (original == null || original.isBlank()) ? "file" : original;

            Path base = Paths.get("src", "main", "resources", "static", "uploads", "equipos", subfolder);
            Files.createDirectories(base);
            // Guardar con el nombre original sin alterar
            Path target = base.resolve(fileName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // Limpieza oportunista: eliminar archivos en tmp con más de 5 minutos
            if ("tmp".equals(subfolder)) {
                cleanupTmpOlderThan(java.time.Duration.ofMinutes(5));
            }
            String servedPath = "/uploads/equipos/" + subfolder + "/" + fileName;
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
            String prefix = "/uploads/equipos/tmp/";
            if (!servedPath.startsWith(prefix))
                return servedPath;

            String remainder = servedPath.substring(prefix.length());
            Path tmpPath = Paths.get("src", "main", "resources", "static", "uploads", "equipos", "tmp", remainder);
            String fileName = remainder;
            if (remainder.contains("__")) {
                String[] parts = remainder.split("__", 2);
                fileName = parts.length == 2 ? parts[1] : remainder;
            }

            if (!Files.exists(tmpPath))
                return servedPath;

            Path finalBase = Paths.get("src", "main", "resources", "static", "uploads", "equipos", targetSubfolder);
            Files.createDirectories(finalBase);

            // Evitar colisiones simples: si existe, agregar sufijo único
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
            return "/uploads/equipos/" + targetSubfolder + "/" + finalTarget.getFileName().toString();
        } catch (Exception ex) {
            return servedPath; // fallback silencioso
        }
    }

    // Elimina archivos temporales de "uploads/equipos/tmp" con antigüedad mayor al
    // TTL indicado
    private void cleanupTmpOlderThan(java.time.Duration ttl) {
        try {
            Path tmpBase = Paths.get("src", "main", "resources", "static", "uploads", "equipos", "tmp");
            if (!Files.exists(tmpBase))
                return;
            long now = System.currentTimeMillis();
            long maxAgeMs = ttl.toMillis();
            try (java.util.stream.Stream<Path> paths = Files.list(tmpBase)) {
                paths.forEach(p -> {
                    try {
                        if (Files.isRegularFile(p)) {
                            long lastMod = Files.getLastModifiedTime(p).toMillis();
                            if (now - lastMod > maxAgeMs) {
                                Files.deleteIfExists(p);
                            }
                        }
                    } catch (Exception ignored) {
                    }
                });
            }
        } catch (Exception ignored) {
        }
    }

    @PostMapping("/cambiar-estado/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public String cambiarEstado(@PathVariable Integer id, @RequestParam("observacion") String observacion,
            RedirectAttributes ra) {
        try {
            equipoService.cambiarEstado(id, observacion);
            ra.addFlashAttribute("success", "El estado del equipo ha sido actualizado correctamente.");
        } catch (NotFoundException | BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo cambiar el estado del equipo: " + ex.getMessage());
        }
        return "redirect:/equipos/equipos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_ELIMINAR')")
    public String eliminarEquipo(@PathVariable Integer id, RedirectAttributes ra) {
        String codigoEquipo = "ID " + id;
        try {
            EquipoDTO.Response equipoParaEliminar = equipoService.getById(id);
            Integer idActivo = equipoParaEliminar.getIdActivo();
            codigoEquipo = equipoParaEliminar.getCodigoEquipo();

            StringBuilder warnings = new StringBuilder();

            try {
                equipoEspecificacionService.eliminarPorEquipo(id);
            } catch (Exception ex) {
                warnings.append("No se pudieron limpiar las especificaciones: ").append(ex.getMessage()).append("\n");
            }

            try {
                instalacionAplicativoService.desactivarPorEquipo(id);
            } catch (Exception ex) {
                warnings.append("No se pudieron desactivar las instalaciones: ").append(ex.getMessage()).append("\n");
            }

            equipoService.delete(id);
            if (idActivo != null) {
                try {
                    // Marcar asignación del activo como DADO_DE_BAJA y colocar fecha de devolución
                    try {
                        asignacionActivoService.darDeBajaPorActivo(idActivo);
                    } catch (Exception exAsign) {
                        warnings.append("No se pudo marcar asignación como DADO_DE_BAJA: ")
                                .append(exAsign.getMessage()).append("\n");
                    }
                    activoService.delete(idActivo);
                } catch (Exception exActivo) {
                    warnings.append("Advertencia: No se pudo eliminar el activo asociado (ID: ").append(idActivo)
                            .append("): ").append(exActivo.getMessage()).append("\n");
                }
            }

            ra.addFlashAttribute("success", "El equipo '" + codigoEquipo + "' fue eliminado correctamente.");
            if (warnings.length() > 0) {
                ra.addFlashAttribute("warning", warnings.toString());
            }
        } catch (NotFoundException ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar: El equipo con ID " + id + " no fue encontrado.");
            ra.addFlashAttribute("errorEquipoDeleteId", id);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Error al eliminar el equipo '" + codigoEquipo + "': " + ex.getMessage());
            ra.addFlashAttribute("errorEquipoDeleteId", id);
            ra.addFlashAttribute("errorEquipoDeleteNombre", codigoEquipo);
        }
        return "redirect:/equipos/equipos";
    }
}
