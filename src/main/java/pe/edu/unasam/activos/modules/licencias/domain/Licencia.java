package pe.edu.unasam.activos.modules.licencias.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.EstadoLicencia;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import java.time.LocalDateTime;

@Entity
@Table(name = "licencias")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE licencias SET deleted_at = NOW(), estado_licencia = 'CANCELADO' WHERE idlicencia = ?")
@SQLRestriction("deleted_at IS NULL")
@Check(constraints = "cantidad_disponible >= 0 AND cantidad_disponible <= cantidad_licencia")
public class Licencia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idlicencia")
    private Integer idLicencia;

    @Column(name = "clave_licencia", length = 100, nullable = false, unique = true)
    private String claveLicencia;

    @Column(name = "cantidad_licencia", nullable = false)
    private Integer cantidadLicencia;

    @Column(name = "cantidad_disponible", nullable = false)
    private Integer cantidadDisponible;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_licencia")
    private EstadoLicencia estadoLicencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idaplicativo", referencedColumnName = "idaplicativo")
    private Aplicativo aplicativo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtipo_licencia", referencedColumnName = "idtipo_licencia")
    private TipoLicencia tipoLicencia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idactivo", referencedColumnName = "idactivo")
    private Activo activo;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
