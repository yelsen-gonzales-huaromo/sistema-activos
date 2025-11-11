package pe.edu.unasam.activos.modules.licencias.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.licencias.dto.LicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.service.LicenciaService;
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.licencias.repository.LicenciaRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.UUID;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/software/licencias")
public class LicenciaController {

    private final LicenciaService licenciaService;
    private final TipoLicenciaRepository tipoLicenciaRepository;
    private final ActivoService activoService;
    private final AplicativoRepository aplicativoRepository;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;
    private final PaginationProperties paginationProperties;
    private final LicenciaRepository licenciaRepository;
    private final OficinaRepository oficinaRepository;

    private void loadFormModelData(Model model) {
        model.addAttribute("tipoLicencias", tipoLicenciaRepository.findAll());
        model.addAttribute("aplicativos", aplicativoRepository.findAll());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        model.addAttribute("oficinas", oficinaRepository.findAll());
        model.addAttribute("estadoLicencias", EstadoLicencia.values());
    }

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(Collectors.joining("\n"));
    }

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

        loadFormModelData(model);

        if (Boolean.TRUE.equals(fragment)) {
            return "software/licencias/licencias-list :: licenciaList";
        }

        if (!model.containsAttribute("licencia")) {
            model.addAttribute("licencia", new LicenciaDTO.Request());
        }
        if (!model.containsAttribute("activo")) {
            model.addAttribute("activo", new ActivoDTO.Request());
        }
        return "software/licencias/index";
    }

    @PostMapping()
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    public String crearLicenciaConActivo(
            @Valid @ModelAttribute("licencia") LicenciaDTO.Request licencia,
            BindingResult licenciaResult,
            @Valid @ModelAttribute("activo") ActivoDTO.Request activo,
            BindingResult activoResult,
            @RequestParam(value = "idOficina", required = false) Integer idOficina,
            RedirectAttributes ra) {
        try {
            // Validación condicional según tipo de licencia
            boolean esLibre = false;
            try {
                var tipoOpt = tipoLicenciaRepository.findById(licencia.getIdTipoLicencia());
                esLibre = tipoOpt.isPresent() && tipoOpt.get().getTipoLicencia() != null
                        && tipoOpt.get().getTipoLicencia().equalsIgnoreCase("Open Source");
            } catch (Exception ignored) {
            }

            // Reglas específicas: cantidad requerida para licencias no libres
            if (!esLibre && (licencia.getCantidadLicencia() == null || licencia.getCantidadLicencia() < 1)) {
                licenciaResult.rejectValue("cantidadLicencia", "cantidad.invalida",
                        "La cantidad es obligatoria y debe ser al menos 1");
            }

            if (licenciaResult.hasErrors() || (!esLibre && activoResult.hasErrors())) {
                if (licenciaResult.hasErrors()) {
                    ra.addFlashAttribute("org.springframework.validation.BindingResult.licencia", licenciaResult);
                    ra.addFlashAttribute("licencia", licencia);
                }
                // Solo mostrar errores del activo si la licencia NO es libre
                if (!esLibre && activoResult.hasErrors()) {
                    ra.addFlashAttribute("org.springframework.validation.BindingResult.activo", activoResult);
                    ra.addFlashAttribute("activo", activo);
                }
                String mensaje = (licenciaResult.hasErrors() ? buildErrorMessage(licenciaResult) : "")
                        + ((!esLibre && activoResult.hasErrors())
                                ? (licenciaResult.hasErrors() ? "\n" : "") + buildErrorMessage(activoResult)
                                : "");
                ra.addFlashAttribute("error",
                        mensaje.isBlank() ? "Validación fallida al registrar la licencia." : mensaje);
                ra.addFlashAttribute("modalCrearError", true);
                return "redirect:/software/licencias";
            }

            ActivoDTO.Response activoCreado = null;
            if (activo.getPrecioActivo() != null || activo.getFechaAdquisicion() != null || activo.getIdOrigen() != null
                    || activo.getIdProveedor() != null) {
                String finalDoc = finalizeTmpIfNeeded(activo.getRutaDocumento(), "documentos");
                String finalImg = finalizeTmpIfNeeded(activo.getRutaImagen(), "imagenes");

                // Extraer datos del activo DTO
                String observaciones = activo.getObservaciones();
                LocalDate fechaAdquisicion = activo.getFechaAdquisicion();
                LocalDate fechaExpiracion = activo.getFechaExpiracion();
                BigDecimal precioActivo = activo.getPrecioActivo();
                Integer idOrigen = activo.getIdOrigen();
                Integer idProveedor = activo.getIdProveedor();

                ActivoDTO.Request activoReq = ActivoDTO.Request.builder()
                        .observaciones(observaciones)
                        .fechaAdquisicion(fechaAdquisicion)
                        .fechaExpiracion(fechaExpiracion)
                        .precioActivo(precioActivo)
                        .idOrigen(idOrigen)
                        .idProveedor(idProveedor)
                        .rutaDocumento(finalDoc)
                        .rutaImagen(finalImg)
                        .build();

                if (fechaExpiracion != null && fechaAdquisicion != null && !fechaExpiracion.isAfter(fechaAdquisicion)) {
                    ra.addFlashAttribute("error", "La fecha de expiración debe ser posterior a la de adquisición.");
                    ra.addFlashAttribute("modalCrearError", true);
                    return "redirect:/software/licencias";
                }

                activoCreado = activoService.create(activoReq);
                licencia.setIdActivo(activoCreado.getIdActivo());
            }

            licenciaService.createLicencia(licencia);

            if (idOficina != null && activoCreado != null) {
                activoService.gestionarAsignacion(activoCreado.getIdActivo(), idOficina);
            }

            ra.addFlashAttribute("success", "Licencia creada correctamente.");
        } catch (pe.edu.unasam.activos.common.exception.BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (org.springframework.dao.DataIntegrityViolationException | org.hibernate.exception.DataException ex) {
            // Errores comunes de base de datos: tamaños excedidos, valores inválidos, etc.
            ra.addFlashAttribute("error",
                    "No se pudo registrar la licencia. Algunos datos son inválidos o exceden el límite permitido. " +
                            "Por favor, revisa los campos e intenta nuevamente.");
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            // Mensaje genérico y amigable para el usuario; el detalle queda en logs.
            ra.addFlashAttribute("error",
                    "Ocurrió un problema al registrar la licencia. Intenta nuevamente o contacta al administrador.");
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/software/licencias";
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_ACCEDER')")
    public String detalleLicencia(@PathVariable Integer id, Model model) {
        LicenciaDTO.Response licencia = licenciaService.getLicenciaById(id);
        model.addAttribute("licencia", licencia);
        return "software/licencias/modal/detalleModal :: detalle";
    }

    @GetMapping("/api/by-aplicativo/{idAplicativo}")
    @ResponseBody
    public java.util.List<LicenciaDTO.Response> listarPorAplicativo(
            @PathVariable("idAplicativo") Integer idAplicativo) {
        try {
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
        loadFormModelData(model);
        try {
            LicenciaDTO.Response lic = licenciaService.getLicenciaById(id);
            if (lic != null && lic.getIdOficina() != null) {
                model.addAttribute("oficinaActualId", lic.getIdOficina());
            }
        } catch (Exception ignored) {
        }
        return "software/licencias/modal/editarModal :: editarForm";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String actualizarLicencia(@PathVariable Integer id,
            @Valid @ModelAttribute("licencia") LicenciaDTO.Request request,
            BindingResult licenciaResult,
            @Valid @ModelAttribute("activo") ActivoDTO.Request activo,
            BindingResult activoResult,
            @RequestParam(value = "idOficina", required = false) Integer idOficina,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            boolean esLibre = false;
            try {
                var tipoOpt = tipoLicenciaRepository.findById(request.getIdTipoLicencia());
                esLibre = tipoOpt.isPresent() && tipoOpt.get().getTipoLicencia() != null
                        && tipoOpt.get().getTipoLicencia().equalsIgnoreCase("Open Source");
            } catch (Exception ignored) {
            }

            if (!esLibre && (request.getCantidadLicencia() == null || request.getCantidadLicencia() < 1)) {
                licenciaResult.rejectValue("cantidadLicencia", "cantidad.invalida",
                        "La cantidad es obligatoria y debe ser al menos 1");
            }

            if (licenciaResult.hasErrors() || (!esLibre && activoResult.hasErrors())) {
                String mensaje = (licenciaResult.hasErrors() ? buildErrorMessage(licenciaResult) : "")
                        + ((!esLibre && activoResult.hasErrors())
                                ? (licenciaResult.hasErrors() ? "\n" : "") + buildErrorMessage(activoResult)
                                : "");
                ra.addFlashAttribute("error", mensaje.isBlank() ? "Validación fallida al actualizar." : mensaje);
                ra.addFlashAttribute("errorLicenciaId", id);
                return "redirect:/software/licencias";
            }
            if (activo.getFechaExpiracion() != null && activo.getFechaAdquisicion() != null
                    && !activo.getFechaExpiracion().isAfter(activo.getFechaAdquisicion())) {
                ra.addFlashAttribute("error", "La fecha de expiración debe ser posterior a la de adquisición.");
                ra.addFlashAttribute("errorLicenciaId", id);
                return "redirect:/software/licencias";
            }

            String finalDoc = finalizeTmpIfNeeded(activo.getRutaDocumento(), "documentos");
            String finalImg = finalizeTmpIfNeeded(activo.getRutaImagen(), "imagenes");
            Integer targetActivoId = request.getIdActivo();
            if (targetActivoId == null) {
                try {
                    var licOpt = licenciaRepository.findById(id);
                    if (licOpt.isPresent() && licOpt.get().getActivo() != null) {
                        targetActivoId = licOpt.get().getActivo().getIdActivo();
                    }
                } catch (Exception ignored) {
                }
            }

            if (targetActivoId != null) {
                ActivoDTO.Request activoReq = ActivoDTO.Request.builder()
                        .observaciones(activo.getObservaciones())
                        .fechaAdquisicion(activo.getFechaAdquisicion())
                        .fechaExpiracion(activo.getFechaExpiracion())
                        .precioActivo(activo.getPrecioActivo())
                        .idOrigen(activo.getIdOrigen())
                        .idProveedor(activo.getIdProveedor())
                        .rutaDocumento(finalDoc)
                        .rutaImagen(finalImg)
                        .build();
                activoService.update(targetActivoId, activoReq);
                activoService.gestionarAsignacion(targetActivoId, idOficina);
            }

            licenciaService.updateLicencia(id, request);
            ra.addFlashAttribute("success", "Licencia actualizada correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorLicenciaId", id);
        } catch (org.springframework.dao.DataIntegrityViolationException | org.hibernate.exception.DataException ex) {
            ra.addFlashAttribute("error",
                    "No se pudo actualizar la licencia. Algunos datos son inválidos o exceden el límite permitido.");
            ra.addFlashAttribute("errorLicenciaId", id);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al actualizar la licencia.");
            ra.addFlashAttribute("errorLicenciaId", id);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping({"/delete/{id}"})
    @PreAuthorize("hasAuthority('LICENCIAS_ELIMINAR')")
    public String eliminarLicencia(@PathVariable Integer id, RedirectAttributes ra) {
        String claveLicencia = "ID " + id;
        try {
            try {
                claveLicencia = licenciaService.getLicenciaById(id).getClaveLicencia();
            } catch (Exception ignored) {
            }

            licenciaService.deleteLicencia(id);
            ra.addFlashAttribute("success", "Licencia '" + claveLicencia + "' eliminada correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorLicenciaDeleteId", id);
            ra.addFlashAttribute("errorLicenciaDeleteNombre", claveLicencia);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Error al eliminar la licencia '" + claveLicencia + "': " + ex.getMessage());
            ra.addFlashAttribute("errorLicenciaDeleteId", id);
            ra.addFlashAttribute("errorLicenciaDeleteNombre", claveLicencia);
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/{id}/cambiar-estado")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String cambiarEstado(@PathVariable Integer id,
            @RequestParam("observacion") String observacion,
            RedirectAttributes ra) {
        try {
            if (observacion == null || observacion.isBlank()) {
                throw new BusinessException("La observación es obligatoria para cambiar el estado.");
            }
            licenciaService.toggleEstado(id, observacion);
            ra.addFlashAttribute("success", "Estado de la licencia actualizado.");
        } catch (NotFoundException | BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar el estado de la licencia: " + ex.getMessage());
        }
        return "redirect:/software/licencias";
    }

    @PostMapping("/upload/documento")
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadDocumento(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "tmp");
    }

    @PostMapping("/upload/imagen")
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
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
            String uid = UUID.randomUUID().toString();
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

    private String finalizeTmpIfNeeded(String servedPath, String targetSubfolder) {
        try {
            if (servedPath == null || servedPath.isBlank())
                return servedPath;
            if (!servedPath.startsWith("/uploads/licencias/tmp/"))
                return servedPath;

            String remainder = servedPath.substring("/uploads/licencias/tmp/".length());
            Path tmpPath = Paths.get("src", "main", "resources", "static", "uploads", "licencias", "tmp", remainder);

            if (!Files.exists(tmpPath))
                return servedPath;

            String fileName = remainder.contains("__") ? remainder.split("__", 2)[1] : remainder;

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
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        try (InputStream is = Files.newInputStream(path)) {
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
