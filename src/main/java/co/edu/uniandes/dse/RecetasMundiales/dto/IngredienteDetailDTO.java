package co.edu.uniandes.dse.recetasmundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class IngredienteDetailDTO extends IngredienteDTO{

    private List<RecetaDTO> recetas = new ArrayList<>();    
}
