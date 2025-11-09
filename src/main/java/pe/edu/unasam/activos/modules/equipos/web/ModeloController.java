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
import pe.edu.unasam.activos.modules.equipos.dto.ModeloDTO;
import pe.edu.unasam.activos.modules.equipos.service.ModeloService;
import pe.edu.unasam.activos.modules.equipos.service.MarcaService;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/equipos/modelos")
public class ModeloController {
    private final ModeloService modeloService;
    private final MarcaService marcaService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MODELOS_ACCEDER')")
    public String listar(Model model,
            @RequestParam(required = false) String query,
            @RequestParam(required = false, defaultValue = "false") boolean fragment,
            Pageable pageable) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            Page<ModeloDTO.Response> modeloPage = modeloService.getAll(query, normalizedPageable);

            model.addAttribute("modeloPage", modeloPage);
            model.addAttribute("query", query);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
            model.addAttribute("marcas", marcaService.getAllAsList());

            if (!model.containsAttribute("modelo")) {
                model.addAttribute("modelo", new ModeloDTO.Request());
            }

            if (!fragment) {
                return "inventario/modelos/index";
            } else {
                return "inventario/modelos/modelos-list :: modeloList";
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar modelos", e);
        }
    }

    @GetMapping("/api/by-marca/{idMarca}")
    @ResponseBody
    public java.util.List<ModeloDTO.Response> listarPorMarca(@PathVariable("idMarca") Integer idMarca) {
        try {
            // Filtro estandarizado: modelos por id de marca, sin fallback
            return modeloService.getByMarcaId(idMarca);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al listar modelos por marca", e);
        }
    }

    @PostMapping
    @PreAuthorize("hasAuthority('MODELOS_CREAR')")
    public String crear(@Valid @ModelAttribute("modelo") ModeloDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.modelo", result);
            redirectAttributes.addFlashAttribute("modelo", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/equipos/modelos";
        }
        try {
            modeloService.create(request);
            redirectAttributes.addFlashAttribute("success", "Modelo creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear modelo: " + ex.getMessage());
        }
        return "redirect:/equipos/modelos";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('MODELOS_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            ModeloDTO.Response modelo = modeloService.getById(id);
            model.addAttribute("idModelo", modelo.getIdModelo());
            model.addAttribute("modelo", ModeloDTO.Request.builder()
                    .nombreModelo(modelo.getNombreModelo())
                    .descripcionModelo(modelo.getDescripcionModelo())
                    .anoLanzamiento(modelo.getAnoLanzamiento())
                    .idMarca(modelo.getIdMarca())
                    .build());
            model.addAttribute("marcas", marcaService.getAllAsList());
            return "inventario/modelos/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Error al cargar modelo: " + e.getMessage(), e);
        }
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('MODELOS_EDITAR')")
    public String updateModelo(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("modelo") ModeloDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.modelo", result);
            redirectAttributes.addFlashAttribute("modelo", request);
            redirectAttributes.addFlashAttribute("errorModeloId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/equipos/modelos";
        }
        try {
            // Preservar valores no presentes en el formulario
            ModeloDTO.Response existente = modeloService.getById(id);
            if (request.getNombreModelo() == null) {
                request.setNombreModelo(existente.getNombreModelo());
            }
            if (request.getDescripcionModelo() == null) {
                request.setDescripcionModelo(existente.getDescripcionModelo());
            }
            if (request.getAnoLanzamiento() == null) {
                request.setAnoLanzamiento(existente.getAnoLanzamiento());
            }

            modeloService.update(id, request);
            redirectAttributes.addFlashAttribute("success", "Modelo actualizado correctamente.");
        } catch (NotFoundException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorModeloId", id);
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorModeloId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el modelo: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorModeloId", id);
        }
        return "redirect:/equipos/modelos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('MODELOS_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id,
            RedirectAttributes redirectAttributes) {
        try {
            ModeloDTO.Response resp = modeloService.getById(id);
            modeloService.delete(id);
            redirectAttributes.addFlashAttribute("success",
                    "Modelo '" + resp.getNombreModelo() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorModeloDeleteId", id);
            redirectAttributes.addFlashAttribute("errorModeloDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/equipos/modelos";
    }
}
