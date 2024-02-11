package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class ComentarioEntity extends BaseEntity {
    private String contenido;

    private Date fechaPublicacion;

    private Integer calificacion;

    @PodamExclude
    @ManyToOne
    private RecetaEntity receta;

    @PodamExclude
    @ManyToOne
    private UsuarioEntity usuario;

}
