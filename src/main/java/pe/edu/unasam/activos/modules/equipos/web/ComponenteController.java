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
import pe.edu.unasam.activos.modules.equipos.dto.ComponenteDTO;
import pe.edu.unasam.activos.modules.equipos.dto.CategoriaComponenteDTO;
import pe.edu.unasam.activos.modules.equipos.service.ComponentesService;
import pe.edu.unasam.activos.modules.equipos.service.CategoriaComponenteService;

import java.util.List;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/componentes")
public class ComponenteController {

    private final ComponentesService componentesService;
    private final CategoriaComponenteService categoriaComponenteService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('COMPONENTES_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") Boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<ComponenteDTO.Response> componentePage = componentesService.getAll(query, normalizedPageable);

            model.addAttribute("componentePage", componentePage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            // Obj base para crear si no viene del flash
            if (!model.containsAttribute("componente")) {
                model.addAttribute("componente", ComponenteDTO.Request.builder().build());
            }

            // Opcional: listado de categorías por si el template las necesita
            List<CategoriaComponenteDTO.Response> categorias = categoriaComponenteService.getAllAsList();
            model.addAttribute("categoriasComponentes", categorias);

            if (Boolean.TRUE.equals(fragment)) {
                return "inventario/componentes/componentes-list :: componenteList";
            }
            return "inventario/componentes/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar componentes", e);
        }
    }

    @GetMapping("/api/by-categoria/{idCategoria}")
    @ResponseBody
    public List<ComponenteDTO.Response> listarPorCategoria(@PathVariable("idCategoria") Integer idCategoria) {
        try {
            return componentesService.getByCategoriaId(idCategoria);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al listar componentes por categoría", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('COMPONENTES_CREAR')")
    public String crear(@Valid @ModelAttribute("componente") ComponenteDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        // Si la categoría no viene del formulario (UI mínima), usar la primera
        // disponible
        if (request.getIdCategoriaComponente() == null) {
            List<CategoriaComponenteDTO.Response> categorias = categoriaComponenteService.getAllAsList();
            if (!categorias.isEmpty()) {
                request.setIdCategoriaComponente(categorias.get(0).getIdCategoriaComponente());
            }
        }

        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.componente", result);
            redirectAttributes.addFlashAttribute("componente", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/componentes";
        }
        try {
            componentesService.create(request);
            redirectAttributes.addFlashAttribute("success", "Componente creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear componente: " + ex.getMessage());
        }
        return "redirect:/equipos/componentes";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('COMPONENTES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            ComponenteDTO.Response componente = componentesService.getById(id);
            model.addAttribute("idComponente", componente.getIdComponente());
            model.addAttribute("componente", ComponenteDTO.Request.builder()
                    .nombreComponente(componente.getNombreComponente())
                    .descripcionComponente(componente.getDescripcionComponente())
                    .idCategoriaComponente(componente.getIdCategoriaComponente())
                    .build());

            // Lista de categorías por si el form incluye selector
            List<CategoriaComponenteDTO.Response> categorias = categoriaComponenteService.getAllAsList();
            model.addAttribute("categoriasComponentes", categorias);

            return "inventario/componentes/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar componente: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('COMPONENTES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("componente") ComponenteDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.componente", result);
            redirectAttributes.addFlashAttribute("componente", request);
            redirectAttributes.addFlashAttribute("errorComponenteId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/componentes";
        }
        try {
            // Preservar valores no enviados
            ComponenteDTO.Response existente = componentesService.getById(id);
            if (request.getIdCategoriaComponente() == null) {
                request.setIdCategoriaComponente(existente.getIdCategoriaComponente());
            }
            if (request.getDescripcionComponente() == null) {
                request.setDescripcionComponente(existente.getDescripcionComponente());
            }

            componentesService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Componente actualizado correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorComponenteId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorComponenteId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el componente: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorComponenteId", id);
        }
        return "redirect:/equipos/componentes";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('COMPONENTES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            ComponenteDTO.Response resp = componentesService.getById(id);
            componentesService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Componente '" + resp.getNombreComponente() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorComponenteDeleteId", id);
            redirectAttributes.addFlashAttribute("errorComponenteDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/componentes";
    }
}