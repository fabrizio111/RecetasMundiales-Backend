package co.edu.uniandes.dse.RecetasMundiales.dto;

import lombok.Data;

@Data
public class UsuarioDTO {

    private Long id;
    private String login;
    private String urlFotoPerfil;
    private String bio;
    private String nacionalidad;
    
}
