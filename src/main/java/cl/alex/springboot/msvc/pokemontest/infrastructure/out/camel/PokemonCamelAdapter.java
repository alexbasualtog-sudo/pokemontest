package cl.alex.springboot.msvc.pokemontest.infrastructure.out.camel;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import cl.alex.springboot.msvc.pokemontest.domain.port.out.PokemonRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.apache.camel.ProducerTemplate;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.Collections;

@Component
@RequiredArgsConstructor
public class PokemonCamelAdapter implements PokemonRepositoryPort {

    private final ProducerTemplate producerTemplate;

    @Override
    @SuppressWarnings("unchecked") // SOLUCIÓN: Silencia la advertencia de cast
    public List<PokemonDTO> fetchPokemonListByType(String type) {
        Object response = producerTemplate.requestBodyAndHeader(
                "direct:fetchByType", 
                null, 
                "typeName", 
                type);

        if (response instanceof List) {
            return (List<PokemonDTO>) response;
        }
        return Collections.emptyList();
    }

    @Override
    public PokemonDTO fetchPokemonDetail(String name) {
        try {
            return producerTemplate.requestBodyAndHeader(
                    "direct:fetchDetail", 
                    null, 
                    "pokemonName", 
                    name, 
                    PokemonDTO.class);
        } catch (Exception e) {
            return null;
        }
    }
}