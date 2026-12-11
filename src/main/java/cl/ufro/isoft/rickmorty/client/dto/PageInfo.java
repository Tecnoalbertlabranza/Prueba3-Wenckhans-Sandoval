package cl.ufro.isoft.rickmorty.client.dto;

/**
 * Pagination metadata returned by the Rick and Morty API.
 */
public record PageInfo(
		int count,
		int pages,
		String next,
		String prev
) {
}
