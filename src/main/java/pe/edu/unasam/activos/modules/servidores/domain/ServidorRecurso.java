package pe.edu.unasam.activos.modules.servidores.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "servidor_recursos")
@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
@IdClass(ServidorRecursoId.class)
public class ServidorRecurso {
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idservidor", referencedColumnName = "idservidor")
    private Servidor servidor;
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fk_idrecurso", referencedColumnName = "idrecurso")
    private Recurso recurso;
}
