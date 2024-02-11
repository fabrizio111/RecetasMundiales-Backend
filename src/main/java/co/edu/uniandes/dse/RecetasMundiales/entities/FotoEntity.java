package co.edu.uniandes.dse.RecetasMundiales.entities;

import javax.persistence.Entity;
import javax.persistence.ManyToOne;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class FotoEntity extends BaseEntity{

    private String url;

    @PodamExclude
    @ManyToOne
    private RecetaEntity receta;
    
}
