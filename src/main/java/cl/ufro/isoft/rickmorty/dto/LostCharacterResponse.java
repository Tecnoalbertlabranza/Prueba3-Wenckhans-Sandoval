package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for Desafío 1: GET /characters/lost.
 */
public record LostCharacterResponse(
		int id,
		String nombre,
		String genero,
		@JsonProperty("ubicacion_actual") String ubicacionActual,
		int episodios
) {
}
