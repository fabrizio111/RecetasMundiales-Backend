package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.Entity;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.EnumType;
import javax.persistence.OneToMany;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 *
 * @author Miguel Ariza
 */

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
