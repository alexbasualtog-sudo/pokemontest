package cl.alex.springboot.msvc.pokemontest.application.usecase;

import cl.alex.springboot.msvc.pokemontest.domain.exception.PokemonNotFoundException; // Importar la excepción
import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import cl.alex.springboot.msvc.pokemontest.domain.port.in.PokemonServicePort;
import cl.alex.springboot.msvc.pokemontest.domain.port.out.PokemonRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PokemonUseCase implements PokemonServicePort {

    private final PokemonRepositoryPort pokemonRepository;

    private List<PokemonDTO> getEnrichedList(String typeBase) {
        // obtiene lista del repo camel 
        List<PokemonDTO> basicList = pokemonRepository.fetchPokemonListByType(typeBase);
        
       //validacion de respuesta vacia o nula 
        if (basicList == null || basicList.isEmpty()) {
            throw new PokemonNotFoundException("No se encontraron Pokémon para el criterio: " + typeBase);
        }
        // ------------------------

        // poblar limitando a 10 
        return basicList.stream()
                .limit(10)
                .map(p -> pokemonRepository.fetchPokemonDetail(p.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public List<PokemonDTO> getByType(String type) {
        return getEnrichedList(type);
    }

    @Override
    public List<PokemonDTO> filterByDefense(int minDefense) {
        List<PokemonDTO> results = getEnrichedList("normal").stream()
                .filter(p -> p.getDefense() != null && p.getDefense() >= minDefense)
                .collect(Collectors.toList());

        // validacion cuando el filtro responde vacio
        if (results.isEmpty()) {
            throw new PokemonNotFoundException("Ningún Pokémon cumple con la defensa mínima de " + minDefense);
        }
        return results;
    }

    @Override
    public List<PokemonDTO> filterByWeight(int minWeight, int maxWeight) {
        List<PokemonDTO> results = getEnrichedList("normal").stream()
                .filter(p -> p.getWeight() != null && p.getWeight() >= minWeight && p.getWeight() <= maxWeight)
                .collect(Collectors.toList());

        if (results.isEmpty()) {
            throw new PokemonNotFoundException("Ningún Pokémon encontrado en el rango de peso solicitado.");
        }
        return results;
    }

    @Override
    public List<PokemonDTO> filterByExperience(int minExp) {
        List<PokemonDTO> results = getEnrichedList("normal").stream()
                .filter(p -> p.getBaseExperience() != null && p.getBaseExperience() >= minExp)
                .collect(Collectors.toList());
        // validacion cuando el filtro responde vacio
        if (results.isEmpty()) {
            throw new PokemonNotFoundException("Ningún Pokémon tiene experiencia base mayor a " + minExp);
        }
        return results;
    }
}