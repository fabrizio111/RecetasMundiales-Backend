package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.Date;

import lombok.Data;

@Data
public class ComentarioDTO {
    private Long id;
    private String contenido;
    private Date fechaPublicacion;
    private Integer calificacion;
    private UsuarioDTO usuario;
    private RecetaDTO receta;
    
}
