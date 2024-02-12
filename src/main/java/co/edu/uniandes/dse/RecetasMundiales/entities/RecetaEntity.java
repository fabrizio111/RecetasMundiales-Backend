package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;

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
public class RecetaEntity extends BaseEntity {

    private String nombre;
    private String descripcion;
    private String procesoPreparacion;
    private String urlVideo;
    private Float calificacionPromedio;

    @PodamExclude
    @ManyToOne
    UsuarioEntity usuario;

    @PodamExclude
    @OneToMany(mappedBy =  "receta",cascade = CascadeType.PERSIST,orphanRemoval = true,fetch = FetchType.LAZY)
    private List<ComentarioEntity> comentarios = new ArrayList<>();


    @PodamExclude
    @ManyToMany
    private List<CulturaEntity> culturas = new ArrayList<>();


    @PodamExclude
    @ManyToMany
    private List<IngredienteEntity> ingredientes = new ArrayList<>();


    @PodamExclude
    @OneToMany(mappedBy =  "receta", cascade = CascadeType.PERSIST,orphanRemoval = true,fetch = FetchType.EAGER)
    private List<FotoEntity> fotos = new ArrayList<>();

    @PodamExclude
    @ManyToOne
    DietaEntity dieta;
}
