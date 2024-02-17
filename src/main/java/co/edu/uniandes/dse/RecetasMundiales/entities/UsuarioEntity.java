package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.OneToMany;

import lombok.Data;
import uk.co.jemos.podam.common.PodamExclude;

/**
 * 
 *
 * @author Andrés Gómez 
 */

@Data
@Entity
public class UsuarioEntity extends BaseEntity {

    private String login;
    private String urlFotoPerfil;
    private String bio;
    private String nacionalidad;
    private String contrasenia;

    @PodamExclude
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.PERSIST, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<RecetaEntity> recetas = new ArrayList<>();

    @PodamExclude
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.PERSIST, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ComentarioEntity> comentarios = new ArrayList<>();
}
