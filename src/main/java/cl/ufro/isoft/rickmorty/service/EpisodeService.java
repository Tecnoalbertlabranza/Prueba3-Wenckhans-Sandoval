package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.EpisodeApiDto;
import cl.ufro.isoft.rickmorty.dto.SeasonEpisodeResponse;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service handling episode-related business logic.
 */
@Service
public class EpisodeService {

	private static final int MIN_SEASON = 1;
	private static final int MAX_SEASON = 5;

	private final RickMortyApiClient apiClient;

	public EpisodeService(RickMortyApiClient apiClient) {
		this.apiClient = apiClient;
	}

	/**
	 * Returns all episodes for a valid season (1..5), or throws {@link ResourceNotFoundException}.
	 */
	public List<SeasonEpisodeResponse> getEpisodesBySeason(int season) {
		if (season < MIN_SEASON || season > MAX_SEASON) {
			throw seasonNotFound(season);
		}

		List<EpisodeApiDto> episodes = apiClient.getEpisodesBySeason(season);
		if (episodes.isEmpty()) {
			throw seasonNotFound(season);
		}

		return episodes.stream()
				.map(this::toSeasonEpisodeResponse)
				.toList();
	}

	private SeasonEpisodeResponse toSeasonEpisodeResponse(EpisodeApiDto episode) {
		int characterCount = episode.characters() != null ? episode.characters().size() : 0;
		return new SeasonEpisodeResponse(
				episode.episode(),
				episode.name(),
				episode.airDate(),
				characterCount
		);
	}

	private ResourceNotFoundException seasonNotFound(int season) {
		return new ResourceNotFoundException(
				"Temporada '" + season + "' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5");
	}
}
