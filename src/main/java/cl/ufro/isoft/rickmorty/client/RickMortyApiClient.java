package cl.ufro.isoft.rickmorty.client;

import cl.ufro.isoft.rickmorty.client.dto.ApiPageResponse;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.client.dto.EpisodeApiDto;
import cl.ufro.isoft.rickmorty.client.dto.LocationApiDto;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

/**
 * HTTP client for the official Rick and Morty API.
 * Includes in-memory caching and batch/pagination helpers to minimize external requests.
 */
@Component
public class RickMortyApiClient {

	private static final ParameterizedTypeReference<ApiPageResponse<CharacterApiDto>> CHARACTER_PAGE_TYPE =
			new ParameterizedTypeReference<>() {};
	private static final ParameterizedTypeReference<ApiPageResponse<EpisodeApiDto>> EPISODE_PAGE_TYPE =
			new ParameterizedTypeReference<>() {};

	private final RestClient restClient;
	private final Map<String, List<CharacterApiDto>> characterBatchCache = new ConcurrentHashMap<>();
	private final Map<String, List<CharacterApiDto>> speciesCache = new ConcurrentHashMap<>();
	private final Map<Integer, LocationApiDto> locationCache = new ConcurrentHashMap<>();
	private final Map<Integer, List<EpisodeApiDto>> seasonCache = new ConcurrentHashMap<>();

	public RickMortyApiClient(RestClient rickMortyRestClient) {
		this.restClient = rickMortyRestClient;
	}

	/**
	 * Fetches multiple characters in a single request using comma-separated IDs.
	 */
	public List<CharacterApiDto> getCharactersByIds(List<Integer> ids) {
		if (ids == null || ids.isEmpty()) {
			return Collections.emptyList();
		}
		String joinedIds = ids.stream()
				.map(String::valueOf)
				.collect(Collectors.joining(","));

		return characterBatchCache.computeIfAbsent(joinedIds, key -> {
			if (ids.size() == 1) {
				CharacterApiDto single = restClient.get()
						.uri("/character/{id}", key)
						.retrieve()
						.body(CharacterApiDto.class);
				return single != null ? List.of(single) : Collections.emptyList();
			}
			CharacterApiDto[] response = restClient.get()
					.uri("/character/{ids}", key)
					.retrieve()
					.body(CharacterApiDto[].class);
			return response != null ? Arrays.asList(response) : Collections.emptyList();
		});
	}

	/**
	 * Fetches all characters matching a given species across all API pages.
	 */
	public List<CharacterApiDto> getCharactersBySpecies(String species) {
		return speciesCache.computeIfAbsent(species, key ->
				fetchAllPages(page -> restClient.get()
						.uri(uriBuilder -> uriBuilder
								.path("/character/")
								.queryParam("species", key)
								.queryParam("page", page)
								.build())
						.retrieve()
						.body(CHARACTER_PAGE_TYPE)));
	}

	/**
	 * Fetches a single location by ID, throwing {@link ResourceNotFoundException} if not found.
	 */
	public LocationApiDto getLocationById(int id) {
		LocationApiDto cached = locationCache.get(id);
		if (cached != null) {
			return cached;
		}
		try {
			LocationApiDto location = restClient.get()
					.uri("/location/{id}", id)
					.retrieve()
					.body(LocationApiDto.class);
			if (location == null) {
				throw new ResourceNotFoundException("Ubicación '" + id + "' no encontrada");
			}
			locationCache.put(id, location);
			return location;
		} catch (HttpClientErrorException.NotFound ex) {
			throw new ResourceNotFoundException("Ubicación '" + id + "' no encontrada");
		}
	}

	/**
	 * Fetches all episodes for a given season number (e.g. 1 -> "S01").
	 */
	public List<EpisodeApiDto> getEpisodesBySeason(int season) {
		String seasonCode = String.format("S%02d", season);
		return seasonCache.computeIfAbsent(season, key ->
				fetchAllPages(page -> restClient.get()
						.uri(uriBuilder -> uriBuilder
								.path("/episode/")
								.queryParam("episode", seasonCode)
								.queryParam("page", page)
								.build())
						.retrieve()
						.body(EPISODE_PAGE_TYPE)));
	}

	private <T> List<T> fetchAllPages(IntFunction<ApiPageResponse<T>> pageFetcher) {
		try {
			ApiPageResponse<T> firstPage = pageFetcher.apply(1);
			if (firstPage == null || firstPage.results() == null) {
				return Collections.emptyList();
			}
			List<T> allResults = new ArrayList<>(firstPage.results());
			int totalPages = firstPage.info() != null ? firstPage.info().pages() : 1;
			for (int page = 2; page <= totalPages; page++) {
				ApiPageResponse<T> nextPage = pageFetcher.apply(page);
				if (nextPage != null && nextPage.results() != null) {
					allResults.addAll(nextPage.results());
				}
			}
			return List.copyOf(allResults);
		} catch (HttpClientErrorException.NotFound ex) {
			return Collections.emptyList();
		}
	}
}
