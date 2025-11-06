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
import pe.edu.unasam.activos.modules.servidores.dto.RolServidorDTO;
import pe.edu.unasam.activos.modules.servidores.service.RolServidorService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping({"/servidor/rol_servidores"})
public class RolServidorController {

    private final RolServidorService rolServidorService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_ACCEDER')")
    public String listar(Model model, Pageable pageable,
            @RequestParam(required = false) Integer editarId,
            @RequestParam(required = false) Integer eliminarId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<RolServidorDTO.Response> page = rolServidorService.getAll(query, normalizedPageable);

            model.addAttribute("rolPage", page);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
            model.addAttribute("query", query);

            if (!model.containsAttribute("rol")) {
                model.addAttribute("rol", new RolServidorDTO.Request());
            }

            if (editarId != null) {
                RolServidorDTO.Response r = rolServidorService.getById(editarId)
                        .orElseThrow(() -> new NotFoundException("Rol no encontrado con ID: " + editarId));
                model.addAttribute("idRolServidor", r.getIdRolServidor());
                model.addAttribute("rol", RolServidorDTO.Request.builder()
                        .rolServidor(r.getRolServidor())
                        .descripcionRol(r.getDescripcionRol())
                        .nivelCriticidad(r.getNivelCriticidad())
                        .build());
                model.addAttribute("openEdit", true);
            }

            if (eliminarId != null) {
                RolServidorDTO.Response r = rolServidorService.getById(eliminarId)
                        .orElseThrow(() -> new NotFoundException("Rol no encontrado con ID: " + eliminarId));
                model.addAttribute("deleteId", r.getIdRolServidor());
                model.addAttribute("deleteNombre", r.getRolServidor());
                model.addAttribute("openDelete", true);
            }

            if (fragment) {
                return "servidor/rol_servidores/rol-list :: list";
            }
            return "servidor/rol_servidores/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar roles", e);
        }
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            RolServidorDTO.Response r = rolServidorService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Rol no encontrado con ID: " + id));
            model.addAttribute("idRolServidor", r.getIdRolServidor());
            model.addAttribute("rol", RolServidorDTO.Request.builder()
                    .rolServidor(r.getRolServidor())
                    .descripcionRol(r.getDescripcionRol())
                    .nivelCriticidad(r.getNivelCriticidad())
                    .build());
            return "servidor/rol_servidores/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al cargar rol", e);
        }
    }

    @GetMapping("/eliminar/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id, Model model, Pageable pageable) {
        model.addAttribute("eliminarId", id);
        return listar(model, pageable, null, id, null, false);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_CREAR')")
    public String crear(@Valid @ModelAttribute("rol") RolServidorDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.rol", result);
            redirectAttributes.addFlashAttribute("rol", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/servidor/rol_servidores";
        }
        try {
            rolServidorService.create(request);
            redirectAttributes.addFlashAttribute("success", "Rol de servidor creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear rol: " + ex.getMessage());
        }
        return "redirect:/servidor/rol_servidores";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("rol") RolServidorDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.rol", result);
            redirectAttributes.addFlashAttribute("rol", request);
            redirectAttributes.addFlashAttribute("errorRolId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/servidor/rol_servidores";
        }
        try {
            rolServidorService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Rol de servidor actualizado correctamente.");
        } catch (NotFoundException | BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorRolId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error inesperado al actualizar el rol: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorRolId", id);
        }
        return "redirect:/servidor/rol_servidores";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('ROL_DE_SERVIDORES_ELIMINAR')")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            RolServidorDTO.Response r = rolServidorService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Rol de servidor no encontrado con ID: " + id));
            rolServidorService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Rol '" + r.getRolServidor() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorRolDeleteId", id);
            redirectAttributes.addFlashAttribute("errorRolDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/servidor/rol_servidores";
    }
}
