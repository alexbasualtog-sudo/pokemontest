package cl.alex.springboot.msvc.pokemontest.domain.port.in;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import java.util.List;

public interface PokemonServicePort {
    List<PokemonDTO> getByType(String type);
    List<PokemonDTO> filterByDefense(int minDefense);
    List<PokemonDTO> filterByWeight(int minWeight, int maxWeight);
    List<PokemonDTO> filterByExperience(int minExp);
}