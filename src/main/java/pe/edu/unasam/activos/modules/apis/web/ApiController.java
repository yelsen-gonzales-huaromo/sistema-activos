package pe.edu.unasam.activos.modules.apis.web;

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
import pe.edu.unasam.activos.modules.apis.dto.ApiDto;
import pe.edu.unasam.activos.modules.apis.service.ApiService;

@Controller
@RequestMapping("/software/apis")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class ApiController {

    private final ApiService service;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('APIS_ACCEDER')")
    public String listar(
            Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);

            Page<ApiDto.Response> apiPage = service.getAll(query, normalizedPageable);

            model.addAttribute("apiPage", apiPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());

            if (!model.containsAttribute("api")) {
                model.addAttribute("api", new ApiDto.Request());
            }

            if (!fragment) {
                return "software/apis/index";
            } else {
                return "software/apis/apis-list :: apiList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar APIs", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('APIS_CREAR')")
    public String crear(@Valid @ModelAttribute("api") ApiDto.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.api", result);
            redirectAttributes.addFlashAttribute("api", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/software/apis";
        }
        try {
            service.create(request);
            redirectAttributes.addFlashAttribute("success", "API creada correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear API: " + ex.getMessage());
        }
        return "redirect:/software/apis";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('APIS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            ApiDto.Response resp = service.getById(id);
            model.addAttribute("idApi", resp.getIdApi());
            model.addAttribute("api", ApiDto.Request.builder()
                    .nombreApi(resp.getNombreApi())
                    .urlApi(resp.getUrlApi())
                    .versionApi(resp.getVersionApi())
                    .metodoAutenticacion(resp.getMetodoAutenticacion())
                    .descripcionApi(resp.getDescripcionApi())
                    .build());
            return "software/apis/modal/editarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar API: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('APIS_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("api") ApiDto.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.api", result);
            redirectAttributes.addFlashAttribute("api", request);
            redirectAttributes.addFlashAttribute("errorApiId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/software/apis";
        }
        try {
            service.update(id, request);
            redirectAttributes.addFlashAttribute("success", "API actualizada correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorApiId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorApiId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar la API: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorApiId", id);
        }
        return "redirect:/software/apis";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('APIS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            ApiDto.Response resp = service.getById(id);
            service.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "API '" + resp.getNombreApi() + "' eliminada correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorApiDeleteId", id);
            redirectAttributes.addFlashAttribute("errorApiDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/software/apis";
    }
}