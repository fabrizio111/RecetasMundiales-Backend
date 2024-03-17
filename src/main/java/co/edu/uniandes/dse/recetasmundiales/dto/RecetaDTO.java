/**
 * Represents a Data Transfer Object (DTO) for recipes.
 * 
 * Using Lombok's @Data annotation to automatically generate getters, setters, equals, hashCode, and toString methods.
 */
package co.edu.uniandes.dse.recetasmundiales.dto;

import lombok.Data;

@Data
public class RecetaDTO {

    // Keeping fields private to encapsulate the data and provide controlled access
    // through getters and setters.

    // Defining the ID attribute to uniquely identify the recipe.
    private Long id;

    // Defining the name of the recipe.
    private String nombre;

    // Defining the description of the recipe.
    private String descripcion;

    // Defining the preparation process of the recipe.
    private String procesoPreparacion;

    // Defining the URL of a video related to the recipe.
    private String urlVideo;

    // Defining the average rating of the recipe.
    private Float calificacionPromedio;

    private DietaDTO dieta;

    private UsuarioDTO usuario;
}