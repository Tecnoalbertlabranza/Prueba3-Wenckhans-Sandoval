package cl.ufro.isoft.rickmorty.exception;

/**
 * Standard JSON error payload returned on HTTP 404 responses.
 */
public record ErrorResponse(String error) {
}
