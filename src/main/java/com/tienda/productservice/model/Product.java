package com.tienda.productservice.model;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.hateoas.server.core.Relation; // Importa esta línea

@Entity
@Data
@Table(name = "products")
@Relation(collectionRelation = "products", itemRelation = "product") // Agrega esta línea
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String name;

    @Column(length = 500)
    private String description;

    private Double price;
    private Integer stock;
    private String category;

    private String imageUrl;
}