package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ComentarioDTO {
    private String contenido;
    private Date fechaPublicacion;
    private Integer calificacion;
    
}
