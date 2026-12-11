package cl.ufro.isoft.rickmorty.squanch;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cl.ufro.isoft.rickmorty.dto.LocationCensusResponse;
import cl.ufro.isoft.rickmorty.dto.ResidentStatusCount;
import cl.ufro.isoft.rickmorty.exception.ResourceNotFoundException;
import cl.ufro.isoft.rickmorty.service.LocationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LocationController.class)
class LocationControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private LocationService locationService;

	@Test
	void getLocationCensusReturnsExpectedJsonFormat() throws Exception {
		when(locationService.getLocationCensus(1)).thenReturn(new LocationCensusResponse(
				1,
				"Earth (C-137)",
				"Planet",
				"Dimension C-137",
				27,
				new ResidentStatusCount(16, 8, 3)
		));

		mockMvc.perform(get("/locations/1/census"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(1))
				.andExpect(jsonPath("$.nombre").value("Earth (C-137)"))
				.andExpect(jsonPath("$.tipo").value("Planet"))
				.andExpect(jsonPath("$.dimension").value("Dimension C-137"))
				.andExpect(jsonPath("$.total_residentes").value(27))
				.andExpect(jsonPath("$.estado_residentes.Alive").value(16))
				.andExpect(jsonPath("$.estado_residentes.Dead").value(8))
				.andExpect(jsonPath("$.estado_residentes.unknown").value(3));
	}

	@Test
	void getLocationCensusReturns404WhenLocationNotFound() throws Exception {
		when(locationService.getLocationCensus(999))
				.thenThrow(new ResourceNotFoundException("Ubicación '999' no encontrada"));

		mockMvc.perform(get("/locations/999/census"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.error").value("Ubicación '999' no encontrada"));
	}
}
