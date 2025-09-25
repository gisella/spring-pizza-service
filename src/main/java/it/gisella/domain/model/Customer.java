package it.gisella.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class Customer {

    private String name;
    private String phone;

}
