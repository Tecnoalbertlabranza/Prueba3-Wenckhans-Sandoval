package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for Desafío 4: GET /episodes/season/{season}.
 */
public record SeasonEpisodeResponse(
		String codigo,
		String nombre,
		@JsonProperty("fecha_emision") String fechaEmision,
		@JsonProperty("total_personajes") int totalPersonajes
) {
}
