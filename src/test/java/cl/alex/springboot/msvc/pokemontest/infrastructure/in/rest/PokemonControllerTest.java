package cl.alex.springboot.msvc.pokemontest.infrastructure.in.rest;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import cl.alex.springboot.msvc.pokemontest.domain.port.in.PokemonServicePort;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PokemonController.class)
class PokemonControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PokemonServicePort pokemonService;

    @Test
    void getByType_ShouldReturnOk() throws Exception {
        List<PokemonDTO> mockList = Collections.singletonList(
                PokemonDTO.builder().name("pikachu").types(List.of("electric")).build()
        );

        when(pokemonService.getByType("electric")).thenReturn(mockList);

        mockMvc.perform(get("/api/v1/pokemon/type/electric"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("pikachu"));
    }

    @Test
    void getByDefense_ShouldReturnBadRequest_WhenNegative() throws Exception {
        // Prueba de tu control de errores manual 
        mockMvc.perform(get("/api/v1/pokemon/defense").param("min", "-10"))
                .andExpect(status().isBadRequest()) // Esperamos 400
                .andExpect(jsonPath("$.error").value("Invalid Parameters"))
                .andExpect(jsonPath("$.message").value("La defensa mínima no puede ser negativa."));
    }

    @Test
    void getByWeight_ShouldReturnBadRequest_WhenMinGreaterThanMax() throws Exception {
        // Prueba lógica de negocio incorrecta
        mockMvc.perform(get("/api/v1/pokemon/weight")
                        .param("min", "100")
                        .param("max", "50"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El peso mínimo no puede ser mayor al máximo."));
    }
}