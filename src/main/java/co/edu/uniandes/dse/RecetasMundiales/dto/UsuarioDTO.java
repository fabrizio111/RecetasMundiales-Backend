package co.edu.uniandes.dse.RecetasMundiales.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class UsuarioDTO {

    private String login;
    private String urlFotoPerfil;
    private String bio;
    private String nacionalidad;
    
}
