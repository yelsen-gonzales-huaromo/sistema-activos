package pe.edu.unasam.activos.modules.servidores.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;
import pe.edu.unasam.activos.modules.servidores.dto.ServidorRecursoDTO;
import pe.edu.unasam.activos.modules.servidores.service.RolServidorService;
import pe.edu.unasam.activos.modules.servidores.service.ServidorService;
import pe.edu.unasam.activos.modules.servidores.service.ServidorRecursoService;
import pe.edu.unasam.activos.modules.servidores.service.RecursoService;
import pe.edu.unasam.activos.modules.equipos.service.UnidadService;
import pe.edu.unasam.activos.common.enums.TipoServidor;

import java.util.List;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping({ "/servidor/servidores" })
public class ServidorController {

    private final ServidorService servidorService;
    private final RolServidorService rolServidorService;
    private final ServidorRecursoService servidorRecursoService;
    private final RecursoService recursoService;
    private final UnidadService unidadService;
    private final PaginationProperties paginationProperties;

    private String buildErrorMessage(BindingResult result) {
        return "Corrige los siguientes errores:\n" + result.getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .distinct()
                .collect(java.util.stream.Collectors.joining("\n"));
    }

    @GetMapping
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ACCEDER')")
    public String listar(Model model, Pageable pageable,
            @RequestParam(required = false) Integer editarId,
            @RequestParam(required = false) Integer eliminarId,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            // Parsear 'tipo' con soporte para valor 'todos' y valores inválidos
            TipoServidor filtroTipo = null;
            if (tipo != null && !tipo.isBlank() && !"todos".equalsIgnoreCase(tipo)) {
                try {
                    filtroTipo = TipoServidor.valueOf(tipo.trim().toUpperCase());
                } catch (IllegalArgumentException ex) {
                    filtroTipo = null; // Ignorar valores no válidos
                }
            }
            Page<ServidorDTO.Response> page = servidorService.listar(query, filtroTipo, normalizedPageable);

            model.addAttribute("servidorPage", page);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
            model.addAttribute("query", query);
            model.addAttribute("tipo", tipo);

            // Datos para selects de modales
            model.addAttribute("roles", rolServidorService.getAllAsList());
            model.addAttribute("tiposServidor", pe.edu.unasam.activos.common.enums.TipoServidor.values());
            // Listas para el stepper de recursos en el modal Crear
            model.addAttribute("recursos", recursoService.getAllAsList());
            model.addAttribute("unidades", unidadService.getAllAsList());

            if (!model.containsAttribute("servidor")) {
                model.addAttribute("servidor", new ServidorDTO.Request());
            }

            if (editarId != null) {
                ServidorDTO.Response s = servidorService.getById(editarId)
                        .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + editarId));
                model.addAttribute("idServidor", s.getIdServidor());
                model.addAttribute("servidor", ServidorDTO.Request.builder()
                        .nombreServidor(s.getNombreServidor())
                        .hosting(s.getHosting())
                        .direccionIp(s.getDireccionIp())
                        .puertoPrincipal(s.getPuertoPrincipal())
                        .usuarioAdmin(s.getUsuarioAdmin())
                        .tipoServidor(s.getTipoServidor())
                        .idRolServidor(s.getIdRolServidor())
                        .build());
                model.addAttribute("openEdit", true);
            }

            if (eliminarId != null) {
                ServidorDTO.Response s = servidorService.getById(eliminarId)
                        .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + eliminarId));
                model.addAttribute("deleteId", s.getIdServidor());
                model.addAttribute("deleteNombre", s.getNombreServidor());
                model.addAttribute("openDelete", true);
            }

            if (fragment) {
                return "servidor/servidores/servidores-list :: list";
            }
            return "servidor/servidores/index";
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al listar servidores", e);
        }
    }

    @GetMapping("/detalle/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ACCEDER')")
    public String detalle(@PathVariable("id") Integer id, Model model) {
        try {
            ServidorDTO.Response s = servidorService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + id));
            model.addAttribute("servidorDetalle", s);
            // Recursos asignados (opcional: puede ser lista vacía)
            List<ServidorRecursoDTO.Response> recursos = servidorRecursoService.getRecursosByServidor(id);
            model.addAttribute("recursosServidor", recursos);
            return "servidor/servidores/modal/DetalleModal :: detalle";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al obtener detalles", e);
        }
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_EDITAR')")
    public String editar(@PathVariable("id") Integer id, Model model) {
        try {
            ServidorDTO.Response s = servidorService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + id));
            model.addAttribute("idServidor", s.getIdServidor());
            model.addAttribute("servidor", ServidorDTO.Request.builder()
                    .nombreServidor(s.getNombreServidor())
                    .hosting(s.getHosting())
                    .direccionIp(s.getDireccionIp())
                    .puertoPrincipal(s.getPuertoPrincipal())
                    .usuarioAdmin(s.getUsuarioAdmin())
                    .tipoServidor(s.getTipoServidor())
                    .idRolServidor(s.getIdRolServidor())
                    .build());
            model.addAttribute("roles", rolServidorService.getAllAsList());
            model.addAttribute("tiposServidor", pe.edu.unasam.activos.common.enums.TipoServidor.values());
            // Listas necesarias para el step de recursos en el modal Editar
            model.addAttribute("recursos", recursoService.getAllAsList());
            model.addAttribute("unidades", unidadService.getAllAsList());
            return "servidor/servidores/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al cargar servidor", e);
        }
    }

    @GetMapping("/eliminar/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id, Model model, Pageable pageable) {
        model.addAttribute("eliminarId", id);
        return listar(model, pageable, null, id, null, null, false);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SERVIDORES_CREAR')")
    public String crear(@Valid @ModelAttribute("servidor") ServidorDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.servidor", result);
            redirectAttributes.addFlashAttribute("servidor", request);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return "redirect:/servidor/servidores";
        }
        try {
            servidorService.crear(request);
            redirectAttributes.addFlashAttribute("success", "Servidor creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear servidor: " + ex.getMessage());
        }
        return "redirect:/servidor/servidores";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("servidor") ServidorDTO.Request request,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.servidor", result);
            redirectAttributes.addFlashAttribute("servidor", request);
            redirectAttributes.addFlashAttribute("errorServidorId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/servidor/servidores";
        }
        try {
            servidorService.actualizar(id, request);
            redirectAttributes.addFlashAttribute("success", "Servidor actualizado correctamente.");
        } catch (NotFoundException | BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("errorServidorId", id);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error",
                    "Error inesperado al actualizar el servidor: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorServidorId", id);
        }
        return "redirect:/servidor/servidores";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ELIMINAR')")
    public String borrar(@PathVariable("id") Integer id, RedirectAttributes redirectAttributes) {
        try {
            ServidorDTO.Response s = servidorService.getById(id)
                    .orElseThrow(() -> new NotFoundException("Servidor no encontrado con ID: " + id));
            servidorService.eliminar(id);
            redirectAttributes.addFlashAttribute("success",
                    "Servidor '" + s.getNombreServidor() + "' eliminado correctamente.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorServidorDeleteId", id);
            redirectAttributes.addFlashAttribute("errorServidorDeleteNombre", "ID " + id);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/servidor/servidores";
    }

    // ========== ENDPOINTS PARA GESTIÓN DE RECURSOS ==========

    @GetMapping("/recursos/nuevo")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_CREAR')")
    public String nuevoConRecursos(Model model) {
        model.addAttribute("servidor", new ServidorDTO.Request());
        model.addAttribute("roles", rolServidorService.getAllAsList());
        model.addAttribute("tiposServidor", TipoServidor.values());
        model.addAttribute("recursos", recursoService.getAllAsList());
        model.addAttribute("unidades", unidadService.getAllAsList());
        return "servidor/servidores/servidor-recursos-nuevo";
    }

    @GetMapping("/{id}/recursos")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ACCEDER')")
    @ResponseBody
    public List<ServidorRecursoDTO.Response> getRecursosServidor(@PathVariable("id") Integer id) {
        return servidorRecursoService.getRecursosByServidor(id);
    }

    @PostMapping("/{id}/recursos")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_EDITAR')")
    @ResponseBody
    public ResponseEntity<?> asignarRecursos(@PathVariable("id") Integer id,
            @RequestBody List<ServidorRecursoDTO.Request> recursos) {
        try {
            servidorRecursoService.asignarRecursosAServidor(id, recursos);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Error al asignar recursos: " + e.getMessage());
        }
    }

    @PostMapping("/crear-con-recursos")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_CREAR')")
    public String crearConRecursos(@Valid @ModelAttribute("servidor") ServidorDTO.Request servidorRequest,
            BindingResult result,
            @RequestParam("recursos") String recursosJson,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            // Reabrir el modal Crear en la misma página de listado
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.servidor", result);
            redirectAttributes.addFlashAttribute("servidor", servidorRequest);
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return "redirect:/servidor/servidores";
        }

        try {
            // Crear el servidor
            ServidorDTO.Response servidorCreado = servidorService.crear(servidorRequest);

            // Procesar recursos si se proporcionaron
            if (recursosJson != null && !recursosJson.trim().isEmpty() && !recursosJson.equals("[]")) {
                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                List<ServidorRecursoDTO.Request> recursos = mapper.readValue(recursosJson,
                        mapper.getTypeFactory().constructCollectionType(List.class, ServidorRecursoDTO.Request.class));

                if (!recursos.isEmpty()) {
                    servidorRecursoService.asignarRecursosAServidor(servidorCreado.getIdServidor(), recursos);
                }
            }

            redirectAttributes.addFlashAttribute("success",
                    "Servidor creado correctamente con sus recursos asignados.");
            return "redirect:/servidor/servidores";

        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
            redirectAttributes.addFlashAttribute("servidor", servidorRequest);
            return "redirect:/servidor/servidores";
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear servidor: " + ex.getMessage());
            redirectAttributes.addFlashAttribute("servidor", servidorRequest);
            return "redirect:/servidor/servidores";
        }
    }
}
