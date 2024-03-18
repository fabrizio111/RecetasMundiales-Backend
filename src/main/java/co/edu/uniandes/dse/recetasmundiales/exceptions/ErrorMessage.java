package co.edu.uniandes.dse.recetasmundiales.exceptions;

public final class ErrorMessage {
    public static final String DIETA_NO_ENCONTRADA = "La dieta con el id dado no existe.";
    public static final String DIETA_NO_ASOCIADA = "La receta con el id dado no tiene una dieta asociada.";
    public static final String RECETA_NO_ENCONTRADA = "La receta con el id dado no existe.";
    public static final String INGREDIENTE_NO_ENCONTRADO = "El ingrediente con el id dado no existe";
    public static final String FOTO_NO_ENCONTRADA = "La foto con el id dado no existe";
    public static final String PAIS_NO_ENCONTRADO = "El pais con el id dado no existe.";
    public static final String CULTURA_NO_ENCONTRADA = "La cultura con el id dado no existe.";
    public static final String COMENTARIO_NO_ENCONTRADO = "El comentario con el id dado no existe.";
    public static final String USUARIO_NO_ENCONTRADO = "El usuario con el id dado no existe.";
    public static final String CALIFICACION_NO_VALIDA = "La calificacion no es valida.";
    public static final String CONTENIDO_NO_VALIDO = "El contenido no es valido.";
    public static final String FECHA_PUBLICACION_NO_VALIDA = "La fecha de publicacion no es valida.";

    private ErrorMessage() {
        throw new IllegalStateException("Utility class");
    }
}
