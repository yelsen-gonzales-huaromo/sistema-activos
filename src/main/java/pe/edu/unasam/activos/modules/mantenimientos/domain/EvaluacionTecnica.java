package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.EstadoActivo;
import pe.edu.unasam.activos.modules.personas.domain.Tecnico;

import java.time.LocalDateTime;

@Entity
@Table(name = "evaluaciones_tecnicas")
@EntityListeners(AuditingEntityListener.class)
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@SQLDelete(sql = "UPDATE evaluaciones_tecnicas SET deleted_at = NOW() WHERE idevaluacion_tecnica = ?")
@SQLRestriction("deleted_at IS NULL")
public class EvaluacionTecnica {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idevaluacion_tecnica")
    private Integer idEvaluacionTecnica;
    
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idmantenimiento", referencedColumnName = "idmantenimiento", unique = true)
    private Mantenimiento mantenimiento;
    
    @Column(name = "diagnostico", columnDefinition = "TEXT", nullable = false)
    private String diagnostico;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_activo", nullable = false)
    private EstadoActivo estadoActivo;
    
    @Column(name = "es_reparable", nullable = false)
    private Boolean esReparable;
    
    @Column(name = "requiere_repuestos")
    private Boolean requiereRepuestos;
    
    @Column(name = "motivo_baja", columnDefinition = "TEXT")
    private String motivoBaja;
    
    @Column(name = "recomendaciones", columnDefinition = "TEXT")
    private String recomendaciones;
    
    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtecnico", referencedColumnName = "idtecnico")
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
