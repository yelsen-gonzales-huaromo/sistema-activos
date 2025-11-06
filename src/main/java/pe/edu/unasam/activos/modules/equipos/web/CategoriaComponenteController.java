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
import pe.edu.unasam.activos.modules.equipos.dto.CategoriaComponenteDTO;
import pe.edu.unasam.activos.modules.equipos.service.CategoriaComponenteService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/categoria-componentes")
public class CategoriaComponenteController {

    private final CategoriaComponenteService categoriaService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CATEGORIA_DE_COMPONENTES_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<CategoriaComponenteDTO.Response> categoriaPage = categoriaService.getAll(query, normalizedPageable);

            model.addAttribute("categoriaComponentePage", categoriaPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("categoriaComponente")) {
                model.addAttribute("categoriaComponente", new CategoriaComponenteDTO.Request());
            }

            if (!fragment) {
                return "inventario/categoria_componentes/index";
            } else {
                return "inventario/categoria_componentes/categoria_componentes-list :: categoriaComponenteList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar categorías", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('CATEGORIA_DE_COMPONENTES_CREAR')")
    public String crear(@Valid @ModelAttribute("categoriaComponente") CategoriaComponenteDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoriaComponente",
                    result);
            redirectAttributes.addFlashAttribute("categoriaComponente", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/categoria-componentes";
        }
        try {
            categoriaService.create(request);
            redirectAttributes.addFlashAttribute("success", "Categoría creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear categoría: " + ex.getMessage());
        }
        return "redirect:/equipos/categoria-componentes";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_COMPONENTES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            CategoriaComponenteDTO.Response categoria = categoriaService.getById(id);
            model.addAttribute("idCategoriaComponente", categoria.getIdCategoriaComponente());
            model.addAttribute("categoriaComponente", CategoriaComponenteDTO.Request.builder()
                    .categoriaComponente(categoria.getCategoriaComponente())
                    .build());
            return "inventario/categoria_componentes/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar categoría: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_COMPONENTES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("categoriaComponente") CategoriaComponenteDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.categoriaComponente",
                    result);
            redirectAttributes.addFlashAttribute("categoriaComponente", request);
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/categoria-componentes";
        }
        try {
            // Preservar el valor si no se envía desde el formulario
            CategoriaComponenteDTO.Response existente = categoriaService.getById(id);
            if (request.getCategoriaComponente() == null) {
                request.setCategoriaComponente(existente.getCategoriaComponente());
            }

            categoriaService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Categoría actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la categoría: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteId", id);
        }
        return "redirect:/equipos/categoria-componentes";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('CATEGORIA_DE_COMPONENTES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            CategoriaComponenteDTO.Response resp = categoriaService.getById(id);
            categoriaService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Categoría '" + resp.getCategoriaComponente() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteDeleteId", id);
            redirectAttributes.addFlashAttribute("errorCategoriaComponenteDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/categoria-componentes";
    }
}
