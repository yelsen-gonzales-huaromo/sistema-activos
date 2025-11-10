package pe.edu.unasam.activos.modules.aplicativos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.activos.modules.aplicativos.dto.InstalacionAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.service.InstalacionAplicativoService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/software/instalaciones")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class InstalacionAplicativoController {

    private final InstalacionAplicativoService instalacionService;

    @GetMapping("/equipo/{idEquipo}")
    @ResponseBody
    public List<InstalacionAplicativoDTO.Response> listarPorEquipo(@PathVariable Integer idEquipo) {
        return instalacionService.listarPorEquipo(idEquipo);
    }

    @GetMapping("/aplicativo/{idAplicativo}")
    @ResponseBody
    public List<InstalacionAplicativoDTO.Response> listarPorAplicativo(@PathVariable Integer idAplicativo) {
        return instalacionService.listarPorAplicativo(idAplicativo);
    }

    @PostMapping
    @ResponseBody
    @PreAuthorize("hasAuthority('EQUIPOS_CREAR') or hasAuthority('EQUIPOS_EDITAR')")
    public InstalacionAplicativoDTO.Response crear(@RequestBody InstalacionAplicativoDTO.Request request) {
        return instalacionService.crear(request);
    }

    @PostMapping("/update")
    @ResponseBody
    @PreAuthorize("hasAuthority('EQUIPOS_EDITAR')")
    public InstalacionAplicativoDTO.Response actualizar(@RequestBody InstalacionAplicativoDTO.Request request) {
        return instalacionService.actualizar(request);
    }

    @PostMapping("/delete")
    @ResponseBody
    @PreAuthorize("hasAuthority('EQUIPOS_ELIMINAR') or hasAuthority('EQUIPOS_EDITAR')")
    public Map<String, Object> eliminar(@RequestParam Integer idEquipo, @RequestParam Integer idLicencia) {
        instalacionService.desactivarInstalacion(idEquipo, idLicencia);
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        return resp;
    }
}
