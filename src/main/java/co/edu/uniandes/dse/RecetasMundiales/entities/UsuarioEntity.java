package co.edu.uniandes.dse.RecetasMundiales.entities;

import javax.persistence.Entity;

import lombok.Data;

@Data
@Entity
public class UsuarioEntity extends BaseEntity {

    private String login;
    private String urlFotoPerfil;
    private String bio;
    private String nacionalidad;
}
