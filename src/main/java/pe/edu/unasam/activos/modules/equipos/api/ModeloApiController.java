package pe.edu.unasam.activos.modules.equipos.api;

import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import pe.edu.unasam.activos.modules.equipos.dto.ModeloDTO;
import pe.edu.unasam.activos.modules.equipos.service.ModeloService;

import java.util.List;

@RestController
@RequestMapping(path = "/equipos/modelos/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class ModeloApiController {

    private final ModeloService modeloService;

    @GetMapping("/by-marca/{idMarca}")
    public List<ModeloDTO.Response> getByMarca(@PathVariable("idMarca") Integer idMarca) {
        return modeloService.getByMarcaId(idMarca);
    }
}
