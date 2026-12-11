package cl.ufro.isoft.rickmorty.client.dto;

import java.util.List;

/**
 * Generic paginated response returned by the Rick and Morty API.
 */
public record ApiPageResponse<T>(
		PageInfo info,
		List<T> results
) {
}
