package cl.ufro.isoft.rickmorty.exception;

/**
 * Exception thrown when a requested resource does not exist in the Rick and Morty API.
 */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
