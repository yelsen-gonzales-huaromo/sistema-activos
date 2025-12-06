package pe.edu.unasam.activos.initialization.loaders;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import pe.edu.unasam.activos.common.enums.EstadoPersona;
import pe.edu.unasam.activos.common.enums.EstadoTecnico;
import pe.edu.unasam.activos.common.enums.Genero;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.personas.domain.Persona;
import pe.edu.unasam.activos.modules.personas.domain.Tecnico;
import pe.edu.unasam.activos.modules.personas.domain.EspecialidadTecnico;
import pe.edu.unasam.activos.modules.personas.repository.PersonaRepository;
import pe.edu.unasam.activos.modules.personas.repository.TecnicoRepository;
import pe.edu.unasam.activos.modules.personas.repository.EspecialidadTecnicoRepository;

import java.util.Arrays;
import java.util.List;

@Component
@Order(35)
@RequiredArgsConstructor
public class TecnicosDataLoader extends AbstractDataLoader {

    private final PersonaRepository personaRepository;
    private final TecnicoRepository tecnicoRepository;
    private final EspecialidadTecnicoRepository especialidadRepository;

    @Override
    protected String getLoaderName() {
        return "Técnicos";
    }

    @Override
    protected boolean shouldLoad() {
        return tecnicoRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        List<EspecialidadTecnico> especialidades = especialidadRepository.findAll();

        // Crear personas técnicas
        Persona[] personas = {
            Persona.builder()
                .dni("43218765")
                .apellidos("Ramírez Torres")
                .nombres("Carlos Alberto")
                .email("cramirez@unasam.edu.pe")
                .telefono("943567812")
                .direccion("Jr. San Martín 345, Huaraz")
                .genero(Genero.MASCULINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("41567890")
                .apellidos("Flores Mendoza")
                .nombres("Ana María")
                .email("aflores@unasam.edu.pe")
                .telefono("987654321")
                .direccion("Av. Luzuriaga 678, Huaraz")
                .genero(Genero.FEMENINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("42876543")
                .apellidos("Gonzales Prado")
                .nombres("Miguel Ángel")
                .email("mgonzales@unasam.edu.pe")
                .telefono("956781234")
                .direccion("Jr. Sucre 234, Huaraz")
                .genero(Genero.MASCULINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("40123456")
                .apellidos("Vega Salazar")
                .nombres("Patricia Elena")
                .email("pvega@unasam.edu.pe")
                .telefono("921345678")
                .direccion("Av. Confraternidad 567, Huaraz")
                .genero(Genero.FEMENINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("43987654")
                .apellidos("Rojas Campos")
                .nombres("Luis Fernando")
                .email("lrojas@unasam.edu.pe")
                .telefono("965432187")
                .direccion("Jr. Bolívar 890, Huaraz")
                .genero(Genero.MASCULINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("41234567")
                .apellidos("Huerta Villanueva")
                .nombres("Rosa Beatriz")
                .email("rhuerta@unasam.edu.pe")
                .telefono("932156789")
                .direccion("Av. Raymondi 123, Huaraz")
                .genero(Genero.FEMENINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("42345678")
                .apellidos("Morales Santos")
                .nombres("Jorge Daniel")
                .email("jmorales@unasam.edu.pe")
                .telefono("954321876")
                .direccion("Jr. 28 de Julio 456, Huaraz")
                .genero(Genero.MASCULINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build(),
                
            Persona.builder()
                .dni("40876543")
                .apellidos("Castillo Ramos")
                .nombres("Sandra Milagros")
                .email("scastillo@unasam.edu.pe")
                .telefono("976543218")
                .direccion("Av. Centenario 789, Huaraz")
                .genero(Genero.FEMENINO)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build()
        };

        // Guardar personas
        List<Persona> personasGuardadas = personaRepository.saveAll(Arrays.asList(personas));

        // Crear técnicos asociados a las personas
        // Distribuir especialidades de manera realista
        Tecnico[] tecnicos = {
            Tecnico.builder()
                .persona(personasGuardadas.get(0))
                .especialidadTecnico(especialidades.get(0)) // Soporte de Hardware
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(1))
                .especialidadTecnico(especialidades.get(1)) // Soporte de Software
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(2))
                .especialidadTecnico(especialidades.get(3)) // Redes y Telecomunicaciones
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(3))
                .especialidadTecnico(especialidades.get(2)) // Seguridad Informática
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(4))
                .especialidadTecnico(especialidades.get(4)) // Administración de Servidores
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(5))
                .especialidadTecnico(especialidades.get(0)) // Soporte de Hardware
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(6))
                .especialidadTecnico(especialidades.get(1)) // Soporte de Software
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build(),
                
            Tecnico.builder()
                .persona(personasGuardadas.get(7))
                .especialidadTecnico(especialidades.get(3)) // Redes y Telecomunicaciones
                .estadoTecnico(EstadoTecnico.ACTIVO)
                .build()
        };

        tecnicoRepository.saveAll(Arrays.asList(tecnicos));
    }
}
