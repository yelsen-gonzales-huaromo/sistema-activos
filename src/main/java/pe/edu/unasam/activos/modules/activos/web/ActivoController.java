package pe.edu.unasam.activos.modules.activos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.unasam.activos.common.exception.BusinessException;
import pe.edu.unasam.activos.modules.activos.dto.ActivoDTO;
import pe.edu.unasam.activos.modules.activos.service.ActivoService;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OrigenRepository;
import pe.edu.unasam.activos.modules.proveedores.repository.ProveedorRepository;

@Controller
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
@RequestMapping("/inventario/activos")
public class ActivoController {

    private final ActivoService activoService;
    private final OrigenRepository origenRepository;
    private final ProveedorRepository proveedorRepository;

    @GetMapping
    @PreAuthorize("hasAuthority('ACTIVOS_ACCEDER')")
    public String listarActivos(@PageableDefault(size = 10) Pageable pageable,
            @RequestParam(value = "fragment", required = false) Boolean fragment,
            Model model) {
        Page<ActivoDTO.Response> page = activoService.getAllActivos(pageable);
        model.addAttribute("activoPage", page);
        model.addAttribute("activo", new ActivoDTO.Request());
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());

        if (Boolean.TRUE.equals(fragment)) {
            return "inventario/activos/activos-list :: activoList";
        }
        return "inventario/activos/index";
    }

    @GetMapping("/editar/{id}")
    @PreAuthorize("hasAuthority('ACTIVOS_EDITAR')")
    public String editarActivo(@PathVariable Integer id, Model model) {
        model.addAttribute("editForm", activoService.getActivoById(id));
        model.addAttribute("origenes", origenRepository.findAll());
        model.addAttribute("proveedores", proveedorRepository.findAll());
        return "inventario/activos/modal/editarModal :: editarForm";
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ACTIVOS_CREAR')")
    public String crearActivo(@ModelAttribute("activo") ActivoDTO.Request request,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("error", "Validación fallida al crear activo.");
                ra.addFlashAttribute("modalCrearError", true);
                return "redirect:/inventario/activos";
            }
            activoService.create(request);
            ra.addFlashAttribute("success", "Activo creado correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("modalCrearError", true);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al crear el activo.");
            ra.addFlashAttribute("modalCrearError", true);
        }
        return "redirect:/inventario/activos";
    }

    @PostMapping("/update/{id}")
    @PreAuthorize("hasAuthority('ACTIVOS_EDITAR')")
    public String actualizarActivo(@PathVariable Integer id,
            @ModelAttribute("activo") ActivoDTO.Request request,
            BindingResult bindingResult,
            RedirectAttributes ra) {
        try {
            if (bindingResult.hasErrors()) {
                ra.addFlashAttribute("error", "Validación fallida al actualizar activo.");
                ra.addFlashAttribute("errorActivoId", id);
                return "redirect:/inventario/activos";
            }
            activoService.update(id, request);
            ra.addFlashAttribute("success", "Activo actualizado correctamente.");
        } catch (BusinessException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("errorActivoId", id);
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "Ocurrió un error al actualizar el activo.");
            ra.addFlashAttribute("errorActivoId", id);
        }
        return "redirect:/inventario/activos";
    }

    @PostMapping("/delete/{id}")
    @PreAuthorize("hasAuthority('ACTIVOS_ELIMINAR')")
    public String eliminarActivo(@PathVariable Integer id, RedirectAttributes ra) {
        try {
            activoService.delete(id);
            ra.addFlashAttribute("success", "Activo eliminado correctamente.");
        } catch (Exception ex) {
            ra.addFlashAttribute("error", "No se pudo eliminar el activo.");
            ra.addFlashAttribute("errorActivoDeleteId", id);
        }
        return "redirect:/inventario/activos";
    }
}
