package co.edu.uniandes.dse.recetasmundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class UsuarioDetailDTO extends UsuarioDTO{

    private List<RecetaDTO> recetas = new ArrayList<>();
    private List<ComentarioDTO> comentarios = new ArrayList<>();
    
}
