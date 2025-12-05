package pe.edu.unasam.activos.modules.mantenimientos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.common.enums.EstadoRepuesto;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Oficina;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "repuestos_solicitados")
@EntityListeners(AuditingEntityListener.class)
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@SQLDelete(sql = "UPDATE repuestos_solicitados SET deleted_at = NOW() WHERE idrepuesto_solicitado = ?")
@SQLRestriction("deleted_at IS NULL")
public class RepuestoSolicitado {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idrepuesto_solicitado")
    private Integer idRepuestoSolicitado;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idmantenimiento", referencedColumnName = "idmantenimiento")
    private Mantenimiento mantenimiento;
    
    @Column(name = "nombre_repuesto", length = 200, nullable = false)
    private String nombreRepuesto;
    
    @Column(name = "descripcion_repuesto", columnDefinition = "TEXT")
    private String descripcionRepuesto;
    
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;
    
    @Column(name = "precio_unitario", precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    // precio_total es calculado por la BD (GENERATED COLUMN)
    @Column(name = "precio_total", precision = 10, scale = 2, insertable = false, updatable = false)
    private BigDecimal precioTotal;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "estado_repuesto")
    private EstadoRepuesto estadoRepuesto;
    
    @Column(name = "proveedor_sugerido", length = 200)
    private String proveedorSugerido;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idproveedor", referencedColumnName = "idproveedor")
    private Proveedor proveedor;
    
    @Column(name = "fecha_solicitud")
    private LocalDate fechaSolicitud;

    @Column(name = "fecha_recepcion")
    private LocalDate fechaRecepcion;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idoficina", referencedColumnName = "idoficina")
    private Oficina oficina;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

}