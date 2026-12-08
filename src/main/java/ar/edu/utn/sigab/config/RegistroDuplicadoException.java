package ar.edu.utn.sigab.config;

/** se intenta guardar un valor que ya existe en una columna unique */
public class RegistroDuplicadoException extends DaoException {

    public RegistroDuplicadoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
