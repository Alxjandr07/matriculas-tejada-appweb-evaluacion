package ec.edu.uteq.materias.exception;

public class CodigoDuplicadoException extends RuntimeException {

    public CodigoDuplicadoException(String codigo) {
        super("Ya existe una materia con el codigo " + codigo);
    }
}
