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
 * @author Fabrizio Corzo
 */

@Data
@Entity
public class IngredienteEntity extends BaseEntity{

    private String nombre;
    private String urlFoto;

    @PodamExclude
    @ManyToMany(mappedBy = "ingredientes")
    private List<RecetaEntity> recetas = new ArrayList<>();
}
