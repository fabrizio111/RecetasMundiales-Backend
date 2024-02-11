package co.edu.uniandes.dse.RecetasMundiales.entities;

import javax.persistence.Entity;

import lombok.Data;

@Data
@Entity
public class PaisEntity extends BaseEntity {

    private String nombre;
    private String urlFoto;
}
