package pe.edu.unasam.activos.initialization.loaders;

import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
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

@Component
@Order(28)
@RequiredArgsConstructor
public class ApiAplicativosDataLoader extends AbstractDataLoader {

    private final ApiAplicativoRepository apiAplicativoRepository;
    private final AplicativoRepository aplicativoRepository;
    private final ApiRepository apiRepository;

    private Aplicativo app(String nombre) {
        return aplicativoRepository.findByNombreAplicativo(nombre)
                .orElseThrow(() -> new IllegalStateException("Aplicativo no encontrado: " + nombre));
    }

    private Api api(String nombre) {
        return apiRepository.findByNombreApi(nombre)
                .orElseThrow(() -> new IllegalStateException("API no encontrada: " + nombre));
    }

    @Override
    protected String getLoaderName() {
        return "Relaciones API-Aplicativo";
    }

    @Override
    protected boolean shouldLoad() {
        return apiAplicativoRepository.count() == 0;
    }

    @Override
    protected void loadData() {
        // Buscar aplicativos
        Aplicativo sigaUnasam = app("SIGA UNASAM");
        Aplicativo aulaVirtual = app("Aula Virtual UNASAM");
        Aplicativo biblioteca = app("Sistema de Biblioteca");
        Aplicativo admision = app("Portal de Admisión");
        Aplicativo siaf = app("SIAF Universidad");
        Aplicativo rrhh = app("Sistema de Recursos Humanos");
        Aplicativo tramite = app("Sistema de Trámite Documentario");
        Aplicativo logistica = app("Sistema de Logística");
        Aplicativo mesaPartes = app("Sistema de Mesa de Partes");

        // Buscar APIs
        Api authApi = api("API Autenticación UNASAM");
        Api jwtApi = api("API JWT Token Service");
        Api reniecApi = api("API RENIEC Consulta DNI");
        Api sunatApi = api("API SUNAT RUC");
        Api sigaRestApi = api("API SIGA REST");
        Api moodleApi = api("API Aula Virtual Moodle");
        Api bibliotecaApi = api("API Biblioteca Digital");
        Api admisionApi = api("API Admisión");
        Api siafApi = api("API SIAF Finanzas");
        Api rrhhApi = api("API Recursos Humanos");
        Api tramiteApi = api("API Trámite Documentario");
        Api logisticaApi = api("API Logística");
        Api mesaPartesApi = api("API Mesa de Partes Virtual");
        Api niubizApi = api("API Niubiz Pasarela");
        Api pagoEfectivoApi = api("API PagoEfectivo");
        Api sendgridApi = api("API SendGrid Email");
        Api twilioApi = api("API Twilio SMS");
        Api whatsappApi = api("API WhatsApp Business");
        Api googleDriveApi = api("API Google Drive");
        Api jasperApi = api("API JasperReports Server");
        Api recaptchaApi = api("API reCAPTCHA v3");

        List<ApiAplicativo> relaciones = new ArrayList<>();

        // SIGA UNASAM usa múltiples APIs
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(jwtApi)
                .uso(UsoApi.SESIONES)
                .versionIntegracion("2.1.3") 
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(reniecApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("2.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(sigaRestApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("2.3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(sendgridApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(sigaUnasam)
                .api(jasperApi)
                .uso(UsoApi.REPORTES)
                .versionIntegracion("8.2")
                .build());

        // Aula Virtual usa
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(aulaVirtual)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(aulaVirtual)
                .api(moodleApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("4.1")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(aulaVirtual)
                .api(sigaRestApi)
                .uso(UsoApi.INTEGRACION)
                .versionIntegracion("2.3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(aulaVirtual)
                .api(googleDriveApi)
                .uso(UsoApi.ALMACENAMIENTO)
                .versionIntegracion("3.0")
                .build());

        // Sistema de Biblioteca
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(biblioteca)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(biblioteca)
                .api(bibliotecaApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("1.4.2")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(biblioteca)
                .api(sigaRestApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("2.3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(biblioteca)
                .api(sendgridApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("3.0")
                .build());

        // Portal de Admisión
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(jwtApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("2.1.3")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(admisionApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("1.9.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(reniecApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("2.0")
                
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(niubizApi)
                .uso(UsoApi.PAGOS)
                .versionIntegracion("1.3")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(pagoEfectivoApi)
                .uso(UsoApi.PAGOS)
                .versionIntegracion("1.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(recaptchaApi)
                .uso(UsoApi.SEGURIDAD)
                .versionIntegracion("3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(sendgridApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(admision)
                .api(twilioApi)
                .uso(UsoApi.SMS)
                .versionIntegracion("2010-04-01")
                .build());

        // SIAF Universidad
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(siaf)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(siaf)
                .api(siafApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("3.2.1")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(siaf)
                .api(sunatApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("1.8")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(siaf)
                .api(jasperApi)
                .uso(UsoApi.REPORTES)
                .versionIntegracion("8.2")
                .build());

        // Recursos Humanos
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(rrhh)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(rrhh)
                .api(rrhhApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("2.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(rrhh)
                .api(reniecApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("2.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(rrhh)
                .api(sendgridApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("3.0")
                .build());

        // Trámite Documentario
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(tramite)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(tramite)
                .api(tramiteApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("1.7.3")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(tramite)
                .api(googleDriveApi)
                .uso(UsoApi.ALMACENAMIENTO)
                .versionIntegracion("3.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(tramite)
                .api(whatsappApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("18.0")
                .build());

        // Sistema de Logística
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(logistica)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(logistica)
                .api(logisticaApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("2.8.1")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(logistica)
                .api(sunatApi)
                .uso(UsoApi.VALIDACION)
                .versionIntegracion("1.8")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(logistica)
                .api(jasperApi)
                .uso(UsoApi.REPORTES)
                .versionIntegracion("8.2")
                .build());

        // Mesa de Partes
        relaciones.add(ApiAplicativo.builder()
                .aplicativo(mesaPartes)
                .api(authApi)
                .uso(UsoApi.AUTENTICACION)
                .versionIntegracion("1.5.0")
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(mesaPartes)
                .api(mesaPartesApi)
                .uso(UsoApi.PRINCIPAL)
                .versionIntegracion("2.0.5")  
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(mesaPartes)
                .api(tramiteApi)
                .uso(UsoApi.INTEGRACION)
                .versionIntegracion("1.7.3") 
                .build());

        relaciones.add(ApiAplicativo.builder()
                .aplicativo(mesaPartes)
                .api(sendgridApi)
                .uso(UsoApi.NOTIFICACIONES)
                .versionIntegracion("3.0")
                .build());

        apiAplicativoRepository.saveAll(relaciones);
    }
}
