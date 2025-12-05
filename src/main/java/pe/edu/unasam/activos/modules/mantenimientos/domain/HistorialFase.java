package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.FaseMantenimiento;
import pe.edu.unasam.activos.modules.personas.domain.Usuario;

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_fases")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistorialFase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idhistorial_fase")
    private Integer idHistorialFase;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idmantenimiento", referencedColumnName = "idmantenimiento", nullable = false)
    private Mantenimiento mantenimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "fase_anterior")
    private FaseMantenimiento faseAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "fase_nueva", nullable = false)
    private FaseMantenimiento faseNueva;

    @Column(name = "comentario", columnDefinition = "TEXT")
    private String comentario;

    @Column(name = "fecha_cambio")
    private LocalDateTime fechaCambio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idusuario", referencedColumnName = "idusuario")
    private Usuario usuario;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}