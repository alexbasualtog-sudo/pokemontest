package cl.alex.springboot.msvc.pokemontest.domain.exception;

public class PokemonNotFoundException extends RuntimeException {
    public PokemonNotFoundException(String message) {
        super(message);
    }
}