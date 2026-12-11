# Guía para el Agente de IA — Integrante B (Desafíos 2 y 4)

Este documento resume la arquitectura base del proyecto, las reglas obligatorias de la evaluación y lo que debes implementar para los **Desafíos 2 y 4**.

---

## 1. Reglas obligatorias del proyecto (NO OMITIR)

1. **Paquete de los controllers**: Todos los `@RestController` **DEBEN** estar en el paquete:
   ```java
   package cl.ufro.isoft.rickmorty.squanch;
   ```
2. **Comentario obligatorio en cada controller**: Incluye exactamente este comentario dentro de cada archivo controller:
   ```java
   // portal gun calibrated
   ```
3. **No modificar `src/main/resources/application.properties`**: Debe mantenerse intacto con `server.port=${APP_PORT:3001}`.
4. **No duplicar la base existente**: Reutiliza `RickMortyApiClient`, los DTOs de `client.dto`, `ResourceNotFoundException` y `GlobalExceptionHandler` sin recrearlos.
5. **No hacer commits sin permiso explícito del usuario** y respetar el flujo de ramas (`Desafio2` para Desafío 2, `Desafio4` para Desafío 4, integrados a `develop` vía Pull Request aprobado por el Integrante A).
6. *(Recordatorio para Desafío 5 más adelante)*: El usuario no-root del `Dockerfile` debe llamarse `plumbus`.

---

## 2. Base ya implementada (lista para usar)

El proyecto usa **Spring Boot 4.1.1** con **Java 21**.

### Cliente HTTP: `cl.ufro.isoft.rickmorty.client.RickMortyApiClient`
Ya incluye `RestClient`, caché en memoria (`ConcurrentHashMap`) y paginación automática:
- `getCharactersBySpecies(String species)` → devuelve `List<CharacterApiDto>` con **todas las páginas** de `/api/character/?species={species}`.
- `getEpisodesBySeason(int season)` → devuelve `List<EpisodeApiDto>` con **todas las páginas** de `/api/episode/?episode=S0{season}` (retorna lista vacía si la API responde 404).
- `getCharactersByIds(List<Integer> ids)` y `getLocationById(int id)` (usados en Desafíos 1 y 3).

### DTOs de API externa (`cl.ufro.isoft.rickmorty.client.dto`)
- `CharacterApiDto(int id, String name, String status, String species, String type, String gender, LocationRef origin, LocationRef location, String image, List<String> episode, String url, String created)`
- `EpisodeApiDto(int id, String name, String airDate, String episode, List<String> characters, String url, String created)`
- `LocationApiDto`, `LocationRef`, `ApiPageResponse<T>`, `PageInfo`.

### Manejo global de 404 (`cl.ufro.isoft.rickmorty.exception`)
- Lanza `new ResourceNotFoundException("mensaje")` cuando corresponda devolver HTTP `404`.
- `GlobalExceptionHandler` lo convierte automáticamente en `HTTP 404` con JSON:
  ```json
  { "error": "mensaje" }
  ```

---

## 3. Qué debes implementar (Integrante B)

### Desafío 2: Dominancia de Especie (rama `Desafio2`)
- **Endpoint**: `GET /characters/species-dominance/{species}`
- **Controller**: Puedes agregar el método `@GetMapping("/species-dominance/{species}")` en `cl.ufro.isoft.rickmorty.squanch.CharacterController` (o en un controller dedicado en `cl.ufro.isoft.rickmorty.squanch` con `// portal gun calibrated`).
- **Lógica**:
  - Usar `apiClient.getCharactersBySpecies(species)`.
  - `total_personajes`: cantidad total de personajes retornados para esa especie.
  - `personaje_mas_frecuente`: el personaje con mayor `episode().size()`. **En caso de empate, elegir el de menor `id`**.
- **Formato JSON exacto**:
  ```json
  {
    "especie": "Human",
    "total_personajes": 366,
    "personaje_mas_frecuente": {
      "id": 1,
      "nombre": "Rick Sanchez",
      "episodios": 51
    }
  }
  ```
  *(Nota: respetar `snake_case` con `@JsonProperty("total_personajes")` y `@JsonProperty("personaje_mas_frecuente")`)*

### Desafío 4: Episodios por Temporada (rama `Desafio4`)
- **Endpoint**: `GET /episodes/season/{season}`
- **Controller**: Crear `EpisodeController` en `cl.ufro.isoft.rickmorty.squanch` con `// portal gun calibrated` y `@RequestMapping("/episodes")`.
- **Lógica**:
  - Temporadas válidas: `1` al `5` (`season < 1 || season > 5` → lanzar `ResourceNotFoundException`).
  - Usar `apiClient.getEpisodesBySeason(season)`.
  - Si la lista viene vacía o el número de temporada es inválido, devolver **HTTP 404** con el mensaje exacto:
    ```json
    { "error": "Temporada '9' no encontrada. Temporadas válidas: 1, 2, 3, 4, 5" }
    ```
    *(Reemplazar `9` por el valor recibido en `{season}`).*
- **Formato JSON exacto (HTTP 200)**:
  ```json
  [
    {
      "codigo": "S01E01",
      "nombre": "Pilot",
      "fecha_emision": "December 2, 2013",
      "total_personajes": 19
    }
  ]
  ```
  *(Mapear `episode.episode()` -> `codigo`, `episode.name()` -> `nombre`, `episode.airDate()` -> `fecha_emision`, `episode.characters().size()` -> `total_personajes`).*

---

## 4. Notas técnicas de Spring Boot 4.1.1 (para tus tests)

- `@JsonProperty` sigue en `com.fasterxml.jackson.annotation.JsonProperty`.
- `@WebMvcTest` en Spring Boot 4 está en:
  `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest`
- `@MockitoBean` está en:
  `org.springframework.test.context.bean.override.mockito.MockitoBean`
- Ejecuta todas las pruebas antes de terminar con:
  ```bash
  ./mvnw test
  ```
