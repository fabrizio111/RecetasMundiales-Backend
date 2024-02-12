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


@Data
@Entity
public class RecetaEntity extends BaseEntity {

    private String nombre;
    private String descripcion;
    private String procesoPreparacion;
    private String urlVideo;
    private Float calificacionPromedio;

    //ManyToOne Association between Recipe and User entities 
    @PodamExclude
    @ManyToOne
    UsuarioEntity usuario; 


    //OneToMany Association between Recipe and Review entities 
    @PodamExclude
    @OneToMany(mappedBy =  "receta",cascade = CascadeType.PERSIST,orphanRemoval = true,fetch = FetchType.LAZY)
    //ReviewEntity Vector 
    private List<ComentarioEntity> comentarios = new ArrayList<ComentarioEntity>();


    //ManyToMany Association between Recipe and Culture entities 
    @PodamExclude
    @ManyToMany
    //CultureEntity Vector
    private List<CulturaEntity> culturas = new ArrayList<CulturaEntity>();


    //ManyToMany Association between Recipe and Ingredient entities 
    @PodamExclude
    @ManyToMany
    //IngredientEntity Vector
    private List<IngredienteEntity> ingredientes = new ArrayList<IngredienteEntity>();


    //OneToMany Association between Recipe and Photo entities 
    @PodamExclude
    @OneToMany(mappedBy =  "receta", cascade = CascadeType.PERSIST,orphanRemoval = true,fetch = FetchType.EAGER)
    //PhotoEntity Vector 
    private List<FotoEntity> fotos = new ArrayList<FotoEntity>();

    //ManyToOne Association between Recipe and Diet entities 
    @PodamExclude
    @ManyToOne
    DietaEntity dieta; 
    
}
