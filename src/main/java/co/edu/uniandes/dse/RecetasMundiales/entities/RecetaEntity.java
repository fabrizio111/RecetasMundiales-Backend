package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.ManyToMany;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

@Data
@Entity
public class RecetaEntity extends BaseEntity {

    private String nombre;
    private String descripcion;
    private String procesoPreparacion;
    private String urlVideo;
    private Float calificacionPromedio;

    @PodamExclude
    @ManyToMany
    private List<IngredienteEntity> ingredientes = new ArrayList<>();

    @PodamExclude
    @ManyToMany
    private List<CulturaEntity> culturas = new ArrayList<>();

}
