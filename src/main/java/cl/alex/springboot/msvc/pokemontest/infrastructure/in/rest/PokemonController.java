package cl.alex.springboot.msvc.pokemontest.infrastructure.in.rest;

import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import cl.alex.springboot.msvc.pokemontest.domain.port.in.PokemonServicePort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pokemon")
@RequiredArgsConstructor
@Tag(name = "Pokemon Controller", description = "Endpoints Hexagonales")
public class PokemonController {

    private final PokemonServicePort pokemonService;

    @GetMapping("/type/{type}")
    @Operation(summary = "Filtrar por tipo")
    public ResponseEntity<List<PokemonDTO>> getByType(@PathVariable String type) {
        return ResponseEntity.ok(pokemonService.getByType(type));
    }

    @GetMapping("/defense")
    @Operation(summary = "Filtrar por defensa")
    public ResponseEntity<List<PokemonDTO>> getByDefense(@RequestParam int min) {
        
        if (min < 0) throw new IllegalArgumentException("La defensa mínima no puede ser negativa.");
        return ResponseEntity.ok(pokemonService.filterByDefense(min));
    }

    @GetMapping("/weight")
    @Operation(summary = "Filtrar por peso")
    public ResponseEntity<List<PokemonDTO>> getByWeight(@RequestParam int min, @RequestParam int max) {
        // validaciones para retornar error 
        if (min < 0 || max < 0) throw new IllegalArgumentException("Los pesos no pueden ser negativos.");
        
        if (min > max) throw new IllegalArgumentException("El peso mínimo no puede ser mayor al máximo.");
        
        return ResponseEntity.ok(pokemonService.filterByWeight(min, max));
    }

    @GetMapping("/exp")
    @Operation(summary = "Filtrar por experiencia")
    public ResponseEntity<List<PokemonDTO>> getByExp(@RequestParam int min) {
        if (min < 0) throw new IllegalArgumentException("La experiencia mínima no puede ser negativa.");
        return ResponseEntity.ok(pokemonService.filterByExperience(min));
    }
}