package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.common.enums.TipoRecurso;
import pe.edu.unasam.activos.modules.servidores.domain.Recurso;
import pe.edu.unasam.activos.modules.servidores.domain.Servidor;
import pe.edu.unasam.activos.modules.servidores.domain.ServidorRecurso;
import pe.edu.unasam.activos.modules.servidores.repository.RecursoRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRecursoRepository;
import pe.edu.unasam.activos.modules.servidores.repository.ServidorRepository;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(29)
@RequiredArgsConstructor
public class ServidorRecursosDataLoader extends AbstractDataLoader {

    private final ServidorRecursoRepository servidorRecursoRepository;
    private final ServidorRepository servidorRepository;
    private final RecursoRepository recursoRepository;

    @Override
    protected String getLoaderName() {
        return "Recursos de Servidores";
    }

    @Override
    protected boolean shouldLoad() {
        return servidorRecursoRepository.countValid() == 0;
    }

    @Override
    protected void loadData() {
        var invalids = servidorRecursoRepository.findByServidorIsNullOrRecursoIsNull();
        if (!invalids.isEmpty()) {
            servidorRecursoRepository.deleteAll(invalids);
        }

        // Buscar/crear recursos genéricos requeridos
        Recurso cpuCores = getOrCreateRecurso("CPU Cores", TipoRecurso.CPU, "Número de núcleos de CPU");
        Recurso cpuFreq = getOrCreateRecurso("CPU Frequency", TipoRecurso.CPU, "Frecuencia de CPU");
        Recurso cpuModel = getOrCreateRecurso("CPU Model", TipoRecurso.CPU, "Modelo del procesador");
        Recurso ramTotal = getOrCreateRecurso("RAM Total", TipoRecurso.MEMORIA_RAM, "Memoria RAM total");
        Recurso ramType = getOrCreateRecurso("RAM Type", TipoRecurso.MEMORIA_RAM, "Tipo de memoria RAM");
        Recurso storageTotal = getOrCreateRecurso("Storage Total", TipoRecurso.ALMACENAMIENTO,
                "Capacidad total de almacenamiento");
        Recurso storageType = getOrCreateRecurso("Storage Type", TipoRecurso.ALMACENAMIENTO, "Tipo de almacenamiento");
        Recurso networkSpeed = getOrCreateRecurso("Network Speed", TipoRecurso.ANCHO_BANDA, "Velocidad de red");
        Recurso osVersion = getOrCreateRecurso("OS Version", TipoRecurso.SISTEMA_OPERATIVO,
                "Versión del sistema operativo");
        Recurso powerSupply = getOrCreateRecurso("Power Supply", TipoRecurso.ENERGIA, "Fuente de energía");

        // Ya no se registran valores ni unidades; solo asociaciones servidor-recurso

        List<ServidorRecurso> recursos = new ArrayList<>();

        // SRV-WEB-SIGA (Servidor físico web)
        Servidor srvWebSiga = servidorRepository.findByNombreServidor("SRV-WEB-SIGA").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(osVersion).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebSiga).recurso(powerSupply).build());

        // SRV-DB-PRINCIPAL (Base de datos crítica)
        Servidor srvDbPrincipal = servidorRepository.findByNombreServidor("SRV-DB-PRINCIPAL").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(osVersion).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbPrincipal).recurso(powerSupply).build());

        // SRV-DB-ACADEMICO
        Servidor srvDbAcademico = servidorRepository.findByNombreServidor("SRV-DB-ACADEMICO").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDbAcademico).recurso(osVersion).build());

        // SRV-FILE-PRINCIPAL
        Servidor srvFilePrincipal = servidorRepository.findByNombreServidor("SRV-FILE-PRINCIPAL").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvFilePrincipal).recurso(osVersion).build());

        // SRV-VMHOST-01 (Virtualización)
        Servidor srvVmHost01 = servidorRepository.findByNombreServidor("SRV-VMHOST-01").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(osVersion).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost01).recurso(powerSupply).build());

        // SRV-VMHOST-02
        Servidor srvVmHost02 = servidorRepository.findByNombreServidor("SRV-VMHOST-02").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(osVersion).build());
        recursos.add(ServidorRecurso.builder().servidor(srvVmHost02).recurso(powerSupply).build());

        // SRV-DC-PRIMARY (Controlador de Dominio)
        Servidor srvDcPrimary = servidorRepository.findByNombreServidor("SRV-DC-PRIMARY").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvDcPrimary).recurso(osVersion).build());

        // SRV-BACKUP-VEEAM
        Servidor srvBackup = servidorRepository.findByNombreServidor("SRV-BACKUP-VEEAM").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(cpuModel).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(cpuFreq).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(ramType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(networkSpeed).build());
        recursos.add(ServidorRecurso.builder().servidor(srvBackup).recurso(osVersion).build());

        // Servidores virtuales - recursos más modestos
        // SRV-APP-SIAF
        Servidor srvAppSiaf = servidorRepository.findByNombreServidor("SRV-APP-SIAF").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvAppSiaf).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvAppSiaf).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvAppSiaf).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvAppSiaf).recurso(storageType).build());
        recursos.add(ServidorRecurso.builder().servidor(srvAppSiaf).recurso(osVersion).build());

        // SRV-WEB-PORTAL
        Servidor srvWebPortal = servidorRepository.findByNombreServidor("SRV-WEB-PORTAL").orElseThrow();
        recursos.add(ServidorRecurso.builder().servidor(srvWebPortal).recurso(cpuCores).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebPortal).recurso(ramTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebPortal).recurso(storageTotal).build());
        recursos.add(ServidorRecurso.builder().servidor(srvWebPortal).recurso(osVersion).build());

        servidorRecursoRepository.saveAll(recursos);
    }

    private Recurso getOrCreateRecurso(String nombre, TipoRecurso tipo, String descripcion) {
        return recursoRepository.findByNombreRecurso(nombre).orElseGet(() -> recursoRepository.save(Recurso.builder()
                .nombreRecurso(nombre)
                .descripcionRecurso(descripcion)
                .tipoRecurso(tipo)
                .build()));
    }
}
