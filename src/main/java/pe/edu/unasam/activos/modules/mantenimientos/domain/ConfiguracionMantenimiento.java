package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_mantenimiento")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfiguracionMantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idconfig_mantenimiento")
    private Integer idConfigMantenimiento;

    @Column(name = "dias_mantenimiento_preventivo")
    private Integer diasMantenimientoPreventivo;

    @Column(name = "dias_alerta_mantenimiento")
    private Integer diasAlertaMantenimiento;

    @Column(name = "monto_max_sin_aprobacion", precision = 10, scale = 2)
    private BigDecimal montoMaxSinAprobacion;

    @Column(name = "requiere_aprobacion_jefe")
    private Boolean requiereAprobacionJefe;

    @Column(name = "tiempo_max_evaluacion_dias")
    private Integer tiempoMaxEvaluacionDias;

    @Column(name = "tiempo_max_reparacion_dias")
    private Integer tiempoMaxReparacionDias;

    @Column(name = "notificar_responsables")
    private Boolean notificarResponsables;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}