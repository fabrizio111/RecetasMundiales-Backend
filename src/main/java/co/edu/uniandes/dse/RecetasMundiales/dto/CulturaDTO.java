/**
 * Represents a Data Transfer Object (DTO) for cultures.
 * 
 * Good practice: Using Lombok's @Data annotation to automatically generate getters, setters, equals, hashCode, and toString methods.
 */
package co.edu.uniandes.dse.RecetasMundiales.dto;

import lombok.Data;

@Data
public class CulturaDTO {

    // Defines the ID attribute to uniquely identify the culture.
    private Long id;

    // Defines the name of the culture.
    private String nombre;

    // Defines the description of the culture.
    private String descripcion;

    // Defines the URL of a photo related to the culture.
    private String urlFoto;

}