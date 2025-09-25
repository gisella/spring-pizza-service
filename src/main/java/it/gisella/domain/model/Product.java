package it.gisella.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@Builder(setterPrefix = "with")
public class Product {
    String id;
    String name;
    Double price;
    Integer quantity;
    List<String> excludedIngredients;
}
