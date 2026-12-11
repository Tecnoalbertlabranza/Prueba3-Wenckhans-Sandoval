package cl.ufro.isoft.rickmorty.client.dto;

/**
 * Reference to a location (origin or current) inside a character response.
 */
public record LocationRef(
		String name,
		String url
) {
}
