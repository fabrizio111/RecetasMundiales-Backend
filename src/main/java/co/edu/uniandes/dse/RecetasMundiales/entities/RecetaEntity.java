package co.edu.uniandes.dse.RecetasMundiales.entities;

import javax.persistence.Entity;

import lombok.Data;

@Data
@Entity
public class RecetaEntity extends BaseEntity {

    private String nombre;
    private String descripcion;
    private String procesoPreparacion;
    private String urlVideo;
    private Float calificacionPromedio;
}
