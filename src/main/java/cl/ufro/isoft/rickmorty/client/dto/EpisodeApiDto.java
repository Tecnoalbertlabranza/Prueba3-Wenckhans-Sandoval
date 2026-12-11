package cl.ufro.isoft.rickmorty.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/**
 * Episode representation from the Rick and Morty API (/api/episode).
 */
public record EpisodeApiDto(
		int id,
		String name,
		@JsonProperty("air_date") String airDate,
		String episode,
		List<String> characters,
		String url,
		String created
) {
}
