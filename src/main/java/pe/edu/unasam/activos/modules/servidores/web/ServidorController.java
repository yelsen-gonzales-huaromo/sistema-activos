package pe.edu.unasam.activos.modules.servidores.web;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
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
import pe.edu.unasam.activos.modules.servidores.dto.ServidorDTO;
import pe.edu.unasam.activos.modules.servidores.service.RolServidorService;
import pe.edu.unasam.activos.modules.servidores.service.ServidorService;
import pe.edu.unasam.activos.modules.servidores.service.RecursoService;
import pe.edu.unasam.activos.common.enums.TipoServidor;

import java.util.List;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping({ "/servidor/servidores" })
public class ServidorController {

    private final ServidorService servidorService;
    private final RolServidorService rolServidorService;
    private final RecursoService recursoService;
    private final PaginationProperties paginationProperties;

    private String buildRedirectPathFromReferer(HttpServletRequest request) {
        final String base = "redirect:/servidor/servidores";
        String referer = request != null ? request.getHeader("Referer") : null;
        if (referer == null || referer.isBlank()) {
            return base;
        }
        try {
            java.net.URI uri = java.net.URI.create(referer);
            String queryStr = uri.getQuery();
            if (queryStr == null || queryStr.isBlank()) {
                return base;
            }
            java.util.Map<String, String> params = java.util.Arrays.stream(queryStr.split("&"))
                    .map(s -> s.split("=", 2))
                    .filter(arr -> arr.length == 2)
                    .collect(java.util.stream.Collectors.toMap(arr -> arr[0], arr -> arr[1], (a, b) -> a,
                            java.util.LinkedHashMap::new));
            StringBuilder sb = new StringBuilder(base);
            String sep = "?";
            for (String key : new String[] { "page", "size", "query", "rolId", "tipo" }) {
                String val = params.get(key);
                if (val != null && !val.isBlank()) {
                    sb.append(sep).append(key).append("=").append(val);
                    sep = "&";
                }
            }
            return sb.toString();
        } catch (Exception e) {
            return base;
        }
    }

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
            @RequestParam(required = false) String rolId,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        try {
            int normalizedSize = paginationProperties.normalizeSize(pageable.getPageSize());
            Pageable normalizedPageable = PageRequest.of(pageable.getPageNumber(), normalizedSize);
            TipoServidor filtroTipo = null;
            if (tipo != null && !tipo.isBlank() && !"tipos".equalsIgnoreCase(tipo)) {
                try {
                    filtroTipo = TipoServidor.valueOf(tipo.trim().toUpperCase());
                } catch (IllegalArgumentException ex) {
                    filtroTipo = null;
                }
            }

            Integer filtroRolId = null;
            if (rolId != null && !rolId.isBlank() && !"roles".equalsIgnoreCase(rolId)) {
                try {
                    filtroRolId = Integer.valueOf(rolId.trim());
                } catch (NumberFormatException ex) {
                    filtroRolId = null;
                }
            }
            
            Page<ServidorDTO.Response> page = servidorService.listar(query, filtroTipo, filtroRolId,
                    normalizedPageable);

            model.addAttribute("servidorPage", page);
            model.addAttribute("pageSizes", paginationProperties.getAllowedSizes());
            model.addAttribute("defaultPageSize", paginationProperties.getDefaultSize());
            model.addAttribute("roles", rolServidorService.getAllAsList());
            model.addAttribute("rol", rolId);
            model.addAttribute("query", query);
            model.addAttribute("tipo", tipo);

            model.addAttribute("roles", rolServidorService.getAllAsList());
            model.addAttribute("tiposServidor", TipoServidor.values());
            model.addAttribute("recursos", recursoService.getAllAsList());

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
                        .recursoIds(s.getRecursoIds())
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
            model.addAttribute("recursosServidor", servidorService.getRecursosByServidorId(id));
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
                    .recursoIds(s.getRecursoIds())
                    .build());
            model.addAttribute("roles", rolServidorService.getAllAsList());
            model.addAttribute("tiposServidor", pe.edu.unasam.activos.common.enums.TipoServidor.values());
            // Listas necesarias para el step de recursos en el modal Editar
            model.addAttribute("recursos", recursoService.getAllAsList());
            return "servidor/servidores/modal/EditarModal :: editarForm";
        } catch (NotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage(), e);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al cargar servidor", e);
        }
    }

    @GetMapping("/eliminar/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ELIMINAR')")
    public String eliminar(@PathVariable("id") Integer id, Model model, Pageable pageable,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String rolId,
            @RequestParam(required = false) String tipo) {
        model.addAttribute("eliminarId", id);
        return listar(model, pageable, null, id, query, rolId, tipo, false);
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('SERVIDORES_CREAR')")
    public String crear(@Valid @ModelAttribute("servidor") ServidorDTO.Request request,
            BindingResult result,
            @RequestParam(name = "recursoIds", required = false) List<Integer> recursoIds,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String rolId,
            @RequestParam(required = false) String tipo,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.servidor", result);
            redirectAttributes.addFlashAttribute("servidor", request);
            request.setRecursoIds(recursoIds);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            return buildRedirectPathFromReferer(httpRequest);
        }
        try {
            request.setRecursoIds(recursoIds);
            servidorService.crear(request);
            redirectAttributes.addFlashAttribute("success", "Servidor creado correctamente.");
        } catch (BusinessException ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", ex.getMessage());
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("modalCrearError", true);
            redirectAttributes.addFlashAttribute("error", "Error al crear servidor: " + ex.getMessage());
        }
        return buildRedirectPathFromReferer(httpRequest);
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_EDITAR')")
    public String actualizar(@PathVariable("id") Integer id,
            @Valid @ModelAttribute("servidor") ServidorDTO.Request request,
            BindingResult result,
            @RequestParam(name = "recursoIds", required = false) List<Integer> recursoIds,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String rolId,
            @RequestParam(required = false) String tipo,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.servidor", result);
            redirectAttributes.addFlashAttribute("servidor", request);
            request.setRecursoIds(recursoIds);
            redirectAttributes.addFlashAttribute("errorServidorId", id);
            redirectAttributes.addFlashAttribute("error", buildErrorMessage(result));
            return buildRedirectPathFromReferer(httpRequest);
        }
        try {
            request.setRecursoIds(recursoIds);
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
        return buildRedirectPathFromReferer(httpRequest);
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAnyAuthority('SERVIDORES_ELIMINAR')")
    public String borrar(@PathVariable("id") Integer id,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String rolId,
            @RequestParam(required = false) String tipo,
            RedirectAttributes redirectAttributes,
            HttpServletRequest httpRequest) {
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
        return buildRedirectPathFromReferer(httpRequest);
    }
}
