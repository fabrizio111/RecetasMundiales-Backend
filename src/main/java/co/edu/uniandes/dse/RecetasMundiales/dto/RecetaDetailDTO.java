package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class RecetaDetailDTO extends RecetaDTO {
    
    private List<IngredienteDTO> ingredientes = new ArrayList<>();
    private List<FotoDTO> fotos = new ArrayList<>();
    private List<ComentarioDTO> comentarios = new ArrayList<>();
    //private List<CulturaDTO> culturas = new ArrayList<>();
}
