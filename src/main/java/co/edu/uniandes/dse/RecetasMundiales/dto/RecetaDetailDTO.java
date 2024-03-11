/**
 * Represents a Data Transfer Object (DTO) for detailed recipe information, extending the base RecetaDTO class.
 * 
 * Using Lombok's @Data annotation to automatically generate getters, setters, equals, hashCode, and toString methods.
 */
package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class RecetaDetailDTO extends RecetaDTO {

    // Represents the list of ingredients associated with the recipe.
    private List<IngredienteDTO> ingredientes = new ArrayList<>();
    
    // Represents the list of photos related to the recipe.
    private List<FotoDTO> fotos = new ArrayList<>();
    
    // Represents the list of comments made on the recipe.
    private List<ComentarioDTO> comentarios = new ArrayList<>();
    
    // Represents the list of cultures associated with the recipe.
    private List<CulturaDTO> culturas = new ArrayList<>();
}
