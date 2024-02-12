package co.edu.uniandes.dse.RecetasMundiales.entities;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;


import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class PaisEntity extends BaseEntity {

    private String nombre;
    private String urlFoto;
    
    //ManyToMany Association between Country and Culture entities 
    @PodamExclude
    @ManyToMany(mappedBy = "paises")
    //CultureEntity Vector
    private List<CulturaEntity> culturas = new ArrayList<CulturaEntity>();
}
