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
import pe.edu.unasam.activos.modules.equipos.dto.MarcaDTO;
import pe.edu.unasam.activos.modules.equipos.service.MarcaService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/marcas")
public class MarcaController {
    private final MarcaService marcaService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MARCAS_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<MarcaDTO.Response> marcaPage = marcaService.getAll(query, normalizedPageable);

            model.addAttribute("marcaPage", marcaPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("marca")) {
                model.addAttribute("marca", new MarcaDTO.Request());
            }

            if (!fragment) {
                return "inventario/marcas/index";
            } else {
                return "inventario/marcas/marcas-list :: marcaList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar marcas", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MARCAS_CREAR')")
    public String crear(@Valid @ModelAttribute("marca") MarcaDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.marca", result);
            redirectAttributes.addFlashAttribute("marca", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/marcas";
        }
        try {
            marcaService.create(request);
            redirectAttributes.addFlashAttribute("success", "Marca creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear marca: " + ex.getMessage());
        }
        return "redirect:/equipos/marcas";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('MARCAS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            MarcaDTO.Response marca = marcaService.getById(id);
            model.addAttribute("idMarca", marca.getIdMarca());
            model.addAttribute("marca", MarcaDTO.Request.builder()
                    .nombreMarca(marca.getNombreMarca())
                    .descripcionMarca(marca.getDescripcionMarca())
                    .build());
            return "inventario/marcas/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar marca: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('MARCAS_EDITAR')")
    public String updateMarca(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("marca") MarcaDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.marca", result);
            redirectAttributes.addFlashAttribute("marca", request);
            redirectAttributes.addFlashAttribute("errorMarcaId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/marcas";
        }
        try {
            // Preservar valores no presentes en el formulario
            MarcaDTO.Response existente = marcaService.getById(id);
            if (request.getNombreMarca() == null) {
                request.setNombreMarca(existente.getNombreMarca());
            }
            if (request.getDescripcionMarca() == null) {
                request.setDescripcionMarca(existente.getDescripcionMarca());
            }

            marcaService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Marca actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMarcaId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMarcaId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la marca: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorMarcaId", id);
        }
        return "redirect:/equipos/marcas";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('MARCAS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            MarcaDTO.Response resp = marcaService.getById(id);
            marcaService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Marca '" + resp.getNombreMarca() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMarcaDeleteId", id);
            redirectAttributes.addFlashAttribute("errorMarcaDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/marcas";
    }
}
