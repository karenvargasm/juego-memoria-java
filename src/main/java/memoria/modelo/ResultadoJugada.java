package memoria.modelo;

/** Resultado de voltear una carta. */
public enum ResultadoJugada {
    /** Se volteó la primera carta del intento; falta elegir la segunda. */
    PRIMERA_CARTA,
    /** La segunda carta coincide con la primera. */
    PAREJA_ENCONTRADA,
    /** La segunda carta no coincide; las cartas deben ocultarse. */
    SIN_PAREJA
}
