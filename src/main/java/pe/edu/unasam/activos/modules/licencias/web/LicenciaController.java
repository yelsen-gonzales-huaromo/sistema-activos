package pe.edu.unasam.activos.modules.licencias.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.modules.activos.repository.ActivoRepository;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.licencias.dto.LicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.service.LicenciaService;
import pe.edu.unasam.activos.modules.licencias.service.LicenciaAsignacionService;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
import pe.edu.unasam.activos.modules.licencias.domain.Licencia;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Origen;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;
import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/software/licencias")
public class LicenciaController {

    private final LicenciaService licenciaService;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final ActivoRepository activoRepository;
    private final ActivoService activoService;
    private final AplicativoRepository aplicativoRepository;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;
    private final PaginationProperties paginationProperties;
    private final OficinaRepository oficinaRepository;
    private final LicenciaRepository licenciaRepository;
    private final LicenciaAsignacionService asignacionService;

    @GetMapping
    @PreAuthorize("hasAuthority('LICENCIAS_ACCEDER')")
    public String listarLicencias(@RequestParam(value = "query", required = false) String query,
            @RequestParam(value = "estado", required = false) EstadoLicencia estado,
            @RequestParam(value = "tipoLicenciaId", required = false) Integer tipoLicenciaId,
            @PageableDefault(size = 10) Pageable pageable,
            @RequestParam(value = "fragment", required = false) Boolean fragment,
            Model model) {
        int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
        Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
        Page<LicenciaDTO.Response> page = licenciaService.getAllLicencias(query, estado, tipoLicenciaId,
                normalizedPageable);
        model.addAttribute("licenciaPage", page);
        model.addAttribute("query", query);
        model.addAttribute("estado", estado);
        model.addAttribute("tipoLicenciaId", tipoLicenciaId);
        model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
        model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
        model.addAttribute("estadoLicencias", EstadoLicencia.values());
        // datos para formularios
        model.addAttribute("tipoLicencias", tipoLicenciaRepository.findAll());
        model.addAttribute("activos", activoRepository.findAll());
        model.addAttribute("aplicativos", aplicativoRepository.findAll());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());

        if (Boolean.TRUE.equals(fragment)) {
            return "software/licencias/licencias-list :: licenciaList";
        }
        // objeto base para crear
        model.addAttribute("licencia", new LicenciaDTO.Request());
        return "software/licencias/index";
    }

    // DTO simple para opciones de selects (id/label)
    public static class OptionDTO {
        public Integer id;
        public String label;

        public OptionDTO(Integer id, String label) {
            this.id = id;
            this.label = label;
        }
    }

    @GetMapping("/options")
    @ResponseBody
    public java.util.Map<String, java.util.List<OptionDTO>> getOptions() {
        java.util.Map<String, java.util.List<OptionDTO>> map = new java.util.HashMap<>();
        java.util.List<OptionDTO> aplicativos = aplicativoRepository.findAll().stream()
                .map((Aplicativo a) -> new OptionDTO(a.getIdAplicativo(), a.getNombreAplicativo()))
                .toList();
        java.util.List<OptionDTO> tipos = tipoLicenciaRepository.findAll().stream()
                .map((TipoLicencia t) -> new OptionDTO(t.getIdTipoLicencia(), t.getTipoLicencia()))
                .toList();
        java.util.List<OptionDTO> origenes = origenRepository.findAll().stream()
                .map((Origen o) -> new OptionDTO(o.getIdOrigen(), o.getNombreOrigen()))
                .toList();
        java.util.List<OptionDTO> proveedores = proveedorRepository.findAll().stream()
                .map((Proveedor p) -> new OptionDTO(p.getIdProveedor(), p.getNombreProveedor()))
                .toList();
        map.put("aplicativos", aplicativos);
        map.put("tipoLicencias", tipos);
        map.put("origenes", origenes);
        map.put("proveedores", proveedores);
        return map;
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_ACCEDER')")
    public String detalleLicencia(@PathVariable Integer id, Model model) {
        LicenciaDTO.Response licencia = licenciaService.getLicenciaById(id);
        model.addAttribute("licencia", licencia);
        return "software/licencias/modal/detalleModal :: detalle";
    }

    @GetMapping("/asignar/{licenciaId}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String asignarForm(@PathVariable Integer licenciaId, Model model) {
        Licencia licencia = licenciaRepository.findById(licenciaId).orElse(null);
        model.addAttribute("licencia", licencia);
        model.addAttribute("oficinas", oficinaRepository.findAll());
        return "software/licencias/modal/asignarModal :: asignarForm";
    }

    @PostMapping("/asignar/{licenciaId}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String asignarGuardar(@PathVariable Integer licenciaId,
            @RequestParam("idOficina") Integer idOficina,
            @RequestParam("cantidad") Integer cantidad,
            @RequestParam(value = "observacion", required = false) String observacion,
            RedirectAttributes redirectAttributes) {
        try {
            asignacionService.asignar(licenciaId, idOficina, cantidad, observacion);
            redirectAttributes.addFlashAttribute("success", "Licencia asignada correctamente");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/software/licencias";
    }

    // API: Licencias por aplicativo, solo activas y libres/disponibles
    @GetMapping("/api/by-aplicativo/{idAplicativo}")
    @ResponseBody
    public java.util.List<LicenciaDTO.Response> listarPorAplicativo(@PathVariable("idAplicativo") Integer idAplicativo) {
        try {
            // Filtro estandarizado: por id de aplicativo, sin fallback
            return licenciaService.getDisponiblesByAplicativoId(idAplicativo);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al listar licencias por aplicativo", e);
        }
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String editarLicencia(@PathVariable Integer id, Model model) {
        model.addAttribute("editForm", licenciaService.getLicenciaById(id));
        model.addAttribute("tipoLicencias", tipoLicenciaRepository.findAll());
        model.addAttribute("activos", activoRepository.findAll());
        model.addAttribute("aplicativos", aplicativoRepository.findAll());
        // Requeridos por el paso 1 del modal editar (alineado al crear)
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        return "software/licencias/modal/editarModal :: editarForm";
    }

    @PostMapping
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    public String crearLicencia(@ModelAttribute("licencia") LicenciaDTO.Request request,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("error", "Validación fallida al crear licencia.");
                ra.addFlashAttribute("modalCrearError", true);
                return "redirect:/software/licencias";
            }
            licenciaService.createLicencia(request);
            ra.addFlashAttribute("success", "Licencia creada correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al crear la licencia.");
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/create-with-activo")
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    public String crearLicenciaConActivo(
            @ModelAttribute("licencia") LicenciaDTO.Request licencia,
            @RequestParam(value = "observaciones", required = false) String observaciones,
            @RequestParam(value = "fechaAdquisicion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaAdquisicion,
            @RequestParam(value = "fechaExpiracion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExpiracion,
            @RequestParam(value = "precioActivo", required = false) BigDecimal precioActivo,
            @RequestParam(value = "idOrigen", required = false) Integer idOrigen,
            @RequestParam(value = "idProveedor", required = false) Integer idProveedor,
            @RequestParam(value = "rutaDocumento", required = false) String rutaDocumento,
            RedirectAttributes ra) {
        try {
            // Finalizar archivos si vienen desde la carpeta temporal
            String finalDoc = finalizeTmpIfNeeded(rutaDocumento, "documentos");

            ActivoDTO.Request activoReq = ActivoDTO.Request.builder()
                    .observaciones(observaciones)
                    .fechaAdquisicion(fechaAdquisicion)
                    .fechaExpiracion(fechaExpiracion)
                    .precioActivo(precioActivo)
                    .idOrigen(idOrigen)
                    .idProveedor(idProveedor)
                    .rutaDocumento(finalDoc)
                    .build();

            // Validación adicional: si se proporciona fecha de expiración, debe ser
            // posterior a la de adquisición
            if (fechaExpiracion != null && fechaAdquisicion != null && !fechaExpiracion.isAfter(fechaAdquisicion)) {
                ra.addFlashAttribute("error", "La fecha de expiración debe ser posterior a la de adquisición.");
                ra.addFlashAttribute("modalCrearError", true);
                return "redirect:/software/licencias";
            }

            ActivoDTO.Response activoCreado = activoService.create(activoReq);
            licencia.setIdActivo(activoCreado.getIdActivo());
            licenciaService.createLicencia(licencia);
            ra.addFlashAttribute("success", "Licencia creada correctamente.");
        } catch (pe.edu.unasam.activos.common.exception.BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo crear licencia+activo: " + ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String actualizarLicencia(@PathVariable Integer id,
            @ModelAttribute("licencia") LicenciaDTO.Request request,
            @RequestParam(value = "observaciones", required = false) String observaciones,
            @RequestParam(value = "fechaAdquisicion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaAdquisicion,
            @RequestParam(value = "fechaExpiracion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExpiracion,
            @RequestParam(value = "precioActivo", required = false) BigDecimal precioActivo,
            @RequestParam(value = "idOrigen", required = false) Integer idOrigen,
            @RequestParam(value = "idProveedor", required = false) Integer idProveedor,
            @RequestParam(value = "rutaDocumento", required = false) String rutaDocumento,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("error", "Validación fallida al actualizar licencia.");
                ra.addFlashAttribute("errorLicenciaId", id);
                return "redirect:/software/licencias";
            }

            if (fechaExpiracion != null && fechaAdquisicion != null && !fechaExpiracion.isAfter(fechaAdquisicion)) {
                ra.addFlashAttribute("error", "La fecha de expiración debe ser posterior a la de adquisición.");
                ra.addFlashAttribute("errorLicenciaId", id);
                return "redirect:/software/licencias";
            }

            String finalDoc = finalizeTmpIfNeeded(rutaDocumento, "documentos");

            // Actualizar el activo asociado aunque el formulario no envíe idActivo
            Integer targetActivoId = request.getIdActivo();
            if (targetActivoId == null) {
                try {
                    var licOpt = licenciaRepository.findById(id);
                    if (licOpt.isPresent() && licOpt.get().getActivo() != null) {
                        targetActivoId = licOpt.get().getActivo().getIdActivo();
                    }
                } catch (Exception ignored) {}
            }

            if (targetActivoId != null) {
                ActivoDTO.Request activoReq = ActivoDTO.Request.builder()
                        .observaciones(observaciones)
                        .fechaAdquisicion(fechaAdquisicion)
                        .fechaExpiracion(fechaExpiracion)
                        .precioActivo(precioActivo)
                        .idOrigen(idOrigen)
                        .idProveedor(idProveedor)
                        .rutaDocumento(finalDoc)
                        .build();
                activoService.update(targetActivoId, activoReq);
            }

            licenciaService.updateLicencia(id, request);
            ra.addFlashAttribute("success", "Licencia actualizada correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorLicenciaId", id);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al actualizar la licencia.");
            ra.addFlashAttribute("errorLicenciaId", id);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_ELIMINAR')")
    public String eliminarLicencia(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            licenciaService.deleteLicencia(id);
            ra.addFlashAttribute("success", "Licencia eliminada correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error",
                    ex.getMessage() != null ? ex.getMessage() : "No se pudo eliminar la licencia.");
            try {
                LicenciaDTO.Response lic = licenciaService.getLicenciaById(id);
                if (lic != null && lic.getClaveLicencia() != null) {
                    ra.addFlashAttribute("errorLicenciaDeleteNombre", lic.getClaveLicencia());
                }
            } catch (Exception ignored) {
            }
            ra.addFlashAttribute("errorLicenciaDeleteId", id);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/{id}/cambiar-estado")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String cambiarEstado(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            licenciaService.toggleEstado(id);
            ra.addFlashAttribute("success", "Estado de la licencia actualizado.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar el estado de la licencia.");
        }
        return "redirect:/software/licencias";
    }

    // Subida de archivos para licencias: documento
    @PostMapping("/upload/documento")
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadDocumento(@RequestParam("file") MultipartFile file) {
        // Fase 1: guardar en temporal; se moverá al guardar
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
            // Almacenar plano en tmp: archivo = <uid>__<nombre-original>
            Path base = Paths.get("src", "main", "resources", "static", "uploads", "licencias", subfolder);
            Files.createDirectories(base);
            String flatName = uid + "__" + sanitized;
            Path target = base.resolve(flatName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String servedPath = "/uploads/licencias/" + subfolder + "/" + flatName;
            return ResponseEntity.ok(Map.of("storedPath", servedPath));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Falló subida: " + ex.getMessage()));
        }
    }

    /**
     * Si la ruta apunta a la carpeta temporal, mover el archivo a la carpeta
     * definitiva
     * y devolver la nueva ruta pública. Si no, devolver la original.
     */
    private String finalizeTmpIfNeeded(String servedPath, String targetSubfolder) {
        try {
            if (servedPath == null || servedPath.isBlank())
                return servedPath;
            // Solo procesar si apunta a tmp
            if (!servedPath.startsWith("/uploads/licencias/tmp/"))
                return servedPath;

            String remainder = servedPath.substring("/uploads/licencias/tmp/".length());

            String uid = null;
            String fileName = null;
            Path tmpPath;

            int slashIdx = remainder.indexOf('/');
            if (slashIdx >= 0) {
                // Soportar esquema heredado: /tmp/<uuid>/<filename>
                uid = remainder.substring(0, slashIdx);
                fileName = remainder.substring(slashIdx + 1);
                tmpPath = Paths.get("src", "main", "resources", "static", "uploads", "licencias", "tmp", uid, fileName);
            } else {
                // Nuevo esquema plano: /tmp/<uuid>__<filename>
                int sepIdx = remainder.indexOf("__");
                if (sepIdx > 0 && sepIdx + 2 < remainder.length()) {
                    uid = remainder.substring(0, sepIdx);
                    fileName = remainder.substring(sepIdx + 2);
                } else {
                    // Sin uid, tratar todo como nombre (posible carga antigua anómala)
                    fileName = remainder;
                }
                tmpPath = Paths.get("src", "main", "resources", "static", "uploads", "licencias", "tmp", remainder);
            }

            if (!Files.exists(tmpPath))
                return servedPath; // si no existe, no cambiamos

            // Ubicar destino directo sin subcarpetas: documentos/ o imagenes/
            Path finalBase = Paths.get("src", "main", "resources", "static", "uploads", "licencias", targetSubfolder);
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
            return "/uploads/licencias/" + targetSubfolder + "/" + fileName;
        } catch (Exception ex) {
            return servedPath;
        }
    }

    private String computeSha256Hex(Path path) throws Exception {
        java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
        try (java.io.InputStream is = Files.newInputStream(path)) {
            byte[] buf = new byte[8192];
            int r;
            while ((r = is.read(buf)) != -1) {
                md.update(buf, 0, r);
            }
        }
        byte[] digest = md.digest();
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit((b) & 0xF, 16));
        }
        return sb.toString();
    }

    private String generateNonConflictName(Path dir, String fileName) {
        String base = fileName;
        String ext = "";
        int idx = fileName.lastIndexOf('.');
        if (idx > 0) {
            base = fileName.substring(0, idx);
            ext = fileName.substring(idx);
        }
        int counter = 1;
        String candidate;
        do {
            candidate = base + "-" + counter + ext;
            counter++;
        } while (Files.exists(dir.resolve(candidate)) && counter < 1000);
        return candidate;
    }
}
