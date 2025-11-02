package pe.edu.unasam.activos.modules.personas.web;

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
import pe.edu.unasam.activos.modules.personas.dto.EspecialidadTecnicoDTO;
import pe.edu.unasam.activos.modules.personas.service.EspecialidadTecnicoService;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.common.exception.NotFoundException;

@Controller
@RequestMapping("/mantenimiento/especialidades")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class EspecialidadesController {
    private final EspecialidadTecnicoService especialidadService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ESPECIALIDADES_ACCEDER')")
    public String listar(
            Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);

            Page<EspecialidadTecnicoDTO.Response> especialidadPage = especialidadService.getAllEspecialidades(query,
                    normalizedPageable);

            model.addAttribute("especialidadPage", especialidadPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("especialidad")) {
                model.addAttribute("especialidad", new EspecialidadTecnicoDTO.Request());
            }

            if (!fragment) {
                return "mantenimiento/especialidades/index";
            } else {
                return "mantenimiento/especialidades/especialidades-list :: especialidadList";
            }

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar especialidades", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ESPECIALIDADES_CREAR')")
    public String crear(@Valid @ModelAttribute("especialidad") EspecialidadTecnicoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.especialidad", result);
            redirectAttributes.addFlashAttribute("especialidad", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/mantenimiento/especialidades";
        }
        try {
            especialidadService.createEspecialidad(request);
            redirectAttributes.addFlashAttribute("success", "Especialidad creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear especialidad: " + ex.getMessage());
        }
        return "redirect:/mantenimiento/especialidades";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('ESPECIALIDADES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            EspecialidadTecnicoDTO.Response esp = especialidadService.getEspecialidadById(id);
            model.addAttribute("idEspecialidad", esp.getIdEspecialidadTecnico());
            model.addAttribute("especialidad",
                    EspecialidadTecnicoDTO.Request.builder().nombreEspecialidad(esp.getNombreEspecialidad()).build());
            return "mantenimiento/especialidades/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar especialidad: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('ESPECIALIDADES_EDITAR')")
    public String updateEspecialidad(
            @PathVariable("id") Integer id,
            @Valid @ModelAttribute("especialidad") EspecialidadTecnicoDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.especialidad", result);
            redirectAttributes.addFlashAttribute("especialidad", request);
            redirectAttributes.addFlashAttribute("errorEspecialidadId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/mantenimiento/especialidades";
        }
        try {
            especialidadService.updateEspecialidad(id, request);
            redirectAttributes.addFlashAttribute("success", "Especialidad actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorEspecialidadId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorEspecialidadId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la especialidad: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorEspecialidadId", id);
        }
        return "redirect:/mantenimiento/especialidades";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ESPECIALIDADES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            EspecialidadTecnicoDTO.Response resp = especialidadService.getEspecialidadById(id);
            especialidadService.deleteEspecialidad(id);
            redirectAttributes.addFlashAttribute("success",
                    "Especialidad '" + resp.getNombreEspecialidad() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorEspecialidadDeleteId", id);
            redirectAttributes.addFlashAttribute("errorEspecialidadDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/mantenimiento/especialidades";
    }

}
