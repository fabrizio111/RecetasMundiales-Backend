package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class DietaDetailDTO extends DietaDTO{
    private List<RecetaDTO> recetas = new ArrayList<>();
}
