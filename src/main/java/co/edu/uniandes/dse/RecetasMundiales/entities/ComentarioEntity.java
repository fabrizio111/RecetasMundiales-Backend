package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.Date;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 *
 * @author Juan Miguel Manrique 
 */

@Data
@Entity
public class ComentarioEntity extends BaseEntity {
    //String to represent the review contain
    private String contenido;

    //Date object that represent the publication date of the review 
    private Date fechaPublicacion;
    
    //Integer representing the score of the review 
    private Integer calificacion;
    
    //
    @PodamExclude
    @ManyToOne
    private RecetaEntity receta;

    @PodamExclude
    @ManyToOne
    private UsuarioEntity usuario;

}
