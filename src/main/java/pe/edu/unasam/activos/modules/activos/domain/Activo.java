package pe.edu.unasam.activos.modules.activos.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pe.edu.unasam.activos.modules.ubicaciones.domain.Origen;
import pe.edu.unasam.activos.modules.proveedores.domain.Proveedor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "activos")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@SQLDelete(sql = "UPDATE activos SET deleted_at = NOW() WHERE idactivo = ?")
@SQLRestriction("deleted_at IS NULL")
public class Activo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idactivo")
    private Integer idActivo;
    
    @Column(name = "fecha_adquisicion")
    private LocalDate fechaAdquisicion;
    
    @Column(name = "fecha_expiracion")
    private LocalDate fechaExpiracion;
    
    @Column(name = "precio_activo", precision = 9, scale = 2)
    private BigDecimal precioActivo;
    
    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;
    
    @Column(name = "ruta_documento", columnDefinition = "TEXT")
    private String rutaDocumento;

    @Column(name = "ruta_imagen", columnDefinition = "TEXT")
    private String rutaImagen;
    
    @Column(name = "ultimo_mantenimiento")
    private LocalDate ultimoMantenimiento;
    
    @Column(name = "proximo_mantenimiento")
    private LocalDate proximoMantenimiento;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idorigen", referencedColumnName = "idorigen")
    private Origen origen;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idproveedor", referencedColumnName = "idproveedor")
    private Proveedor proveedor;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
