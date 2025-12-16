package com.tienda.productservice.controller;

import com.tienda.productservice.assembler.ProductModelAssembler;
import com.tienda.productservice.model.Product;
import com.tienda.productservice.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService service;
    private final ProductModelAssembler assembler;

    /* =========================
       GET ALL
       ========================= */

    @GetMapping
    public CollectionModel<EntityModel<Product>> getAll() {
        List<EntityModel<Product>> list = service.findAll()
                .stream()
                .map(assembler::toModel)
                .toList();

        return CollectionModel.of(
                list,
                linkTo(methodOn(ProductController.class).getAll()).withSelfRel()
        );
    }

    /* =========================
       GET BY ID
       ========================= */

    @GetMapping("/{id}")
    public EntityModel<Product> getById(@PathVariable Long id) {
        return assembler.toModel(service.findById(id));
    }

    /* =========================
       POST (CREATE)
       ========================= */

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EntityModel<Product>> create(
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer stock,
            @RequestParam String category,
            @RequestParam MultipartFile image
    ) throws Exception {

        Product saved = service.saveWithImage(
                code, name, description, price, stock, category, image
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(assembler.toModel(saved));
    }

    /* =========================
       PUT (UPDATE)  ✅ NUEVO
       ========================= */

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<EntityModel<Product>> update(
            @PathVariable Long id,
            @RequestParam String code,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Double price,
            @RequestParam Integer stock,
            @RequestParam String category,
            @RequestParam(required = false) MultipartFile image
    ) throws Exception {

        Product updated = service.updateWithImage(
                id, code, name, description, price, stock, category, image
        );

        return ResponseEntity.ok(assembler.toModel(updated));
    }

    /* =========================
       DELETE
       ========================= */

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
