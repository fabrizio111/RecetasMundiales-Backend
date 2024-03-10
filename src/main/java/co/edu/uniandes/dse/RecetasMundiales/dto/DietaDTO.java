package co.edu.uniandes.dse.RecetasMundiales.dto;

import lombok.Data;

@Data
public class DietaDTO {

    private Long id;

    private TipoDieta tipo;

    public enum TipoDieta {
        ESTANDAR,
        VEGETARIANA,
        VEGANA
    }

    private String descripcion;
    private String urlFoto;
}
