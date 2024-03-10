package co.edu.uniandes.dse.RecetasMundiales.dto;

import lombok.Data;

@Data
public class RecetaDTO {
    
    private Long id;
    private String nombre;
    private String descripcion;
    private String procesoPreparacion;
    private String urlVideo;
    private Float calificacionPromedio;

}
