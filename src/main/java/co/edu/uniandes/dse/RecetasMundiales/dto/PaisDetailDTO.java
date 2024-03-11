package co.edu.uniandes.dse.RecetasMundiales.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class PaisDetailDTO extends PaisDTO{
    private List<CulturaDTO> culturas = new ArrayList<>();
}
