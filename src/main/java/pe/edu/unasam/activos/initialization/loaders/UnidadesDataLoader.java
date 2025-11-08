package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.equipos.domain.CategoriaComponente;
import pe.edu.unasam.activos.modules.equipos.domain.Unidad;
import pe.edu.unasam.activos.modules.equipos.repository.CategoriaComponenteRepository;
import pe.edu.unasam.activos.modules.equipos.repository.UnidadRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(24)
@RequiredArgsConstructor
public class UnidadesDataLoader extends AbstractDataLoader {

    private final UnidadRepository unidadRepository;
    private final CategoriaComponenteRepository categoriaComponenteRepository;

    @Override
    protected String getLoaderName() {
        return "Unidades de Medida";
    }

    @Override
    protected boolean shouldLoad() {
        return unidadRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        List<Unidad> unidades = new ArrayList<>();

        // ALMACENAMIENTO
        unidades.add(crearUnidad("Byte", "B", "Almacenamiento"));
        unidades.add(crearUnidad("Kilobyte", "KB", "Almacenamiento"));
        unidades.add(crearUnidad("Megabyte", "MB", "Almacenamiento"));
        unidades.add(crearUnidad("Gigabyte", "GB", "Almacenamiento"));
        unidades.add(crearUnidad("Terabyte", "TB", "Almacenamiento"));
        unidades.add(crearUnidad("Petabyte", "PB", "Almacenamiento"));

        // FRECUENCIA
        unidades.add(crearUnidad("Hertz", "Hz", "Procesador"));
        unidades.add(crearUnidad("Kilohertz", "KHz", "Procesador"));
        unidades.add(crearUnidad("Megahertz", "MHz", "Procesador"));
        unidades.add(crearUnidad("Gigahertz", "GHz", "Procesador"));

        // MEMORIA
        unidades.add(crearUnidad("Megabyte RAM", "MB", "Memoria RAM"));
        unidades.add(crearUnidad("Gigabyte RAM", "GB", "Memoria RAM"));
        unidades.add(crearUnidad("Terabyte RAM", "TB", "Memoria RAM"));

        // ENERGÍA
        unidades.add(crearUnidad("Watt", "W", "Energía"));
        unidades.add(crearUnidad("Kilowatt", "KW", "Energía"));
        unidades.add(crearUnidad("Watt-hora", "Wh", "Energía"));
        unidades.add(crearUnidad("Kilowatt-hora", "KWh", "Energía"));
        unidades.add(crearUnidad("Voltio", "V", "Energía"));
        unidades.add(crearUnidad("Amperio", "A", "Energía"));
        unidades.add(crearUnidad("Miliamperio-hora", "mAh", "Energía"));

        // VELOCIDAD
        unidades.add(crearUnidad("Bits por segundo", "bps", "Red"));
        unidades.add(crearUnidad("Kilobits por segundo", "Kbps", "Red"));
        unidades.add(crearUnidad("Megabits por segundo", "Mbps", "Red"));
        unidades.add(crearUnidad("Gigabits por segundo", "Gbps", "Red"));
        unidades.add(crearUnidad("Páginas por minuto", "ppm", "Impresión"));
        unidades.add(crearUnidad("Revoluciones por minuto", "RPM", "Almacenamiento"));

        // DIMENSIONES / LONGITUD
        unidades.add(crearUnidad("Milímetro", "mm", "Dimensiones"));
        unidades.add(crearUnidad("Centímetro", "cm", "Dimensiones"));
        unidades.add(crearUnidad("Metro", "m", "Dimensiones"));
        unidades.add(crearUnidad("Pulgada", "in", "Dimensiones"));
        unidades.add(crearUnidad("Pie", "ft", "Dimensiones"));

        // PESO
        unidades.add(crearUnidad("Gramo", "g", "Peso"));
        unidades.add(crearUnidad("Kilogramo", "kg", "Peso"));
        unidades.add(crearUnidad("Libra", "lb", "Peso"));
        unidades.add(crearUnidad("Onza", "oz", "Peso"));

        // RESOLUCIÓN
        unidades.add(crearUnidad("Puntos por pulgada", "dpi", "Impresión"));
        unidades.add(crearUnidad("Píxeles por pulgada", "ppi", "Pantalla"));
        unidades.add(crearUnidad("Píxel", "px", "Pantalla"));

        // TEMPERATURA
        unidades.add(crearUnidad("Grados Celsius", "°C", "Energía"));
        unidades.add(crearUnidad("Grados Fahrenheit", "°F", "Energía"));
        unidades.add(crearUnidad("Kelvin", "K", "Energía"));

        // TIEMPO
        unidades.add(crearUnidad("Segundo", "s", "Dimensiones"));
        unidades.add(crearUnidad("Minuto", "min", "Dimensiones"));
        unidades.add(crearUnidad("Hora", "h", "Dimensiones"));
        unidades.add(crearUnidad("Día", "d", "Dimensiones"));
        unidades.add(crearUnidad("Mes", "mes", "Dimensiones"));
        unidades.add(crearUnidad("Año", "año", "Dimensiones"));

        // PROCESAMIENTO
        unidades.add(crearUnidad("Núcleos", "cores", "Procesador"));
        unidades.add(crearUnidad("Hilos", "threads", "Procesador"));
        unidades.add(crearUnidad("FLOPS", "FLOPS", "Procesador"));
        unidades.add(crearUnidad("MIPS", "MIPS", "Procesador"));

        // RED / RACK
        unidades.add(crearUnidad("Unidad de rack", "U", "Dimensiones"));
        unidades.add(crearUnidad("Puerto", "port", "Red"));
        unidades.add(crearUnidad("Canal", "channel", "Red"));

        // PORCENTAJE / CANTIDAD
        unidades.add(crearUnidad("Porcentaje", "%", "Dimensiones"));
        unidades.add(crearUnidad("Unidad", "unidad", "Dimensiones"));
        unidades.add(crearUnidad("Pieza", "pza", "Dimensiones"));

        // SIN UNIDAD
        unidades.add(crearUnidad("Sin unidad", "-", "Dimensiones"));
        unidades.add(crearUnidad("No aplica", "N/A", "Dimensiones"));

        unidadRepository.saveAll(unidades);
    }

    private Unidad crearUnidad(String nombre, String simbolo, String categoriaNombre) {
        CategoriaComponente categoria = obtenerCategoriaPorNombre(categoriaNombre);
        return Unidad.builder()
                .nombreUnidad(nombre)
                .simboloUnidad(simbolo)
                .categoriaComponente(categoria)
                .build();
    }

    private CategoriaComponente obtenerCategoriaPorNombre(String nombre) {
        if (nombre == null || nombre.isBlank())
            return null;
        return categoriaComponenteRepository.findByCategoriaComponente(nombre).orElse(null);
    }
}
