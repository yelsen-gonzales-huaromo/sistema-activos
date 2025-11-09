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
            // Estados para el selector
            model.addAttribute("estadoEquipos", EstadoEquipo.values());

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
                        mensaje.isBlank() ? "Validación fallida al registrar activo y equipo." : mensaje);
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

            // 3) Procesar especificaciones e instalaciones enviadas como JSON opcional
            StringBuilder warnings = new StringBuilder();
            ObjectMapper mapper = new ObjectMapper();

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
                    warnings.append("Instalación falló (app ").append(i.getIdAplicativo()).append("): ")
                            .append(ex.getMessage()).append("\n");
                }
            }

            ra.addFlashAttribute("success", "Activo y equipo registrados correctamente.");
            if (warnings.length() > 0) {
                ra.addFlashAttribute("warning", warnings.toString());
            }
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al registrar activo/equipo: " + ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/equipos/equipos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public String editarEquipo(@PathVariable Integer id, Model model) {
        try {
            // Cargar DTO para edición
            model.addAttribute("editForm", equipoService.getById(id));
            // Catálogos necesarios (alineado a listar, como en Licencias)
            model.addAttribute("categorias", categoriaEquipoRepository.findAll());
            model.addAttribute("modelos", modeloRepository.findAll());
            model.addAttribute("marcas", marcaRepository.findAll());
            model.addAttribute("estadoEquipos", EstadoEquipo.values());
            model.addAttribute("estadoInstalaciones", EstadoInstalacion.values());
            // Paso extra: datos auxiliares que se usan en crear (consistencia de modales)
            model.addAttribute("componentes", componenteRepository.findAll());
            model.addAttribute("categoriasComponentes", categoriaComponenteRepository.findAll());
            java.util.Set<String> tiposInstalablesEdit = aplicativoService.parseTiposInstalables(installableTiposProp);
            var aplicativosFiltradosEdit = aplicativoService.listarInstalablesActivos(tiposInstalablesEdit);
            model.addAttribute("aplicativos", aplicativosFiltradosEdit);
            model.addAttribute("oficinas", oficinaRepository.findAll());
            model.addAttribute("origenes", origenRepository.findAll());

            // Mapear licencias por aplicativo (alineado con listar)
            var licencias = licenciaService.listarTodasConRelaciones();
            model.addAttribute("licencias", licencias);
            Map<Integer, String> licenciasPorApp = licenciaService.mapLicenciasPorAplicativos(aplicativosFiltradosEdit);
            model.addAttribute("licenciasPorApp", licenciasPorApp);

            // Listas existentes para el equipo
            model.addAttribute("especificaciones", equipoEspecificacionService.listarPorEquipo(id));
            model.addAttribute("instalaciones", instalacionAplicativoService.listarPorEquipo(id));
            return "inventario/equipos/modal/editarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar equipo: " + e.getMessage(), e);
        }
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_ACCEDER')")
    public String detalleEquipo(@PathVariable Integer id, Model model) {
        try {
            model.addAttribute("equipo", equipoService.getById(id));
            model.addAttribute("especificaciones", equipoEspecificacionService.listarPorEquipo(id));
            model.addAttribute("instalaciones", instalacionAplicativoService.listarPorEquipo(id));
            return "inventario/equipos/modal/DetalleModal :: detalle";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar detalle: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public String actualizarEquipo(@PathVariable Integer id,
            @Valid @ModelAttribute("equipo") EquipoDTO.Request request,
            BindingResult bindingResult,
            @RequestParam(value = "rutaDocumento", required = false) String rutaDocumento,
            @RequestParam(value = "rutaImagen", required = false) String rutaImagen,
            @RequestParam(value = "especificacionesJson", required = false) String especificacionesJson,
            @RequestParam(value = "instalacionesJson", required = false) String instalacionesJson,
            @RequestParam(value = "especificacionesEliminarJson", required = false) String especificacionesEliminarJson,
            @RequestParam(value = "instalacionesEliminarJson", required = false) String instalacionesEliminarJson,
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

            // 2) Actualizar rutas del activo asociado (si existe)
            if (equipoActualizado.getIdActivo() != null) {
                try {
                    // Finalizar rutas temporales si corresponde antes de persistir
                    String finalizedDocumento = finalizeTmpIfNeeded(rutaDocumento, "documentos");
                    String finalizedImagen = finalizeTmpIfNeeded(rutaImagen, "imagenes");
                    activoService.updateRutas(equipoActualizado.getIdActivo(), finalizedDocumento, finalizedImagen);
                } catch (Exception exRutas) {
                    // Registrar advertencia sin bloquear actualización principal del equipo
                    Object existingWarningObj = ra.getFlashAttributes().get("warning");
                    String existingWarning = existingWarningObj instanceof String ? (String) existingWarningObj : "";
                    String newWarning = (existingWarning.isBlank() ? "" : existingWarning + "\n")
                            + "No se pudo actualizar rutas del activo: " + exRutas.getMessage();
                    ra.addFlashAttribute("warning", newWarning);
                }
            }

            // (métodos de subida ubicados más abajo)
            // Upsert y eliminaciones de especificaciones e instalaciones
            StringBuilder warnings = new StringBuilder();
            ObjectMapper mapper = new ObjectMapper();

            // Especificaciones: upsert
            try {
                if (especificacionesJson != null && !especificacionesJson.isBlank()) {
                    List<EquipoEspecificacionDTO.Request> specs = mapper.readValue(especificacionesJson,
                            new TypeReference<List<EquipoEspecificacionDTO.Request>>() {
                            });
                    for (EquipoEspecificacionDTO.Request s : specs) {
                        s.setIdEquipo(id);
                        try {
                            equipoEspecificacionService.actualizar(s);
                        } catch (NotFoundException nf) {
                            try {
                                equipoEspecificacionService.crear(s);
                            } catch (Exception ex) {
                                warnings.append("Especificación upsert falló (comp ").append(s.getIdComponente())
                                        .append("): ")
                                        .append(ex.getMessage()).append("\n");
                            }
                        } catch (Exception ex) {
                            warnings.append("Especificación actualización falló (comp ").append(s.getIdComponente())
                                    .append("): ")
                                    .append(ex.getMessage()).append("\n");
                        }
                    }
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer especificaciones: ").append(parseEx.getMessage()).append("\n");
            }

            // Especificaciones: eliminar
            try {
                if (especificacionesEliminarJson != null && !especificacionesEliminarJson.isBlank()) {
                    // Se espera un array de objetos con idComponente
                    class SpecDel {
                        public Integer idComponente;
                    }
                    List<SpecDel> delSpecs = mapper.readValue(especificacionesEliminarJson,
                            new TypeReference<List<SpecDel>>() {
                            });
                    for (SpecDel d : delSpecs) {
                        try {
                            equipoEspecificacionService.eliminar(id, d.idComponente);
                        } catch (Exception ex) {
                            warnings.append("No se pudo eliminar espec (comp ").append(d.idComponente).append("): ")
                                    .append(ex.getMessage()).append("\n");
                        }
                    }
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer lista de eliminaciones de especificaciones: ")
                        .append(parseEx.getMessage()).append("\n");
            }

            // Instalaciones: upsert
            try {
                if (instalacionesJson != null && !instalacionesJson.isBlank()) {
                    List<InstalacionAplicativoDTO.Request> installs = mapper.readValue(instalacionesJson,
                            new TypeReference<List<InstalacionAplicativoDTO.Request>>() {
                            });
                    for (InstalacionAplicativoDTO.Request i : installs) {
                        i.setIdEquipo(id);
                        try {
                            instalacionAplicativoService.actualizar(i);
                        } catch (NotFoundException nf) {
                            try {
                                instalacionAplicativoService.crear(i);
                            } catch (Exception ex) {
                                warnings.append("Instalación upsert falló (app ").append(i.getIdAplicativo())
                                        .append("): ")
                                        .append(ex.getMessage()).append("\n");
                            }
                        } catch (Exception ex) {
                            warnings.append("Instalación actualización falló (app ").append(i.getIdAplicativo())
                                    .append("): ")
                                    .append(ex.getMessage()).append("\n");
                        }
                    }
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer instalaciones: ").append(parseEx.getMessage()).append("\n");
            }

            // Instalaciones: eliminar
            try {
                if (instalacionesEliminarJson != null && !instalacionesEliminarJson.isBlank()) {
                    class InstDel {
                        public Integer idAplicativo;
                    }
                    List<InstDel> delInsts = mapper.readValue(instalacionesEliminarJson,
                            new TypeReference<List<InstDel>>() {
                            });
                    for (InstDel d : delInsts) {
                        try {
                            instalacionAplicativoService.eliminar(id, d.idAplicativo);
                        } catch (Exception ex) {
                            warnings.append("No se pudo eliminar instalación (app ").append(d.idAplicativo)
                                    .append("): ")
                                    .append(ex.getMessage()).append("\n");
                        }
                    }
                }
            } catch (Exception parseEx) {
                warnings.append("No se pudo leer lista de eliminaciones de instalaciones: ")
                        .append(parseEx.getMessage()).append("\n");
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
    // ====================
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
            String sanitized = (original == null ? "file" : original.replaceAll("[^A-Za-z0-9._-]", "_"));
            String uid = java.util.UUID.randomUUID().toString();
            Path base = Paths.get("src", "main", "resources", "static", "uploads", "equipos", subfolder);
            Files.createDirectories(base);
            String flatName = uid + "__" + sanitized;
            Path target = base.resolve(flatName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            // Limpieza oportunista: eliminar archivos en tmp con más de 5 minutos
            if ("tmp".equals(subfolder)) {
                cleanupTmpOlderThan(java.time.Duration.ofMinutes(5));
            }
            String servedPath = "/uploads/equipos/" + subfolder + "/" + flatName;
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

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('EQUIPOS_ELIMINAR')")
    public String eliminarEquipo(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            equipoService.delete(id);
            ra.addFlashAttribute("success", "Equipo eliminado correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", ex.getMessage() != null ? ex.getMessage() : "No se pudo eliminar el equipo.");
            try {
                EquipoDTO.Response eq = equipoService.getById(id);
                if (eq != null && eq.getCodigoEquipo() != null) {
                    ra.addFlashAttribute("errorEquipoDeleteNombre", eq.getCodigoEquipo());
                }
            } catch (Exception ignored) {
            }
            ra.addFlashAttribute("errorEquipoDeleteId", id);
        }
        return "redirect:/equipos/equipos";
    }
}
