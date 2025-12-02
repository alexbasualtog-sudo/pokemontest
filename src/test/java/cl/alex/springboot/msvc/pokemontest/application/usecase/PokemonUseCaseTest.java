package cl.alex.springboot.msvc.pokemontest.application.usecase;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import cl.alex.springboot.msvc.pokemontest.domain.port.out.PokemonRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PokemonUseCaseTest {

    @Mock
    private PokemonRepositoryPort repositoryPort;

    @InjectMocks
    private PokemonUseCase pokemonUseCase;

    private List<PokemonDTO> mockList;

    @BeforeEach
    void setUp() {
        // Preparamos datos ficticios
        PokemonDTO p1 = PokemonDTO.builder().name("weak-mon").defense(10).weight(50).baseExperience(20).build();
        PokemonDTO p2 = PokemonDTO.builder().name("strong-mon").defense(100).weight(200).baseExperience(200).build();

        // Simulamos la respuesta del repositorio (lista básica)
        when(repositoryPort.fetchPokemonListByType(anyString())).thenReturn(Arrays.asList(p1, p2));
        
        // Simulamos el detalle (enriquecimiento)
        when(repositoryPort.fetchPokemonDetail("weak-mon")).thenReturn(p1);
        when(repositoryPort.fetchPokemonDetail("strong-mon")).thenReturn(p2);
    }

    @Test
    void filterByDefense_ShouldReturnOnlyStrongPokemon() {
        // Ejecutar: Filtramos por defensa mínima 80
        List<PokemonDTO> result = pokemonUseCase.filterByDefense(80);

        // Verificar: Solo debería quedar "strong-mon"
        assertEquals(1, result.size());
        assertEquals("strong-mon", result.get(0).getName());
    }

    @Test
    void filterByWeight_ShouldReturnWithinRange() {
        // Ejecutar: Peso entre 40 y 60 
        List<PokemonDTO> result = pokemonUseCase.filterByWeight(40, 60);

        assertEquals(1, result.size());
        assertEquals("weak-mon", result.get(0).getName());
    }

    @Test
    void filterByExperience_ShouldReturnHighExp() {
        // Ejecutar: Exp mínima 150
        List<PokemonDTO> result = pokemonUseCase.filterByExperience(150);

        assertEquals(1, result.size());
        assertEquals("strong-mon", result.get(0).getName());
    }
}