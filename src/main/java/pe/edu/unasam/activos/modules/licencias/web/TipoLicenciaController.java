package pe.edu.unasam.activos.modules.licencias.web;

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
import pe.edu.unasam.activos.modules.licencias.dto.TipoLicenciaDTO;
import pe.edu.unasam.activos.modules.licencias.service.TipoLicenciaService;

@Controller
@RequestMapping("/software/tipo_licencias")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class TipoLicenciaController {

    private final TipoLicenciaService service;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('TIPO_DE_LICENCIAS_ACCEDER')")
    public String listar(
            Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);

            Page<TipoLicenciaDTO.Response> licenciaPage = service.getAll(query, normalizedPageable);

            model.addAttribute("licenciaPage", licenciaPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("licencia")) {
                model.addAttribute("licencia", new TipoLicenciaDTO.Request());
            }

            if (!fragment) {
                return "software/tipo_licencias/index";
            } else {
                return "software/tipo_licencias/tipo_licencias-list :: licenciaList";
            }

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar tipos de licencias",
                    e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('TIPO_DE_LICENCIAS_CREAR')")
    public String crear(@Valid @ModelAttribute("licencia") TipoLicenciaDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.licencia", result);
            redirectAttributes.addFlashAttribute("licencia", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/software/tipo_licencias";
        }
        try {
            service.create(request);
            redirectAttributes.addFlashAttribute("success", "Tipo de licencia creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear tipo de licencia: " + ex.getMessage());
        }
        return "redirect:/software/tipo_licencias";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_LICENCIAS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            TipoLicenciaDTO.Response resp = service.getById(id);
            model.addAttribute("idLicencia", resp.getIdTipoLicencia());
            model.addAttribute("licencia", TipoLicenciaDTO.Request.builder()
                    .tipoLicencia(resp.getTipoLicencia())
                    .descripcionTipoLicencia(resp.getDescripcionTipoLicencia())
                    .requiereRenovacion(Boolean.TRUE.equals(resp.getRequiereRenovacion()))
                    .build());
            return "software/tipo_licencias/modal/editarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar tipo de licencia: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_LICENCIAS_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("licencia") TipoLicenciaDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.licencia", result);
            redirectAttributes.addFlashAttribute("licencia", request);
            redirectAttributes.addFlashAttribute("errorLicenciaId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/software/tipo_licencias";
        }
        try {
            service.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Tipo de licencia actualizado correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorLicenciaId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorLicenciaId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el tipo de licencia: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorLicenciaId", id);
        }
        return "redirect:/software/tipo_licencias";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('TIPO_DE_LICENCIAS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            TipoLicenciaDTO.Response resp = service.getById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Tipo de licencia '" + resp.getTipoLicencia() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorLicenciaDeleteId", id);
            redirectAttributes.addFlashAttribute("errorLicenciaDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/software/tipo_licencias";
    }
}
