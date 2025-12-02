package cl.alex.springboot.msvc.pokemontest.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PokemonDTO {
    private String name;
    private List<String> types;
    private Integer defense;
    private Integer weight;
    private Integer baseExperience;
}