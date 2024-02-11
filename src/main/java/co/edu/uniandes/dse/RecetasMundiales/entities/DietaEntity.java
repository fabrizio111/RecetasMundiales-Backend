package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.Id;
import javax.persistence.EnumType;
import javax.persistence.ManyToMany;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;


@Data
@Entity
public class DietaEntity extends BaseEntity {
    private String descripcion;
    private String urlFoto;

    @Enumerated(EnumType.STRING)
    private DietType tipo;
    
    enum DietType {
        ESTANDAR,
        VEGETARIANA,
        VEGANA
    }

    @PodamExclude
    @OneToMany(mappedBy = "dieta", fetch = FetchType.LAZY)
    private List<RecetaEntity> recetas = new ArrayList<>();
}
