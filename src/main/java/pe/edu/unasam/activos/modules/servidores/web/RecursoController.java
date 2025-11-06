package pe.edu.unasam.activos.modules.servidores.web;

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
import pe.edu.unasam.activos.modules.servidores.dto.RecursoDTO;
import pe.edu.unasam.activos.modules.servidores.service.RecursoService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping({"/servidor/recurso_servidores"})
public class RecursoController {

    private final RecursoService recursoService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_ACCEDER')")
    public String listar(Model model, Pageable pageable,
            @RequestParam(required = false) Integer editarId,
            @RequestParam(required = false) Integer eliminarId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<RecursoDTO.Response> page = recursoService.getAll(query, normalizedPageable);

            model.addAttribute("recursoPage", page);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
            model.addAttribute("query", query);

            if (!model.containsAttribute("recurso")) {
                model.addAttribute("recurso", new RecursoDTO.Request());
            }

            // Si viene editarId, cargar objeto y marcar para abrir modal
            if (editarId != null) {
                RecursoDTO.Response r = recursoService.getById(editarId)
                        .orElseThrow(() -> new NotFoundException("Recurso no encontrado con ID: " + editarId));
                model.addAttribute("idRecurso", r.getIdRecurso());
                model.addAttribute("recurso", RecursoDTO.Request.builder()
                        .nombreRecurso(r.getNombreRecurso())
                        .descripcionRecurso(r.getDescripcionRecurso())
                        .tipoRecurso(r.getTipoRecurso())
                        .build());
                model.addAttribute("openEdit", true);
            }

            // Si viene eliminarId, cargar nombre y marcar para abrir modal
            if (eliminarId != null) {
                RecursoDTO.Response r = recursoService.getById(eliminarId)
                        .orElseThrow(() -> new NotFoundException("Recurso no encontrado con ID: " + eliminarId));
                model.addAttribute("deleteId", r.getIdRecurso());
                model.addAttribute("deleteNombre", r.getNombreRecurso());
                model.addAttribute("openDelete", true);
            }

            if (fragment) {
                return "servidor/recurso_servidores/recurso-list :: list";
            }
            return "servidor/recurso_servidores/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar recursos", e);
        }
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            RecursoDTO.Response r = recursoService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Recurso no encontrado con ID: " + id));
            model.addAttribute("idRecurso", r.getIdRecurso());
            model.addAttribute("recurso", RecursoDTO.Request.builder()
                    .nombreRecurso(r.getNombreRecurso())
                    .descripcionRecurso(r.getDescripcionRecurso())
                    .tipoRecurso(r.getTipoRecurso())
                    .build());
            return "servidor/recurso_servidores/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al cargar recurso", e);
        }
    }

    @GetMapping("/eliminar/{id}")
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id, Model model, Pageable pageable) {
        model.addAttribute("eliminarId", id);
        return listar(model, pageable, null, id, null, false);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_CREAR')")
    public String crear(@Valid @ModelAttribute("recurso") RecursoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.recurso", result);
            redirectAttributes.addFlashAttribute("recurso", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/servidor/recurso_servidores";
        }
        try {
            recursoService.create(request);
            redirectAttributes.addFlashAttribute("success", "Recurso creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear recurso: " + ex.getMessage());
        }
        return "redirect:/servidor/recurso_servidores";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("recurso") RecursoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.recurso", result);
            redirectAttributes.addFlashAttribute("recurso", request);
            redirectAttributes.addFlashAttribute("errorRecursoId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/servidor/recurso_servidores";
        }
        try {
            recursoService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Recurso actualizado correctamente.");
        } catch (NotFoundException | BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorRecursoId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el recurso: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorRecursoId", id);
        }
        return "redirect:/servidor/recurso_servidores";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('RECURSO_DE_SERVIDORES_ELIMINAR')")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            RecursoDTO.Response r = recursoService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Recurso no encontrado con ID: " + id));
            recursoService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Recurso '" + r.getNombreRecurso() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorRecursoDeleteId", id);
            redirectAttributes.addFlashAttribute("errorRecursoDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/servidor/recurso_servidores";
    }
}
