package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.stereotype.Service;

/**
 * Service handling character-related business logic.
 */
@Service
public class CharacterService {

	private static final int LOST_SEARCH_MIN_ID = 1;
	private static final int LOST_SEARCH_MAX_ID = 100;
	private static final String LOST_STATUS = "unknown";
	private static final String LOST_SPECIES = "Alien";

	private final RickMortyApiClient apiClient;

	public CharacterService(RickMortyApiClient apiClient) {
		this.apiClient = apiClient;
	}

	/**
	 * Returns characters with ID 1..100 whose status is "unknown" and species is "Alien".
	 */
	public List<LostCharacterResponse> getLostCharacters() {
		List<Integer> ids = IntStream.rangeClosed(LOST_SEARCH_MIN_ID, LOST_SEARCH_MAX_ID)
				.boxed()
				.toList();

		return apiClient.getCharactersByIds(ids).stream()
				.filter(this::isLostAlien)
				.map(this::toLostCharacterResponse)
				.toList();
	}

	private boolean isLostAlien(CharacterApiDto character) {
		return LOST_STATUS.equalsIgnoreCase(character.status())
				&& LOST_SPECIES.equalsIgnoreCase(character.species());
	}

	private LostCharacterResponse toLostCharacterResponse(CharacterApiDto character) {
		String currentLocation = character.location() != null
				? character.location().name()
				: "unknown";
		int episodeCount = character.episode() != null
				? character.episode().size()
				: 0;
		return new LostCharacterResponse(
				character.id(),
				character.name(),
				character.gender(),
				currentLocation,
				episodeCount
		);
	}
}
