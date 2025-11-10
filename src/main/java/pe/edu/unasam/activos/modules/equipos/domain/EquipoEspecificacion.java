package pe.edu.unasam.activos.modules.equipos.domain;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import lombok.*;
import pe.edu.unasam.activos.common.enums.EstadoEspecificacion;
import java.time.LocalDateTime;

@Entity
@Table(name = "equipo_especificaciones")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@IdClass(EquipoEspecificacionId.class)
public class EquipoEspecificacion {

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idequipo", referencedColumnName = "idequipo")
    private Equipo equipo;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idcomponente", referencedColumnName = "idcomponente")
    private Componente componente;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_especificacion", nullable = false)
    private EstadoEspecificacion estadoEspecificacion;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
