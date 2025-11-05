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
import pe.edu.unasam.activos.modules.licencias.repository.TipoLicenciaRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.licencias.domain.TipoLicencia;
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
        public OptionDTO(Integer id, String label) { this.id = id; this.label = label; }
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

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String editarLicencia(@PathVariable Integer id, Model model) {
        model.addAttribute("editForm", licenciaService.getLicenciaById(id));
        model.addAttribute("tipoLicencias", tipoLicenciaRepository.findAll());
        model.addAttribute("activos", activoRepository.findAll());
        model.addAttribute("aplicativos", aplicativoRepository.findAll());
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
    @ResponseBody
    public ResponseEntity<String> crearLicenciaConActivo(
            @ModelAttribute("licencia") LicenciaDTO.Request licencia,
            @RequestParam(value = "observaciones", required = false) String observaciones,
            @RequestParam(value = "fechaAdquisicion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaAdquisicion,
            @RequestParam(value = "fechaExpiracion", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaExpiracion,
            @RequestParam(value = "precioActivo", required = false) BigDecimal precioActivo,
            @RequestParam(value = "idOrigen", required = false) Integer idOrigen,
            @RequestParam(value = "idProveedor", required = false) Integer idProveedor,
            @RequestParam(value = "rutaDocumento", required = false) String rutaDocumento,
            @RequestParam(value = "rutaImagen", required = false) String rutaImagen) {
        try {
            ActivoDTO.Request activoReq = ActivoDTO.Request.builder()
                    .observaciones(observaciones)
                    .fechaAdquisicion(fechaAdquisicion)
                    .fechaExpiracion(fechaExpiracion)
                    .precioActivo(precioActivo)
                    .idOrigen(idOrigen)
                    .idProveedor(idProveedor)
                    .rutaDocumento(rutaDocumento)
                    .rutaImagen(rutaImagen)
                    .build();

            ActivoDTO.Response activoCreado = activoService.create(activoReq);
            licencia.setIdActivo(activoCreado.getIdActivo());
            licenciaService.createLicencia(licencia);
            return ResponseEntity.ok("OK");
        } catch (pe.edu.unasam.activos.common.exception.BusinessException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("No se pudo crear licencia+activo: " + ex.getMessage());
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('LICENCIAS_EDITAR')")
    public String actualizarLicencia(@PathVariable Integer id,
            @ModelAttribute("licencia") LicenciaDTO.Request request,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("error", "Validación fallida al actualizar licencia.");
                ra.addFlashAttribute("errorLicenciaId", id);
                return "redirect:/software/licencias";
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
            ra.addFlashAttribute("error", "No se pudo eliminar la licencia.");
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
        return handleUpload(file, "documentos");
    }

    // Subida de archivos para licencias: imagen
    @PostMapping("/upload/imagen")
    @PreAuthorize("hasAuthority('LICENCIAS_CREAR')")
    @ResponseBody
    public ResponseEntity<Map<String, String>> uploadImagen(@RequestParam("file") MultipartFile file) {
        return handleUpload(file, "imagenes");
    }

    private ResponseEntity<Map<String, String>> handleUpload(MultipartFile file, String subfolder) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Archivo vacío"));
            }
            String original = file.getOriginalFilename();
            String safeName = java.util.UUID.randomUUID() + "-" + (original == null ? "file" : original.replaceAll("[^A-Za-z0-9._-]", "_"));
            Path base = Paths.get("src", "main", "resources", "static", "uploads", "licencias", subfolder);
            Files.createDirectories(base);
            Path target = base.resolve(safeName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            String servedPath = "/uploads/licencias/" + subfolder + "/" + safeName;
            return ResponseEntity.ok(Map.of("storedPath", servedPath));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Falló subida: " + ex.getMessage()));
        }
    }
}
