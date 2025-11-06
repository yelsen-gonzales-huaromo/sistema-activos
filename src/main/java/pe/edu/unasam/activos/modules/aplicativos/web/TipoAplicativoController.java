package pe.edu.unasam.activos.modules.aplicativos.web;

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
import pe.edu.unasam.activos.modules.aplicativos.dto.TipoAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.service.TipoAplicativoService;

@Controller
@RequestMapping("/software/tipo_aplicativos")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class TipoAplicativoController {

    private final TipoAplicativoService service;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TIPO_DE_APLICATIVOS_ACCEDER')")
    public String listar(
            Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);

            Page<TipoAplicativoDTO.Response> aplicativoPage = service.getAll(query, normalizedPageable);

            model.addAttribute("aplicativoPage", aplicativoPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("aplicativo")) {
                model.addAttribute("aplicativo", new TipoAplicativoDTO.Request());
            }

            if (!fragment) {
                return "software/tipo_aplicativos/index";
            } else {
                return "software/tipo_aplicativos/tipo_aplicativos-list :: aplicativoList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar tipos de aplicativos", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TIPO_DE_APLICATIVOS_CREAR')")
    public String crear(@Valid @ModelAttribute("aplicativo") TipoAplicativoDTO.Request request,
                        BindingResult result,
                        RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.aplicativo", result);
            redirectAttributes.addFlashAttribute("aplicativo", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/software/tipo_aplicativos";
        }
        try {
            service.create(request);
            redirectAttributes.addFlashAttribute("success", "Tipo de aplicativo creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear tipo de aplicativo: " + ex.getMessage());
        }
        return "redirect:/software/tipo_aplicativos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_APLICATIVOS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            TipoAplicativoDTO.Response resp = service.getById(id);
            model.addAttribute("idAplicativo", resp.getIdTipoAplicativo());
            model.addAttribute("aplicativo", TipoAplicativoDTO.Request.builder()
                    .tipoAplicativo(resp.getTipoAplicativo())
                    .requiereLicencia(Boolean.TRUE.equals(resp.getRequiereLicencia()))
                    .build());
            return "software/tipo_aplicativos/modal/editarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar tipo de aplicativo: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_APLICATIVOS_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
                             @Valid @ModelAttribute("aplicativo") TipoAplicativoDTO.Request request,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.aplicativo", result);
            redirectAttributes.addFlashAttribute("aplicativo", request);
            redirectAttributes.addFlashAttribute("errorAplicativoId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/software/tipo_aplicativos";
        }
        try {
            service.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Tipo de aplicativo actualizado correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorAplicativoId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorAplicativoId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el tipo de aplicativo: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorAplicativoId", id);
        }
        return "redirect:/software/tipo_aplicativos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_APLICATIVOS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
                           RedirectAttributes redirectAttributes) {
        try {
            TipoAplicativoDTO.Response resp = service.getById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Tipo de aplicativo '" + resp.getTipoAplicativo() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorAplicativoDeleteId", id);
            redirectAttributes.addFlashAttribute("errorAplicativoDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/software/tipo_aplicativos";
    }
}
