package tacos.restclient;

import java.util.Collection;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.client.Traverson;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import lombok.extern.slf4j.Slf4j;
import tacos.Ingredient;
import tacos.Taco;

@Service
@Slf4j
public class TacoCloudClient {

  private final RestClient restClient;
  private final Traverson traverson;

  public TacoCloudClient(RestClient restClient, Traverson traverson) {
    this.restClient = restClient;
    this.traverson = traverson;
  }

  //
  // GET examples
  //

  public Ingredient getIngredientById(String ingredientId) {
    return restClient.get()
        .uri("http://localhost:8080/ingredients/{id}", ingredientId)
        .retrieve()
        .body(Ingredient.class);
  }

  public List<Ingredient> getAllIngredients() {
    return restClient.get()
        .uri("http://localhost:8080/ingredients")
        .retrieve()
        .body(new ParameterizedTypeReference<>() {});
  }

  //
  // PUT examples
  //

  public void updateIngredient(Ingredient ingredient) {
    restClient.put()
        .uri("http://localhost:8080/ingredients/{id}", ingredient.getId())
        .contentType(MediaType.APPLICATION_JSON)
        .body(ingredient)
        .retrieve()
        .toBodilessEntity();
  }

  //
  // POST examples
  //

  public Ingredient createIngredient(Ingredient ingredient) {
    return restClient.post()
        .uri("http://localhost:8080/ingredients")
        .contentType(MediaType.APPLICATION_JSON)
        .body(ingredient)
        .retrieve()
        .body(Ingredient.class);
  }

  //
  // DELETE examples
  //

  public void deleteIngredient(Ingredient ingredient) {
    restClient.delete()
        .uri("http://localhost:8080/ingredients/{id}", ingredient.getId())
        .retrieve()
        .toBodilessEntity();
  }

  //
  // Traverson with RestClient examples
  //

  public Iterable<Ingredient> getAllIngredientsWithTraverson() {
    ParameterizedTypeReference<CollectionModel<Ingredient>> ingredientType =
        new ParameterizedTypeReference<>() {};

    CollectionModel<Ingredient> ingredientRes = traverson
        .follow("ingredients")
        .toObject(ingredientType);

    Collection<Ingredient> ingredients = ingredientRes.getContent();
    return ingredients;
  }

  public Ingredient addIngredient(Ingredient ingredient) {
    String ingredientsUrl = traverson
        .follow("ingredients")
        .asLink()
        .getHref();

    return restClient.post()
        .uri(ingredientsUrl)
        .contentType(MediaType.APPLICATION_JSON)
        .body(ingredient)
        .retrieve()
        .body(Ingredient.class);
  }

  public Iterable<Taco> getRecentTacosWithTraverson() {
    ParameterizedTypeReference<CollectionModel<Taco>> tacoType =
        new ParameterizedTypeReference<>() {};

    CollectionModel<Taco> tacoRes = traverson
        .follow("tacos")
        .follow("recents")
        .toObject(tacoType);

    Collection<Taco> tacos = tacoRes.getContent();
    return tacos;
  }

}