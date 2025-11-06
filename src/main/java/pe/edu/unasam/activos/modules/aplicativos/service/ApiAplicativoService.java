package pe.edu.unasam.activos.modules.aplicativos.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unasam.activos.common.enums.UsoApi;
import pe.edu.unasam.activos.modules.aplicativos.domain.ApiAplicativo;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.aplicativos.dto.ApiAplicativoDTO;
import pe.edu.unasam.activos.modules.aplicativos.repository.ApiAplicativoRepository;
import pe.edu.unasam.activos.modules.aplicativos.repository.AplicativoRepository;
import pe.edu.unasam.activos.modules.apis.domain.Api;
import pe.edu.unasam.activos.modules.apis.repository.ApiRepository;

import java.util.List;
import java.util.Set;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApiAplicativoService {

        private final ApiAplicativoRepository apiAplicativoRepository;
        private final AplicativoRepository aplicativoRepository;
        private final ApiRepository apiRepository;

        @Transactional(readOnly = true)
        public List<ApiAplicativoDTO.Response> listarPorAplicativo(Integer idAplicativo) {
                return apiAplicativoRepository.findByAplicativo_IdAplicativo(idAplicativo)
                                .stream().map(this::toDto).collect(Collectors.toList());
        }

        @Transactional
        public void attach(ApiAplicativoDTO.Request request) {
                Aplicativo app = aplicativoRepository.findById(request.getIdAplicativo())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Aplicativo no encontrado: " + request.getIdAplicativo()));
                Api api = apiRepository.findById(request.getIdApi())
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "API no encontrada: " + request.getIdApi()));
                ApiAplicativo rel = ApiAplicativo.builder()
                                .aplicativo(app)
                                .api(api)
                                .uso(Optional.ofNullable(request.getUso()).orElse(UsoApi.INTEGRACION))
                                .versionIntegracion(request.getVersionIntegracion())
                                .build();
                apiAplicativoRepository.save(rel);
        }

        @Transactional
        public void sincronizarPorIds(Aplicativo app, List<Integer> apiIds) {
                List<ApiAplicativo> existentes = apiAplicativoRepository
                                .findByAplicativo_IdAplicativo(app.getIdAplicativo());
                Set<Integer> actuales = existentes.stream()
                                .map(rel -> rel.getApi() != null ? rel.getApi().getIdApi() : null)
                                .filter(java.util.Objects::nonNull)
                                .collect(Collectors.toSet());
                Set<Integer> nuevos = (apiIds == null
                                ? java.util.Set.<Integer>of()
                                : apiIds.stream()
                                                .filter(java.util.Objects::nonNull)
                                                .collect(java.util.stream.Collectors
                                                                .toCollection(java.util.HashSet::new)));

                // Eliminar relaciones no incluidas
                existentes.stream()
                                .filter(rel -> !nuevos.contains(rel.getApi().getIdApi()))
                                .forEach(apiAplicativoRepository::delete);

                // Agregar nuevas relaciones
                nuevos.stream()
                                .filter(id -> !actuales.contains(id))
                                .map(id -> apiRepository.findById(id)
                                                .orElseThrow(() -> new IllegalArgumentException(
                                                                "API no encontrada: " + id)))
                                .map(api -> ApiAplicativo.builder()
                                                .aplicativo(app)
                                                .api(api)
                                                .uso(UsoApi.INTEGRACION)
                                                .versionIntegracion(null)
                                                .build())
                                .forEach(apiAplicativoRepository::save);
        }

        /**
         * Sincroniza relaciones de API con detalles (uso, versión, estado),
         * tomando como fuente la lista enviada desde el frontend.
         */
        @Transactional
        public void sincronizarConDetalles(Integer idAplicativo, List<ApiAplicativoDTO.Request> items) {
                Aplicativo app = aplicativoRepository.findById(idAplicativo)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Aplicativo no encontrado: " + idAplicativo));
                List<ApiAplicativo> existentes = apiAplicativoRepository.findByAplicativo_IdAplicativo(idAplicativo);
                // Clave compuesta por (idApi|uso) para soportar múltiples usos de la misma API
                java.util.function.Function<ApiAplicativo, String> keyRel = rel -> {
                        Integer idApiRel = (rel.getApi() != null ? rel.getApi().getIdApi() : null);
                        String usoRel = String.valueOf(java.util.Optional.ofNullable(rel.getUso())
                                        .orElse(pe.edu.unasam.activos.common.enums.UsoApi.INTEGRACION));
                        return (idApiRel == null ? "" : String.valueOf(idApiRel)) + "|" + usoRel;
                };
                java.util.Map<String, ApiAplicativo> porClave = existentes.stream()
                                .filter(rel -> rel.getApi() != null)
                                .collect(java.util.stream.Collectors.toMap(keyRel, rel -> rel));

                java.util.Set<String> clavesEnviadas = items == null ? java.util.Set.of()
                                : items.stream()
                                                .filter(it -> it.getIdApi() != null)
                                                .map(it -> String.valueOf(it.getIdApi()) + "|" + String.valueOf(
                                                                java.util.Optional.ofNullable(it.getUso()).orElse(
                                                                                pe.edu.unasam.activos.common.enums.UsoApi.INTEGRACION)))
                                                .collect(java.util.stream.Collectors.toSet());

                // Eliminar relaciones que no estén en las claves enviadas (por par API-uso)
                existentes.stream()
                                .filter(rel -> !clavesEnviadas.contains(keyRel.apply(rel)))
                                .forEach(apiAplicativoRepository::delete);

                if (items == null)
                        return;

                for (ApiAplicativoDTO.Request it : items) {
                        Integer idApi = it.getIdApi();
                        if (idApi == null)
                                continue;
                        pe.edu.unasam.activos.common.enums.UsoApi uso = java.util.Optional.ofNullable(it.getUso())
                                        .orElse(pe.edu.unasam.activos.common.enums.UsoApi.INTEGRACION);
                        String clave = String.valueOf(idApi) + "|" + String.valueOf(uso);
                        ApiAplicativo actual = porClave.get(clave);
                        if (actual != null) {
                                // actualizar detalles
                                actual.setUso(uso);
                                actual.setVersionIntegracion(it.getVersionIntegracion());
                                apiAplicativoRepository.save(actual);
                        } else {
                                // crear nueva relación
                                Api api = apiRepository.findById(idApi)
                                                .orElseThrow(() -> new IllegalArgumentException(
                                                                "API no encontrada: " + idApi));
                                ApiAplicativo nuevo = ApiAplicativo.builder()
                                                .aplicativo(app)
                                                .api(api)
                                                .uso(uso)
                                                .versionIntegracion(it.getVersionIntegracion())
                                                .build();
                                apiAplicativoRepository.save(nuevo);
                        }
                }
        }

        private ApiAplicativoDTO.Response toDto(ApiAplicativo rel) {
                return ApiAplicativoDTO.Response.builder()
                                .idAplicativo(Optional.ofNullable(rel.getAplicativo()).map(Aplicativo::getIdAplicativo)
                                                .orElse(null))
                                .nombreAplicativo(Optional.ofNullable(rel.getAplicativo())
                                                .map(Aplicativo::getNombreAplicativo).orElse(null))
                                .idApi(Optional.ofNullable(rel.getApi()).map(Api::getIdApi).orElse(null))
                                .nombreApi(Optional.ofNullable(rel.getApi()).map(Api::getNombreApi).orElse(null))
                                .uso(rel.getUso())
                                .versionIntegracion(rel.getVersionIntegracion())
                                .build();
        }
}