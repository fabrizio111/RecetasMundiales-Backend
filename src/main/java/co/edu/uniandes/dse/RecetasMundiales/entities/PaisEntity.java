package co.edu.uniandes.dse.recetasmundiales.entities;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.Entity;
import javax.persistence.ManyToMany;


import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 * 
 * 
 *
 * @author Miguel Vega
 */

@Data
@Entity
public class PaisEntity extends BaseEntity {

    private String nombre;
    private String urlFoto;

    @PodamExclude
    @ManyToMany(mappedBy = "paises")
    private List<CulturaEntity> culturas = new ArrayList<>();
}
