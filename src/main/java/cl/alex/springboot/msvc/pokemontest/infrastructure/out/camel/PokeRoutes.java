package cl.alex.springboot.msvc.pokemontest.infrastructure.out.camel;

import cl.alex.springboot.msvc.pokemontest.domain.exception.PokemonNotFoundException;
import cl.alex.springboot.msvc.pokemontest.domain.model.PokemonDTO;
import com.fasterxml.jackson.databind.JsonNode;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.http.base.HttpOperationFailedException;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;

@Component
public class PokeRoutes extends RouteBuilder {

    @Value("${pokeapi.base-url}")
    private String pokeApiUrl;

    @Value("${camel.component.http.socket-timeout}")
    private String timeout;

    @Override
    public void configure() throws Exception {

        // timeOut
        onException(SocketTimeoutException.class)
            .handled(true)
            .process(exchange -> {
                // TIMEOUT HTTP 504
                throw new RuntimeException("TIMEOUT: La PokeAPI tardó demasiado en responder.");
            });

        // captura de errores http
        onException(HttpOperationFailedException.class)
            .handled(true)
            .process(exchange -> {
                HttpOperationFailedException e = exchange.getProperty(Exchange.EXCEPTION_CAUGHT, HttpOperationFailedException.class);
                
                if (e.getStatusCode() == 404) {
                    throw new PokemonNotFoundException("Recurso no encontrado en PokeAPI");
                } else if (e.getStatusCode() >= 500) {
                    // El prefijo "API_ERROR:" le avisa al Handler que use HTTP 502
                    throw new RuntimeException("API_ERROR: Error interno en el servidor de PokeAPI.");
                } else {
                    throw new RuntimeException("Error desconocido al llamar a PokeAPI: " + e.getStatusCode());
                }
            });

            
        // RUTAS

        from("direct:fetchByType")
            .setHeader(Exchange.HTTP_METHOD, constant("GET"))
            .toD(pokeApiUrl + "type/${header.typeName}?socketTimeout=" + timeout)
            .unmarshal().json(JsonLibrary.Jackson)
            .process(exchange -> {
                JsonNode root = exchange.getIn().getBody(JsonNode.class);
                List<PokemonDTO> list = new ArrayList<>();
                if (root.has("pokemon")) {
                    for (JsonNode node : root.get("pokemon")) {
                        String name = node.get("pokemon").get("name").asText();
                        list.add(PokemonDTO.builder().name(name).build());
                    }
                }
                exchange.getIn().setBody(list);
            });

        from("direct:fetchDetail")
            .setHeader(Exchange.HTTP_METHOD, constant("GET"))
            .toD(pokeApiUrl + "pokemon/${header.pokemonName}?socketTimeout=" + timeout)
            .unmarshal().json(JsonLibrary.Jackson)
            .process(exchange -> {
                JsonNode root = exchange.getIn().getBody(JsonNode.class);
                
                int defense = 0;
                if (root.has("stats")) {
                    for (JsonNode stat : root.get("stats")) {
                        if ("defense".equals(stat.get("stat").get("name").asText())) {
                            defense = stat.get("base_stat").asInt();
                            break;
                        }
                    }
                }
                
                List<String> types = new ArrayList<>();
                if (root.has("types")) {
                    for (JsonNode t : root.get("types")) {
                        types.add(t.get("type").get("name").asText());
                    }
                }

                PokemonDTO dto = PokemonDTO.builder()
                        .name(root.get("name").asText())
                        .weight(root.get("weight").asInt())
                        .baseExperience(root.path("base_experience").asInt(0))
                        .defense(defense)
                        .types(types)
                        .build();
                
                exchange.getIn().setBody(dto);
            });
    }
}