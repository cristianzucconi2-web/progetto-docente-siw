package it.uniroma3.siw.exception;

public class RisorsaNonTrovataException extends RuntimeException {

    public RisorsaNonTrovataException(String entita, Long id) {
        super(entita + " con ID " + id + " non trovato/a.");
    }
}
