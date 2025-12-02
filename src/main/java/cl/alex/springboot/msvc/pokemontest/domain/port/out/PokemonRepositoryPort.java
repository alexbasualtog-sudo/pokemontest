package cl.alex.springboot.msvc.pokemontest.domain.port.out;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import java.util.List;

public interface PokemonRepositoryPort {
    // Obtiene lista básica (nombres)
    List<PokemonDTO> fetchPokemonListByType(String type);
    
    // Obtiene el detalle del pokmon
    PokemonDTO fetchPokemonDetail(String name);
}