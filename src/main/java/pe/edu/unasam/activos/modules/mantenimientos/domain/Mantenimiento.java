package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.EstadoMantenimiento;
import pe.edu.unasam.activos.common.enums.FaseMantenimiento;
import pe.edu.unasam.activos.common.enums.TipoActivoMantenimiento;
import pe.edu.unasam.activos.modules.activos.domain.Activo;
import pe.edu.unasam.activos.modules.equipos.domain.Equipo;
import pe.edu.unasam.activos.modules.aplicativos.domain.Aplicativo;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.personas.domain.Tecnico;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mantenimientos")
@EntityListeners(AuditingEntityListener.class)
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@SQLDelete(sql = "UPDATE mantenimientos SET deleted_at = NOW(), estado_mantenimiento = 'CANCELADO' WHERE idmantenimiento = ?")
@SQLRestriction("deleted_at IS NULL")
public class Mantenimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idmantenimiento")
    private Integer idMantenimiento;
    
    @Column(name = "codigo_mantenimiento", length = 20, unique = true)
    private String codigoMantenimiento;
    
    @Column(name = "problema_reportado", length = 255, nullable = false)
    private String problemaReportado;
    
    @Column(name = "descripcion_mantenimiento", columnDefinition = "TEXT")
    private String descripcionMantenimiento;
    
    @Column(name = "fecha_recibido")
    private LocalDate fechaRecibido;
    
    @Column(name = "fecha_programada")
    private LocalDate fechaProgramada;
    
    @Column(name = "fecha_inicio_mantenimiento")
    private LocalDate fechaInicioMantenimiento;
    
    @Column(name = "fecha_fin_mantenimiento")
    private LocalDate fechaFinMantenimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_mantenimiento", nullable = false)
    private EstadoMantenimiento estadoMantenimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "fase_mantenimiento", nullable = false)
    private FaseMantenimiento faseMantenimiento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_activo", nullable = false)
    private TipoActivoMantenimiento tipoActivo;

    @Column(name = "tiempo_estimado_reparacion", length = 50)
    private String tiempoEstimadoReparacion;

    @Column(name = "requiere_especialista_externo")
    private Boolean requiereEspecialistaExterno;
    
    // RELACIONES
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idactivo", referencedColumnName = "idactivo")
    private Activo activo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idequipo", referencedColumnName = "idequipo")
    private Equipo equipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idaplicativo", referencedColumnName = "idaplicativo")
    private Aplicativo aplicativo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idoficina", referencedColumnName = "idoficina")
    private Oficina oficina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idtipo_mantenimiento", referencedColumnName = "idtipo_mantenimiento")
    private TipoMantenimiento tipoMantenimiento;
    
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
