package com.retoback.api.base.controller;

import jakarta.validation.Valid;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Clase base genérica para controladores REST CRUD.
 * Implementa toda la lógica de enrutamiento REST sin necesidad de extender en clases hijas.
 *
 * @param <RQ> Tipo de request DTO
 * @param <RS> Tipo de response DTO
 * @param <PR> Tipo de patch request DTO
 */
public class GenericCrudController<RQ, RS, PR> {

    private final Supplier<List<RS>> getAllFn;
    private final Function<Long, RS> getByIdFn;
    private final Function<RQ, RS> createFn;
    private final BiFunction<Long, RQ, RS> updateFn;
    private final BiFunction<Long, PR, RS> patchFn;
    private final Consumer<Long> deleteFn;

    public GenericCrudController(
            Supplier<List<RS>> getAllFn,
            Function<Long, RS> getByIdFn,
            Function<RQ, RS> createFn,
            BiFunction<Long, RQ, RS> updateFn,
            BiFunction<Long, PR, RS> patchFn,
            Consumer<Long> deleteFn) {
        this.getAllFn = getAllFn;
        this.getByIdFn = getByIdFn;
        this.createFn = createFn;
        this.updateFn = updateFn;
        this.patchFn = patchFn;
        this.deleteFn = deleteFn;
    }

    @GetMapping
    public List<RS> list() {
        return getAllFn.get();
    }

    @GetMapping("/{id}")
    public RS get(@PathVariable Long id) {
        return getByIdFn.apply(id);
    }

    @PostMapping
    public ResponseEntity<RS> post(@Valid @RequestBody RQ request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(createFn.apply(request));
    }

    @PutMapping("/{id}")
    public RS put(@PathVariable Long id, @Valid @RequestBody RQ request) {
        return updateFn.apply(id, request);
    }

    @PatchMapping("/{id}")
    public RS patchMethod(@PathVariable Long id, @RequestBody PR request) {
        return patchFn.apply(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        deleteFn.accept(id);
        return ResponseEntity.noContent().build();
    }
}

