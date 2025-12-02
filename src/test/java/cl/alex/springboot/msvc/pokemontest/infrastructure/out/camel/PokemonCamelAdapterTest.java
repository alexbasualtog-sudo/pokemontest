package cl.alex.springboot.msvc.pokemontest.infrastructure.out.camel;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import org.apache.camel.ProducerTemplate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PokemonCamelAdapterTest {

    @Mock
    private ProducerTemplate producerTemplate;

    @InjectMocks
    private PokemonCamelAdapter adapter;

    @Test
    void fetchPokemonListByType_ShouldReturnList() {
        // Datos simulados
        List<PokemonDTO> mockResponse = Collections.singletonList(
                PokemonDTO.builder().name("charmander").build()
        );

        // Simulamos que Camel devuelve una lista
        when(producerTemplate.requestBodyAndHeader(
                eq("direct:fetchByType"),
                isNull(),
                eq("typeName"),
                eq("fire"))
        ).thenReturn(mockResponse);

        // Ejecutar
        List<PokemonDTO> result = adapter.fetchPokemonListByType("fire");

        // Verificar
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("charmander", result.get(0).getName());
        
        // Verificar que se llamó a la ruta correcta
        verify(producerTemplate).requestBodyAndHeader(eq("direct:fetchByType"), isNull(), eq("typeName"), eq("fire"));
    }

    @Test
    void fetchPokemonDetail_ShouldReturnDto() {
        PokemonDTO mockDto = PokemonDTO.builder().name("mew").weight(40).build();

        when(producerTemplate.requestBodyAndHeader(
                eq("direct:fetchDetail"),
                isNull(),
                eq("pokemonName"),
                eq("mew"),
                eq(PokemonDTO.class))
        ).thenReturn(mockDto);

        PokemonDTO result = adapter.fetchPokemonDetail("mew");

        assertNotNull(result);
        assertEquals(40, result.getWeight());
    }
}