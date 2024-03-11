package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class CulturaDetailDTO extends CulturaDTO {

    private List<RecetaDTO> recetas = new ArrayList<>();
    private List<PaisDTO> paises = new ArrayList<>(); 
}