package pe.edu.unasam.activos.modules.mantenimientos.web;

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
import pe.edu.unasam.activos.modules.mantenimientos.dto.TipoMantenimientoDTO;
import pe.edu.unasam.activos.modules.mantenimientos.service.TipoMantenimientoService;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;

@Controller
@RequestMapping("/mantenimiento/tipo_mantenimientos")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class TipoMantenimientoController {
    private final TipoMantenimientoService tipoService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TIPOS_DE_MANTENIMIENTOS_ACCEDER')")
    public String listar(
            Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);

            Page<TipoMantenimientoDTO.Response> tipoPage = tipoService.getAllTipos(query, normalizedPageable);

            model.addAttribute("tipoPage", tipoPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("tipo")) {
                model.addAttribute("tipo", new TipoMantenimientoDTO.Request());
            }

            if (!fragment) {
                return "mantenimiento/tipo_mantenimientos/index";
            } else {
                return "mantenimiento/tipo_mantenimientos/tipo_mantenimientos-list :: tipoList";
            }

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar tipos de mantenimiento", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TIPOS_DE_MANTENIMIENTOS_CREAR')")
    public String crear(@Valid @ModelAttribute("tipo") TipoMantenimientoDTO.Request request,
                        BindingResult result,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.tipo", result);
            redirectAttributes.addFlashAttribute("tipo", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/mantenimiento/tipo_mantenimientos";
        }
        try {
            tipoService.createTipo(request);
            redirectAttributes.addFlashAttribute("success", "Tipo de mantenimiento creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear tipo de mantenimiento: " + ex.getMessage());
        }
        return "redirect:/mantenimiento/tipo_mantenimientos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('TIPOS_DE_MANTENIMIENTOS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            TipoMantenimientoDTO.Response tipo = tipoService.getTipoById(id);
            model.addAttribute("idTipo", tipo.getIdTipoMantenimiento());
            model.addAttribute("tipo", TipoMantenimientoDTO.Request.builder().tipoMantenimiento(tipo.getTipoMantenimiento()).build());
            return "mantenimiento/tipo_mantenimientos/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar tipo de mantenimiento: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('TIPOS_DE_MANTENIMIENTOS_EDITAR')")
    public String updateTipo(
            @PathVariable("id") Integer id,
            @Valid @ModelAttribute("tipo") TipoMantenimientoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.tipo", result);
            redirectAttributes.addFlashAttribute("tipo", request);
            redirectAttributes.addFlashAttribute("errorTipoId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/mantenimiento/tipo_mantenimientos";
        }
        try {
            tipoService.updateTipo(id, request);
            redirectAttributes.addFlashAttribute("success", "Tipo de mantenimiento actualizado correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorTipoId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorTipoId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el tipo de mantenimiento: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorTipoId", id);
        }
        return "redirect:/mantenimiento/tipo_mantenimientos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('TIPOS_DE_MANTENIMIENTOS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
                           RedirectAttributes redirectAttributes) {
        try {
            TipoMantenimientoDTO.Response resp = tipoService.getTipoById(id);
            tipoService.deleteTipo(id);
            redirectAttributes.addFlashAttribute("success",
                    "Tipo de mantenimiento '" + resp.getTipoMantenimiento() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorTipoDeleteId", id);
            redirectAttributes.addFlashAttribute("errorTipoDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mantenimiento/tipo_mantenimientos";
    }

}
