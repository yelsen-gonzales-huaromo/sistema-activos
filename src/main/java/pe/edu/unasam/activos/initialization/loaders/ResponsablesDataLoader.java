package pe.edu.unasam.activos.initialization.loaders;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;
import pe.edu.unasam.activos.common.enums.EstadoPersona;
import pe.edu.unasam.activos.common.enums.EstadoResponsable;
import pe.edu.unasam.activos.common.enums.Genero;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.personas.domain.Persona;
import pe.edu.unasam.activos.modules.personas.domain.Responsable;
import pe.edu.unasam.activos.modules.personas.domain.Cargo;
import pe.edu.unasam.activos.modules.personas.repository.PersonaRepository;
import pe.edu.unasam.activos.modules.personas.repository.ResponsableRepository;
import pe.edu.unasam.activos.modules.personas.repository.CargoRepository;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.ubicaciones.repository.OficinaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Order(36)
@RequiredArgsConstructor
public class ResponsablesDataLoader extends AbstractDataLoader {

    private final PersonaRepository personaRepository;
    private final ResponsableRepository responsableRepository;
    private final CargoRepository cargoRepository;
    private final OficinaRepository oficinaRepository;

    @Override
    protected String getLoaderName() {
        return "Responsables";
    }

    @Override
    protected boolean shouldLoad() {
        return responsableRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        // Obtener cargos y oficinas
        Map<String, Cargo> cargos = cargoRepository.findAll().stream()
                .collect(Collectors.toMap(Cargo::getNombreCargo, Function.identity()));
        
        List<Oficina> oficinas = oficinaRepository.findAll();

        // Crear mapa de oficinas por nombre para búsqueda fácil
        Map<String, Oficina> oficinasMap = oficinas.stream()
                .collect(Collectors.toMap(Oficina::getNombreOficina, Function.identity()));

        List<Persona> personas = new ArrayList<>();
        List<Responsable> responsables = new ArrayList<>();

        // ==================== AUTORIDADES PRINCIPALES ====================
        
        // RECTOR (Real: Dr. Carlos Reyes Pareja)
        Persona rector = crearPersona(
                "16789012", "Reyes Pareja", "Carlos",
                "rector@unasam.edu.pe", "943123456",
                "Av. Centenario 200, Huaraz", Genero.MASCULINO
        );
        personas.add(rector);

        // VICERRECTOR ACADÉMICO (Real: Dr. Marco Silva Lindo)
        Persona vicerrectorAcad = crearPersona(
                "16234567", "Silva Lindo", "Marco",
                "viceacademico@unasam.edu.pe", "987654321",
                "Jr. San Martín 234, Huaraz", Genero.MASCULINO
        );
        personas.add(vicerrectorAcad);

        // VICERRECTORA DE INVESTIGACIÓN (Real: Dra. Teresa Valencia Vera)
        Persona vicerrectorInv = crearPersona(
                "16876543", "Valencia Vera", "Teresa",
                "viceinvestigacion@unasam.edu.pe", "965432187",
                "Av. Luzuriaga 890, Huaraz", Genero.FEMENINO
        );
        personas.add(vicerrectorInv);

        // SECRETARIO GENERAL (Realista: Abg. Patricia Elena Aguirre Fernández)
        Persona secretarioGen = crearPersona(
                "17123456", "Aguirre Fernández", "Patricia Elena",
                "secretaria.general@unasam.edu.pe", "921345678",
                "Jr. Bolívar 567, Huaraz", Genero.FEMENINO
        );
        personas.add(secretarioGen);

        // ==================== DECANOS DE FACULTADES ====================
        
        // Decano de Ciencias (Realista: Dr. Pedro Valladares Jara)
        Persona decanoCiencias = crearPersona(
                "17567890", "Valladares Jara", "Pedro",
                "decanaturafc@unasam.edu.pe", "954321876",
                "Jr. Sucre 345, Huaraz", Genero.MASCULINO
        );
        personas.add(decanoCiencias);

        // Decano de Ingeniería Civil (Realista: Dr. Reynaldo Reyes Roque)
        Persona decanoIngCivil = crearPersona(
                "17890123", "Reyes Roque", "Reynaldo",
                "decano.civil@unasam.edu.pe", "976543218",
                "Av. Centenario 678, Huaraz", Genero.MASCULINO
        );
        personas.add(decanoIngCivil);

        // Decano de Derecho (Realista: Dr. José Luis Robles)
        Persona decanoDerecho = crearPersona(
                "18123456", "Robles", "José Luis",
                "decano.derecho@unasam.edu.pe", "932156789",
                "Jr. 28 de Julio 234, Huaraz", Genero.MASCULINO
        );
        personas.add(decanoDerecho);

        // Decano de Administración y Turismo (Realista: Dra. Eva Zarzosa)
        Persona decanoAdmon = crearPersona(
                "18456789", "Zarzosa", "Eva",
                "decano.admon@unasam.edu.pe", "945678912",
                "Av. Raymondi 456, Huaraz", Genero.FEMENINO
        );
        personas.add(decanoAdmon);

        // Decano de Ciencias Médicas (Realista: Dr. Luis Alberto Huaman)
        Persona decanoMedicina = crearPersona(
                "18789012", "Huaman", "Luis Alberto",
                "decano.medicina@unasam.edu.pe", "956789123",
                "Jr. Confraternidad 789, Huaraz", Genero.MASCULINO
        );
        personas.add(decanoMedicina);

        // Decano de Ciencias del Ambiente (Real: Dr. Fernando Heraclio Castillo Picón)
        Persona decanoAmbiente = crearPersona(
                "32043297", "Castillo Picón", "Fernando Heraclio",
                "decanaturafcam@unasam.edu.pe", "943123789",
                "Av. Centenario 100, Huaraz", Genero.MASCULINO
        );
        personas.add(decanoAmbiente);

        // ==================== DIRECTORES Y JEFES DE OFICINA ====================

        // Jefe de OGTISE (Real: Ing. Francisco Jesus Carranza Vega)
        Persona jefeOGTISE = crearPersona(
                "19123456", "Carranza Vega", "Francisco Jesus",
                "jefe.ogtise@unasam.edu.pe", "987123456",
                "Av. Centenario 890, Huaraz", Genero.MASCULINO
        );
        personas.add(jefeOGTISE);

        // Jefe de Admisión (Real: Dr. Walter Alejandro Varela Rojas)
        Persona jefeAdmision = crearPersona(
                "19456789", "Varela Rojas", "Walter Alejandro",
                "jefe.admision@unasam.edu.pe", "943567812",
                "Jr. San Martín 123, Huaraz", Genero.MASCULINO
        );
        personas.add(jefeAdmision);

        // Jefe de Soporte Técnico
        Persona jefeSoporte = crearPersona(
                "19789012", "Gonzales Prado", "Luis Fernando",
                "jefe.soporte@unasam.edu.pe", "965432187",
                "Av. Luzuriaga 345, Huaraz", Genero.MASCULINO
        );
        personas.add(jefeSoporte);

        // Director de Planificación y Presupuesto
        Persona directorPlan = crearPersona(
                "20123456", "Vega Salazar", "Rosa Elena",
                "director.planificacion@unasam.edu.pe", "921345678",
                "Jr. Bolívar 567, Huaraz", Genero.FEMENINO
        );
        personas.add(directorPlan);

        // Director de Recursos Humanos
        Persona directorRRHH = crearPersona(
                "20456789", "Rojas Campos", "Miguel Antonio",
                "director.rrhh@unasam.edu.pe", "976543218",
                "Av. Raymondi 890, Huaraz", Genero.MASCULINO
        );
        personas.add(directorRRHH);

        // Director de Abastecimiento
        Persona directorAbast = crearPersona(
                "20789012", "Huerta Villanueva", "Carmen Isabel",
                "director.abastecimiento@unasam.edu.pe", "954321876",
                "Jr. Sucre 234, Huaraz", Genero.FEMENINO
        );
        personas.add(directorAbast);

        // Jefe de Patrimonio
        Persona jefePatrimonio = crearPersona(
                "21123456", "Castillo Ramos", "Daniel Alberto",
                "jefe.patrimonio@unasam.edu.pe", "932156789",
                "Av. Centenario 456, Huaraz", Genero.MASCULINO
        );
        personas.add(jefePatrimonio);

        // Director General de Administración
        Persona directorGenAdmin = crearPersona(
                "21456789", "Morales Santos", "Patricia Milagros",
                "director.administracion@unasam.edu.pe", "945678912",
                "Jr. 28 de Julio 678, Huaraz", Genero.FEMENINO
        );
        personas.add(directorGenAdmin);

        // ==================== ASISTENTES ADMINISTRATIVOS ====================

        // Asistentes para oficinas principales
        Persona asistenteRectorado = crearPersona(
                "22123456", "Pérez López", "María Elena",
                "asistente.rectorado@unasam.edu.pe", "987654321",
                "Jr. San Martín 789, Huaraz", Genero.FEMENINO
        );
        personas.add(asistenteRectorado);

        Persona asistenteSistemas = crearPersona(
                "22456789", "Sánchez Torres", "Roberto Carlos",
                "asistente.sistemas@unasam.edu.pe", "943567812",
                "Av. Luzuriaga 123, Huaraz", Genero.MASCULINO
        );
        personas.add(asistenteSistemas);

        Persona asistentePatrimonio = crearPersona(
                "22789012", "García Ramírez", "Julia Rosa",
                "asistente.patrimonio@unasam.edu.pe", "965432187",
                "Jr. Bolívar 345, Huaraz", Genero.FEMENINO
        );
        personas.add(asistentePatrimonio);

        // Guardar todas las personas
        List<Persona> personasGuardadas = personaRepository.saveAll(personas);

        // ==================== ASIGNAR RESPONSABLES ====================

        // Fechas variadas para mayor realismo
        LocalDate fechaInicioRectorado = LocalDate.of(2021, 8, 4); // Fecha real aproximada
        LocalDate fechaInicioDecanoCiencias = LocalDate.of(2023, 6, 6);
        LocalDate fechaInicioDecanoAmbiente = LocalDate.of(2023, 5, 12);
        LocalDate fechaInicio2023 = LocalDate.of(2023, 5, 15);
        LocalDate fechaInicio2024 = LocalDate.of(2024, 1, 10);
        LocalDate fechaInicio2025 = LocalDate.of(2025, 3, 20);

        // Autoridades principales
        if (oficinasMap.containsKey("Oficina de Rectorado")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(0), // rector
                    cargos.get("Rector"),
                    oficinasMap.get("Oficina de Rectorado"),
                    fechaInicioRectorado, true
            ));
        }

        if (oficinasMap.containsKey("Vicerrectorado Académico")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(1), // vicerrectorAcad
                    cargos.get("Vicerrector Académico"),
                    oficinasMap.get("Vicerrectorado Académico"),
                    fechaInicioRectorado, true
            ));
        }

        if (oficinasMap.containsKey("Vicerrectorado de Investigación")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(2), // vicerrectorInv
                    cargos.get("Vicerrector de Investigación"),
                    oficinasMap.get("Vicerrectorado de Investigación"),
                    fechaInicioRectorado, true
            ));
        }

        if (oficinasMap.containsKey("Secretaría General")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(3), // secretarioGen
                    cargos.get("Secretario General"),
                    oficinasMap.get("Secretaría General"),
                    fechaInicio2023, true
            ));
        }

        // Decanos
        if (oficinasMap.containsKey("Decanato de Ciencias")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(4),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Ciencias"),
                    fechaInicioDecanoCiencias, true
            ));
        }

        if (oficinasMap.containsKey("Decanato de Ingeniería Civil")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(5),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Ingeniería Civil"),
                    fechaInicio2023, true
            ));
        }

        if (oficinasMap.containsKey("Decanato de Derecho y Ciencias Políticas")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(6),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Derecho y Ciencias Políticas"),
                    fechaInicio2023.plusMonths(2), true
            ));
        }

        if (oficinasMap.containsKey("Decanato de Administración y Turismo")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(7),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Administración y Turismo"),
                    fechaInicio2024.minusMonths(2), true
            ));
        }

        if (oficinasMap.containsKey("Decanato de Ciencias Médicas")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(8),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Ciencias Médicas"),
                    fechaInicio2024, true
            ));
        }
        
        if (oficinasMap.containsKey("Decanato de Ciencias del Ambiente")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(9),
                    cargos.get("Decano"),
                    oficinasMap.get("Decanato de Ciencias del Ambiente"),
                    fechaInicioDecanoAmbiente, true
            ));
        }

        // Jefes de oficina
        if (oficinasMap.containsKey("Oficina General de Tecnologías de la Información, Sistemas y Estadística")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(10),
                    cargos.get("Jefe de Oficina"),
                    oficinasMap.get("Oficina General de Tecnologías de la Información, Sistemas y Estadística"),
                    fechaInicio2023.plusMonths(6), true
            ));
        }

        if (oficinasMap.containsKey("Oficina General de Admisión")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(11),
                    cargos.get("Jefe de Oficina"),
                    oficinasMap.get("Oficina General de Admisión"),
                    fechaInicio2024.plusMonths(1), true
            ));
        }

        if (oficinasMap.containsKey("Unidad de Soporte Técnico, Equipamiento y Comunicaciones")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(12),
                    cargos.get("Jefe de Oficina"),
                    oficinasMap.get("Unidad de Soporte Técnico, Equipamiento y Comunicaciones"),
                    fechaInicio2024.plusMonths(3), true
            ));
        }

        // Directores
        if (oficinasMap.containsKey("Oficina General de Planificación y Presupuesto")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(13),
                    cargos.get("Director de Departamento"),
                    oficinasMap.get("Oficina General de Planificación y Presupuesto"),
                    fechaInicio2023.plusMonths(8), true
            ));
        }

        if (oficinasMap.containsKey("Dirección de Recursos Humanos")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(14),
                    cargos.get("Director de Departamento"),
                    oficinasMap.get("Dirección de Recursos Humanos"),
                    fechaInicio2023.plusMonths(1), true
            ));
        }

        if (oficinasMap.containsKey("Dirección de Abastecimiento y Servicios Auxiliares")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(15),
                    cargos.get("Director de Departamento"),
                    oficinasMap.get("Dirección de Abastecimiento y Servicios Auxiliares"),
                    fechaInicio2024.plusMonths(2), true
            ));
        }

        if (oficinasMap.containsKey("Unidad de Patrimonio")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(16),
                    cargos.get("Jefe de Oficina"),
                    oficinasMap.get("Unidad de Patrimonio"),
                    fechaInicio2024.plusMonths(4), true
            ));
        }

        if (oficinasMap.containsKey("Dirección General de Administración")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(17),
                    cargos.get("Director de Departamento"),
                    oficinasMap.get("Dirección General de Administración"),
                    fechaInicio2023.plusMonths(3), true
            ));
        }

        // Asistentes administrativos
        if (oficinasMap.containsKey("Oficina de Rectorado")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(18),
                    cargos.get("Asistente Administrativo"),
                    oficinasMap.get("Oficina de Rectorado"),
                    fechaInicio2025, false
            ));
        }

        if (oficinasMap.containsKey("Unidad de Sistemas y Desarrollo de Software")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(19),
                    cargos.get("Asistente Administrativo"),
                    oficinasMap.get("Unidad de Sistemas y Desarrollo de Software"),
                    fechaInicio2025.plusMonths(1), false
            ));
        }

        if (oficinasMap.containsKey("Unidad de Patrimonio")) {
            responsables.add(crearResponsable(
                    personasGuardadas.get(20),
                    cargos.get("Asistente Administrativo"),
                    oficinasMap.get("Unidad de Patrimonio"),
                    fechaInicio2025.plusMonths(2), false
            ));
        }

        responsableRepository.saveAll(responsables);
    }

    private Persona crearPersona(String dni, String apellidos, String nombres, 
                                  String email, String telefono, String direccion, 
                                  Genero genero) {
        return Persona.builder()
                .dni(dni)
                .apellidos(apellidos)
                .nombres(nombres)
                .email(email)
                .telefono(telefono)
                .direccion(direccion)
                .genero(genero)
                .estadoPersona(EstadoPersona.ACTIVO)
                .build();
    }

    private Responsable crearResponsable(Persona persona, Cargo cargo, Oficina oficina,
                                         LocalDate fechaAsignacion, boolean esPrincipal) {
        return Responsable.builder()
                .persona(persona)
                .cargo(cargo)
                .oficina(oficina)
                .fechaAsignacion(fechaAsignacion)
                .estadoResponsable(EstadoResponsable.ACTIVO)
                .build();
    }
}
