package cl.ufro.isoft.rickmorty.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for Desafío 3: GET /locations/{id}/census.
 */
public record LocationCensusResponse(
		int id,
		String nombre,
		String tipo,
		String dimension,
		@JsonProperty("total_residentes") int totalResidentes,
		@JsonProperty("estado_residentes") ResidentStatusCount estadoResidentes
) {
}
