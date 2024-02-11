package co.edu.uniandes.dse.RecetasMundiales.entities;

import java.util.Date;

import javax.persistence.Entity;

import lombok.Data;

@Data
@Entity
public class ComentarioEntity extends BaseEntity {
    private String contenido;

    private Date fechaPublicacion;

    private Integer calificacion;
}
