package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.ResultadoTrabajo;
import pe.edu.unasam.activos.modules.personas.domain.Tecnico;

import java.time.LocalDateTime;

@Entity
@Table(name = "trabajos_realizados")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE trabajos_realizados SET deleted_at = NOW() WHERE idtrabajo_realizado = ?")
@SQLRestriction("deleted_at IS NULL")
public class TrabajoRealizado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idtrabajo_realizado")
    private Integer idTrabajoRealizado;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idmantenimiento", referencedColumnName = "idmantenimiento", unique = true, nullable = false)
    private Mantenimiento mantenimiento;

    @Column(name = "descripcion_trabajo", columnDefinition = "TEXT", nullable = false)
    private String descripcionTrabajo;

    @Column(name = "fecha_inicio_trabajo")
    private LocalDateTime fechaInicioTrabajo;
    
    @Column(name = "fecha_fin_trabajo")
    private LocalDateTime fechaFinTrabajo;

    @Enumerated(EnumType.STRING)
    @Column(name = "resultado_trabajo", nullable = false)
    private ResultadoTrabajo resultadoTrabajo;

    @Column(name = "pruebas_realizadas", columnDefinition = "TEXT")
    private String pruebasRealizadas;

    @Column(name = "observaciones_finales", columnDefinition = "TEXT")
    private String observacionesFinales;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtecnico", referencedColumnName = "idtecnico", nullable = false)
    private Tecnico tecnico;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
