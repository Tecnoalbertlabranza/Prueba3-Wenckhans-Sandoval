package cl.ufro.isoft.rickmorty.client.dto;

import java.util.List;

/**
 * Character representation from the Rick and Morty API (/api/character).
 */
public record CharacterApiDto(
		int id,
		String name,
		String status,
		String species,
		String type,
		String gender,
		LocationRef origin,
		LocationRef location,
		String image,
		List<String> episode,
		String url,
		String created
) {
}
