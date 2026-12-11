package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for Desafío 2: GET /characters/species-dominance/{species}.
 */
public record SpeciesDominanceResponse(
		String especie,
		@JsonProperty("total_personajes") int totalPersonajes,
		@JsonProperty("personaje_mas_frecuente") FrequentCharacterDto personajeMasFrecuente
) {

	public record FrequentCharacterDto(
			int id,
			String nombre,
			int episodios
	) {
	}
}
