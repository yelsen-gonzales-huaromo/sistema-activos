package pe.edu.unasam.activos.modules.equipos.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.modules.equipos.dto.UnidadDTO;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.service.UnidadService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/unidades")
public class UnidadController {

    private final UnidadService unidadService;
    private final PaginationProperties paginationProperties;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('UNIDAD_DE_MEDIDA_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") Boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<UnidadDTO.Response> unidadPage = unidadService.getAll(query, normalizedPageable);

            model.addAttribute("unidadPage", unidadPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("unidad")) {
                model.addAttribute("unidad", UnidadDTO.Request.builder().build());
            }

            // Categorías de componente para select en crear/editar
            model.addAttribute("categoriasComponentes", categoriaComponenteRepository.findAll());

            if (Boolean.TRUE.equals(fragment)) {
                return "inventario/unidades/unidades-list :: unidadList";
            }
            return "inventario/unidades/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar unidades", e);
        }
    }

    @GetMapping("/api/by-categoria/{idCategoria}")
    @ResponseBody
    public java.util.List<UnidadDTO.Response> listarPorCategoria(@PathVariable("idCategoria") Integer idCategoria) {
        try {
            // Filtro estandarizado: unidades por id de categoriaComponente, sin fallback
            return unidadService.getByCategoriaId(idCategoria);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al listar unidades por categoría", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('UNIDAD_DE_MEDIDA_CREAR')")
    public String crear(@Valid @ModelAttribute("unidad") UnidadDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.unidad", result);
            redirectAttributes.addFlashAttribute("unidad", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/unidades";
        }
        try {
            unidadService.create(request);
            redirectAttributes.addFlashAttribute("success", "Unidad creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear unidad: " + ex.getMessage());
        }
        return "redirect:/equipos/unidades";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('UNIDAD_DE_MEDIDA_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            UnidadDTO.Response u = unidadService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + id));
            model.addAttribute("idUnidad", u.getIdUnidad());
            model.addAttribute("unidad", UnidadDTO.Request.builder()
                    .nombreUnidad(u.getNombreUnidad())
                    .simboloUnidad(u.getSimboloUnidad())
                    .idCategoriaComponente(u.getIdCategoriaComponente())
                    .build());
            model.addAttribute("categoriasComponentes", categoriaComponenteRepository.findAll());
            return "inventario/unidades/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar unidad: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('UNIDAD_DE_MEDIDA_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("unidad") UnidadDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.unidad", result);
            redirectAttributes.addFlashAttribute("unidad", request);
            redirectAttributes.addFlashAttribute("errorUnidadId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/unidades";
        }
        try {
            // Preservar valores no presentes en el formulario
            UnidadDTO.Response existente = unidadService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + id));
            if (request.getSimboloUnidad() == null) {
                request.setSimboloUnidad(existente.getSimboloUnidad());
            }
            if (request.getIdCategoriaComponente() == null) {
                request.setIdCategoriaComponente(existente.getIdCategoriaComponente());
            }

            unidadService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Unidad actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorUnidadId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorUnidadId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorUnidadId", id);
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la unidad: " + e.getMessage());
        }
        return "redirect:/equipos/unidades";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('UNIDAD_DE_MEDIDA_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            UnidadDTO.Response resp = unidadService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Unidad no encontrada con ID: " + id));
            unidadService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Unidad '" + resp.getNombreUnidad() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorUnidadDeleteId", id);
            redirectAttributes.addFlashAttribute("errorUnidadDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/unidades";
    }
}