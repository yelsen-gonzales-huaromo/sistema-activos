package pe.edu.unasam.activos.modules.equipos.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import pe.edu.unasam.activos.modules.equipos.dto.EquipoEspecificacionDTO;
import pe.edu.unasam.activos.modules.equipos.service.EquipoEspecificacionService;

import java.util.List;

@Controller
@RequestMapping("/equipos/especificaciones")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class EquipoEspecificacionController {

    private final EquipoEspecificacionService especificacionService;

    @GetMapping("/equipo/{idEquipo}")
    @ResponseBody
    public List<EquipoEspecificacionDTO.Response> listarPorEquipo(@PathVariable Integer idEquipo) {
        return especificacionService.listarPorEquipo(idEquipo);
    }
}