package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.EstadoAprobacion;
import pe.edu.unasam.activos.modules.personas.domain.Responsable;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "aprobaciones_repuestos")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AprobacionRepuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idaprobacion_repuesto")
    private Integer idAprobacionRepuesto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idrepuesto_solicitado", referencedColumnName = "idrepuesto_solicitado", nullable = false)
    private RepuestoSolicitado repuestoSolicitado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idresponsable", referencedColumnName = "idresponsable", nullable = false)
    private Responsable responsable;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_aprobacion")
    private EstadoAprobacion estadoAprobacion;

    @Column(name = "comentario_aprobacion", columnDefinition = "TEXT")
    private String comentarioAprobacion;

    @Column(name = "monto_aprobado", precision = 10, scale = 2)
    private BigDecimal montoAprobado;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}