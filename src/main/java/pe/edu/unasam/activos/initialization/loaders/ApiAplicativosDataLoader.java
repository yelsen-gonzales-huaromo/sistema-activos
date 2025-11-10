package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.UsoApi;
import pe.edu.unasam.activos.initialization.AbstractDataLoader;
import pe.edu.unasam.activos.modules.apis.domain.Api;
import pe.edu.unasam.activos.modules.apis.repository.ApiRepository;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.repository.ApiAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
@Order(31)
@RequiredArgsConstructor
@Slf4j
public class ApiAplicativosDataLoader extends AbstractDataLoader {

    private final ApiAplicativoRepository apiAplicativoRepository;
    private final AplicativoRepository aplicativoRepository;
    private final ApiRepository apiRepository;

    private Optional<Aplicativo> app(String nombre) {
        return aplicativoRepository.findByNombreAplicativo(nombre);
    }

    private Optional<Api> api(String nombre) {
        return apiRepository.findByNombreApi(nombre);
    }

    @Override
    protected String getLoaderName() {
        return "Relaciones API-Aplicativo";
    }

    @Override
    protected boolean shouldLoad() {
        if (apiAplicativoRepository.count() > 0) {
            return false;
        }
        long appCount = aplicativoRepository.count();
        long apiCount = apiRepository.count();
        return appCount > 0 && apiCount > 0;
    }

    @Override
    @Transactional
    protected void loadData() {
        List<ApiAplicativo> relaciones = new ArrayList<>();

        // SIGA UNASAM
        addRel(relaciones, "SIGA UNASAM", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "SIGA UNASAM", "API JWT Token Service", UsoApi.SESIONES, "2.1.3");
        addRel(relaciones, "SIGA UNASAM", "API RENIEC Consulta DNI", UsoApi.VALIDACION, "2.0");
        addRel(relaciones, "SIGA UNASAM", "API SIGA REST", UsoApi.PRINCIPAL, "2.3.0");
        addRel(relaciones, "SIGA UNASAM", "API SendGrid Email", UsoApi.NOTIFICACIONES, "3.0");
        addRel(relaciones, "SIGA UNASAM", "API JasperReports Server", UsoApi.REPORTES, "8.2");

        // Aula Virtual UNASAM
        addRel(relaciones, "Aula Virtual UNASAM", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Aula Virtual UNASAM", "API Aula Virtual Moodle", UsoApi.PRINCIPAL, "4.1");
        addRel(relaciones, "Aula Virtual UNASAM", "API SIGA REST", UsoApi.INTEGRACION, "2.3.0");
        addRel(relaciones, "Aula Virtual UNASAM", "API Google Drive", UsoApi.ALMACENAMIENTO, "3.0");

        // Sistema de Biblioteca
        addRel(relaciones, "Sistema de Biblioteca", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Sistema de Biblioteca", "API Biblioteca Digital", UsoApi.PRINCIPAL, "1.4.2");
        addRel(relaciones, "Sistema de Biblioteca", "API SIGA REST", UsoApi.VALIDACION, "2.3.0");
        addRel(relaciones, "Sistema de Biblioteca", "API SendGrid Email", UsoApi.NOTIFICACIONES, "3.0");

        // Portal de Admisión
        addRel(relaciones, "Portal de Admisión", "API JWT Token Service", UsoApi.AUTENTICACION, "2.1.3");
        addRel(relaciones, "Portal de Admisión", "API Admisión", UsoApi.PRINCIPAL, "1.9.0");
        addRel(relaciones, "Portal de Admisión", "API RENIEC Consulta DNI", UsoApi.VALIDACION, "2.0");
        addRel(relaciones, "Portal de Admisión", "API Niubiz Pasarela", UsoApi.PAGOS, "1.3");
        addRel(relaciones, "Portal de Admisión", "API PagoEfectivo", UsoApi.PAGOS, "1.0");
        addRel(relaciones, "Portal de Admisión", "API reCAPTCHA v3", UsoApi.SEGURIDAD, "3.0");
        addRel(relaciones, "Portal de Admisión", "API SendGrid Email", UsoApi.NOTIFICACIONES, "3.0");
        addRel(relaciones, "Portal de Admisión", "API Twilio SMS", UsoApi.SMS, "2010-04-01");

        // SIAF Universidad
        addRel(relaciones, "SIAF Universidad", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "SIAF Universidad", "API SIAF Finanzas", UsoApi.PRINCIPAL, "3.2.1");
        addRel(relaciones, "SIAF Universidad", "API SUNAT RUC", UsoApi.VALIDACION, "1.8");
        addRel(relaciones, "SIAF Universidad", "API JasperReports Server", UsoApi.REPORTES, "8.2");

        // Recursos Humanos
        addRel(relaciones, "Sistema de Recursos Humanos", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Sistema de Recursos Humanos", "API Recursos Humanos", UsoApi.PRINCIPAL, "2.5.0");
        addRel(relaciones, "Sistema de Recursos Humanos", "API RENIEC Consulta DNI", UsoApi.VALIDACION, "2.0");
        addRel(relaciones, "Sistema de Recursos Humanos", "API SendGrid Email", UsoApi.NOTIFICACIONES, "3.0");

        // Trámite Documentario
        addRel(relaciones, "Sistema de Trámite Documentario", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Sistema de Trámite Documentario", "API Trámite Documentario", UsoApi.PRINCIPAL, "1.7.3");
        addRel(relaciones, "Sistema de Trámite Documentario", "API Google Drive", UsoApi.ALMACENAMIENTO, "3.0");
        addRel(relaciones, "Sistema de Trámite Documentario", "API WhatsApp Business", UsoApi.NOTIFICACIONES, "18.0");

        // Sistema de Logística
        addRel(relaciones, "Sistema de Logística", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Sistema de Logística", "API Logística", UsoApi.PRINCIPAL, "2.8.1");
        addRel(relaciones, "Sistema de Logística", "API SUNAT RUC", UsoApi.VALIDACION, "1.8");
        addRel(relaciones, "Sistema de Logística", "API JasperReports Server", UsoApi.REPORTES, "8.2");

        // Mesa de Partes
        addRel(relaciones, "Sistema de Mesa de Partes", "API Autenticación UNASAM", UsoApi.AUTENTICACION, "1.5.0");
        addRel(relaciones, "Sistema de Mesa de Partes", "API Mesa de Partes Virtual", UsoApi.PRINCIPAL, "2.0.5");
        addRel(relaciones, "Sistema de Mesa de Partes", "API Trámite Documentario", UsoApi.INTEGRACION, "1.7.3");
        addRel(relaciones, "Sistema de Mesa de Partes", "API SendGrid Email", UsoApi.NOTIFICACIONES, "3.0");

        if (relaciones.isEmpty()) {
            log.warn("No se crearon relaciones API-Aplicativo: faltan nombres o repos vacíos.");
            return;
        }

        apiAplicativoRepository.saveAll(relaciones);
    }

    private void addRel(List<ApiAplicativo> relaciones,
                        String nombreApp,
                        String nombreApi,
                        UsoApi uso,
                        String version) {
        Optional<Aplicativo> appOpt = app(nombreApp);
        Optional<Api> apiOpt = api(nombreApi);
        if (appOpt.isPresent() && apiOpt.isPresent()) {
            relaciones.add(ApiAplicativo.builder()
                    .aplicativo(appOpt.get())
                    .api(apiOpt.get())
                    .uso(uso)
                    .versionIntegracion(version)
                    .build());
        } else {
            log.warn("Omitiendo relación: app='{}' presente={} api='{}' presente={}",
                    nombreApp, appOpt.isPresent(), nombreApi, apiOpt.isPresent());
        }
    }
}
