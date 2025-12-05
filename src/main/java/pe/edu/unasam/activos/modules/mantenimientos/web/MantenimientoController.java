package pe.edu.unasam.activos.modules.mantenimientos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.activos.modules.mantenimientos.dto.MantenimientoDTO;
import pe.edu.unasam.activos.modules.mantenimientos.domain.Mantenimiento;
import pe.edu.unasam.activos.modules.mantenimientos.service.MantenimientoService;

@Controller
@RequestMapping("/mantenimiento")
@RequiredArgsConstructor
public class MantenimientoController {

    private final MantenimientoService mantenimientoService;

    @GetMapping("/mantenimientos")
    @PreAuthorize("hasAuthority('MANTENIMIENTOS_ACCEDER')")
    public String vista(Model model, @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        return "mantenimiento/mantenimientos/index";
    }

    @GetMapping("/calendario")
    @PreAuthorize("hasAuthority('MANTENIMIENTOS_ACCEDER')")
    public String calendario(Model model, @RequestParam(required = false, defaultValue = "false") boolean fragment) {
        return "mantenimiento/calendarios/index";
    }

    @PostMapping("/mantenimientos/solicitud")
    @ResponseBody
    public ResponseEntity<MantenimientoDTO.Response> crearSolicitud(@RequestBody MantenimientoDTO.Request request) {
        Mantenimiento m = mantenimientoService.crearSolicitud(request.getIdActivo(), request.getMotivo(), request.getIdUsuario());
        MantenimientoDTO.Response resp = MantenimientoDTO.Response.builder()
                .idMantenimiento(m.getIdMantenimiento())
                .codigoMantenimiento(m.getCodigoMantenimiento())
                .problemaReportado(m.getProblemaReportado())
                .estado(String.valueOf(m.getEstadoMantenimiento()))
                .fase(String.valueOf(m.getFaseMantenimiento()))
                .fechaRecibido(m.getFechaRecibido())
                .fechaProgramada(m.getFechaProgramada())
                .build();
        return ResponseEntity.ok(resp);
    }
}
