/**
 * Represents a Data Transfer Object (DTO) for detailed culture information, extending the base CulturaDTO class.
 * 
 * Using Lombok's @Data annotation to automatically generate getters, setters, equals, hashCode, and toString methods.
 */
package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class CulturaDetailDTO extends CulturaDTO {

    // Represents the list of recipes associated with the culture.
    private List<RecetaDTO> recetas = new ArrayList<>();
    
    // Represents the list of countries where the culture is present.
    private List<PaisDTO> paises = new ArrayList<>();
}
