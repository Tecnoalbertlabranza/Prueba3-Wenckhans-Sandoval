package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.dto.LostCharacterResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse;
import cl.ufro.isoft.rickmorty.dto.SpeciesDominanceResponse.FrequentCharacterDto;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.Comparator;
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

	/**
	 * Returns total character count and the most frequent character for a given species.
	 * Ties in episode count are broken by lowest character ID.
	 */
	public SpeciesDominanceResponse getSpeciesDominance(String species) {
		List<CharacterApiDto> characters = apiClient.getCharactersBySpecies(species);
		if (characters.isEmpty()) {
			throw new ResourceNotFoundException("Especie '" + species + "' no encontrada");
		}

		CharacterApiDto mostFrequent = characters.stream()
				.max(Comparator
						.comparingInt(this::getEpisodeCount)
						.thenComparing(CharacterApiDto::id, Comparator.reverseOrder()))
				.orElseThrow();

		FrequentCharacterDto frequentDto = new FrequentCharacterDto(
				mostFrequent.id(),
				mostFrequent.name(),
				getEpisodeCount(mostFrequent)
		);

		return new SpeciesDominanceResponse(species, characters.size(), frequentDto);
	}

	private boolean isLostAlien(CharacterApiDto character) {
		return LOST_STATUS.equalsIgnoreCase(character.status())
				&& LOST_SPECIES.equalsIgnoreCase(character.species());
	}

	private LostCharacterResponse toLostCharacterResponse(CharacterApiDto character) {
		String currentLocation = character.location() != null
				? character.location().name()
				: "unknown";
		return new LostCharacterResponse(
				character.id(),
				character.name(),
				character.gender(),
				currentLocation,
				getEpisodeCount(character)
		);
	}

	private int getEpisodeCount(CharacterApiDto character) {
		return character.episode() != null ? character.episode().size() : 0;
	}
}
