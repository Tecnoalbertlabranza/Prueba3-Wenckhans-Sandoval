package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Resident status breakdown for Desafío 3: GET /locations/{id}/census.
 */
public record ResidentStatusCount(
		@JsonProperty("Alive") int alive,
		@JsonProperty("Dead") int dead,
		@JsonProperty("unknown") int unknown
) {
}
