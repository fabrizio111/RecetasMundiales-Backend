package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.List;


import javax.persistence.Entity;
import javax.persistence.ManyToMany;


import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;


@Data
@Entity
public class CulturaEntity extends BaseEntity{

    private String nombre;
    private String descripcion;
    private String imagen;

    @PodamExclude
    @ManyToMany
    private List<PaisEntity> paises = new ArrayList<>();

    
    @PodamExclude
    @ManyToMany(mappedBy = "culturas")
    private List<RecetaEntity> recetas = new ArrayList<>();

}