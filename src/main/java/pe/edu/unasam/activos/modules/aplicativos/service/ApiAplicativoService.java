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

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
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
                Aplicativo app = aplicativoRepository.findById(request.getIdAplicativo()).get();
                Api api = apiRepository.findById(request.getIdApi()).get();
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
                List<ApiAplicativo> existentes = apiAplicativoRepository.findByAplicativo_IdAplicativo(
                                app.getIdAplicativo());
                Set<Integer> actuales = existentes.stream()
                                .map(rel -> rel.getApi() != null ? rel.getApi().getIdApi() : null)
                                .filter(Objects::nonNull)
                                .collect(Collectors.toSet());
                Set<Integer> nuevos = (apiIds == null ? Set.<Integer>of()
                                : apiIds.stream().filter(Objects::nonNull)
                                                .collect(Collectors.toCollection(HashSet::new)));

                existentes.stream().filter(rel -> !nuevos.contains(rel.getApi().getIdApi()))
                                .forEach(apiAplicativoRepository::delete);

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

        @Transactional
        public void sincronizarConDetalles(Integer idAplicativo, List<ApiAplicativoDTO.Request> items) {
                Aplicativo app = aplicativoRepository.findById(idAplicativo)
                                .orElseThrow(() -> new IllegalArgumentException(
                                                "Aplicativo no encontrado: " + idAplicativo));

                List<ApiAplicativo> existentes = apiAplicativoRepository.findByAplicativo_IdAplicativo(idAplicativo);
                Function<ApiAplicativo, String> keyRel = rel -> {
                        Integer idApiRel = (rel.getApi() != null ? rel.getApi().getIdApi() : null);
                        String usoRel = String.valueOf(Optional.ofNullable(rel.getUso()).orElse(UsoApi.INTEGRACION));
                        return (idApiRel == null ? "" : String.valueOf(idApiRel)) + "|" + usoRel;
                };

                Map<String, ApiAplicativo> porClave = existentes.stream().filter(rel -> rel.getApi() != null)
                                .collect(Collectors.toMap(keyRel, rel -> rel));
                Set<String> clavesEnviadas = items == null ? Set.of()
                                : items.stream().filter(it -> it.getIdApi() != null)
                                                .map(it -> String.valueOf(it.getIdApi()) + "|"
                                                                + String.valueOf(Optional.ofNullable(it.getUso())
                                                                                .orElse(UsoApi.INTEGRACION)))
                                                .collect(Collectors.toSet());
                existentes.stream().filter(rel -> !clavesEnviadas.contains(keyRel.apply(rel)))
                                .forEach(apiAplicativoRepository::delete);

                if (items == null)
                        return;

                for (ApiAplicativoDTO.Request it : items) {
                        Integer idApi = it.getIdApi();
                        if (idApi == null)
                                continue;
                        UsoApi uso = Optional.ofNullable(it.getUso()).orElse(UsoApi.INTEGRACION);
                        String clave = String.valueOf(idApi) + "|" + String.valueOf(uso);
                        ApiAplicativo actual = porClave.get(clave);
                        if (actual != null) {
                                actual.setUso(uso);
                                actual.setVersionIntegracion(it.getVersionIntegracion());
                                apiAplicativoRepository.save(actual);
                        } else {
                                // crear nueva relación
                                Api api = apiRepository.findById(idApi).orElseThrow(
                                                () -> new IllegalArgumentException("API no encontrada: " + idApi));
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

        public ApiAplicativoDTO.Response toDto(ApiAplicativo rel) {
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