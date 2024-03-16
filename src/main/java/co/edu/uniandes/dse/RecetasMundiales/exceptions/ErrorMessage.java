package co.edu.uniandes.dse.RecetasMundiales.exceptions;

public final class ErrorMessage {
    public static final String DIETA_NO_ENCONTRADA = "La dieta con el id dado no existe.";
    public static final String DIETA_NO_ASOCIADA = "La receta con el id dado no tiene una dieta asociada.";
    public static final String RECETA_NO_ENCONTRADA = "La receta con el id dado no existe.";
    public static final String INGREDIENTE_NO_ENCONTRADO = "El ingrediente con el id dado no existe";
    public static final String FOTO_NO_ENCONTRADA = "La foto con el id dado no existe";
    public static final String PAIS_NO_ENCONTRADO = "El pais con el id dado no existe.";
    public static final String CULTURA_NO_ENCONTRADA = "La cultura con el id dado no existe.";
    public static final String INGREDIENTE_NO_ENCONTRADO = "El ingrediente con el id dado no existe";
    public static final String FOTO_NO_ENCONTRADA = "La foto con el id dado no existe";

    private ErrorMessage() {
        throw new IllegalStateException("Utility class");
    }
}
