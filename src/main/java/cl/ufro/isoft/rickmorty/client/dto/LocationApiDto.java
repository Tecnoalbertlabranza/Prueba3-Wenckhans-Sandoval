package cl.ufro.isoft.rickmorty.client.dto;

import java.util.List;

/**
 * Location representation from the Rick and Morty API (/api/location).
 */
public record LocationApiDto(
		int id,
		String name,
		String type,
		String dimension,
		List<String> residents,
		String url,
		String created
) {
}
