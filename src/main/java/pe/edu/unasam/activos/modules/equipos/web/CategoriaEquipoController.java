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
import pe.edu.unasam.activos.config.PaginationProperties;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;
import pe.edu.unasam.activos.modules.equipos.dto.CategoriaEquipoDTO;
import pe.edu.unasam.activos.modules.equipos.service.CategoriaEquipoService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/categoria-equipos")
public class CategoriaEquipoController {
    private final CategoriaEquipoService categoriaEquipoService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CATEGORIA_DE_EQUIPOS_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<CategoriaEquipoDTO.Response> categoriaPage = categoriaEquipoService.getAll(query, normalizedPageable);

            model.addAttribute("categoriaEquipoPage", categoriaPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("categoria")) {
                model.addAttribute("categoria", new CategoriaEquipoDTO.Request());
            }

            if (!fragment) {
                return "inventario/categoria-equipos/index";
            } else {
                return "inventario/categoria-equipos/categoria-equipos-list :: categoriaEquipoList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar categorías", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CATEGORIA_DE_EQUIPOS_CREAR')")
    public String crear(@Valid @ModelAttribute("categoria") CategoriaEquipoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoria", result);
            redirectAttributes.addFlashAttribute("categoria", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/categoria-equipos";
        }
        try {
            categoriaEquipoService.create(request);
            redirectAttributes.addFlashAttribute("success", "Categoría creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear categoría: " + ex.getMessage());
        }
        return "redirect:/equipos/categoria-equipos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_EQUIPOS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            CategoriaEquipoDTO.Response categoria = categoriaEquipoService.getById(id);
            model.addAttribute("idCategoriaEquipos", categoria.getIdCategoriaEquipos());
            model.addAttribute("categoria", CategoriaEquipoDTO.Request.builder()
                    .categoriaEquipo(categoria.getCategoriaEquipo())
                    .descripcionCategoriaEquipo(categoria.getDescripcionCategoriaEquipo())
                    .build());
            return "inventario/categoria-equipos/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar categoría: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_EQUIPOS_EDITAR')")
    public String updateCategoria(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("categoria") CategoriaEquipoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoria", result);
            redirectAttributes.addFlashAttribute("categoria", request);
            redirectAttributes.addFlashAttribute("errorCategoriaId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/categoria-equipos";
        }
        try {
            // Preservar valores no presentes en el formulario
            CategoriaEquipoDTO.Response existente = categoriaEquipoService.getById(id);
            if (request.getCategoriaEquipo() == null) {
                request.setCategoriaEquipo(existente.getCategoriaEquipo());
            }
            if (request.getDescripcionCategoriaEquipo() == null) {
                request.setDescripcionCategoriaEquipo(existente.getDescripcionCategoriaEquipo());
            }

            categoriaEquipoService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Categoría actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la categoría: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaId", id);
        }
        return "redirect:/equipos/categoria-equipos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_EQUIPOS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            CategoriaEquipoDTO.Response resp = categoriaEquipoService.getById(id);
            categoriaEquipoService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Categoría '" + resp.getCategoriaEquipo() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorCategoriaDeleteId", id);
            redirectAttributes.addFlashAttribute("errorCategoriaDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/categoria-equipos";
    }
}
