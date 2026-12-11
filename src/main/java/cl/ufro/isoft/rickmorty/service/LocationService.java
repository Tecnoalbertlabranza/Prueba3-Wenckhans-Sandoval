package cl.ufro.isoft.rickmorty.service;

import cl.ufro.isoft.rickmorty.client.RickMortyApiClient;
import cl.ufro.isoft.rickmorty.client.dto.CharacterApiDto;
import cl.ufro.isoft.rickmorty.client.dto.LocationApiDto;
import cl.ufro.isoft.rickmorty.dto.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.dto.ResidentStatusCount;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service handling location-related business logic.
 */
@Service
public class LocationService {

	private final RickMortyApiClient apiClient;

	public LocationService(RickMortyApiClient apiClient) {
		this.apiClient = apiClient;
	}

	/**
	 * Builds a resident census (Alive, Dead, unknown) for the given location ID.
	 */
	public LocationCensusResponse getLocationCensus(int id) {
		LocationApiDto location = apiClient.getLocationById(id);
		List<Integer> residentIds = extractResidentIds(location.residents());
		List<CharacterApiDto> residents = apiClient.getCharactersByIds(residentIds);

		int alive = 0;
		int dead = 0;
		int unknown = 0;
		for (CharacterApiDto resident : residents) {
			String status = resident.status();
			if ("Alive".equalsIgnoreCase(status)) {
				alive++;
			} else if ("Dead".equalsIgnoreCase(status)) {
				dead++;
			} else {
				unknown++;
			}
		}

		return new LocationCensusResponse(
				location.id(),
				location.name(),
				location.type(),
				location.dimension(),
				residents.size(),
				new ResidentStatusCount(alive, dead, unknown)
		);
	}

	private List<Integer> extractResidentIds(List<String> residentUrls) {
		if (residentUrls == null || residentUrls.isEmpty()) {
			return List.of();
		}
		return residentUrls.stream()
				.map(this::extractIdFromUrl)
				.toList();
	}

	private int extractIdFromUrl(String url) {
		int lastSlash = url.lastIndexOf('/');
		return Integer.parseInt(url.substring(lastSlash + 1));
	}
}
