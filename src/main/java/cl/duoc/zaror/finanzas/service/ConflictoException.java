package cl.duoc.zaror.finanzas.service;

/** Se rompe una regla de negocio (usuario repetido, horario ocupado, última directiva...). Responde 409. */
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
