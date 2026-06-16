package com.retoback.api.controller;

import jakarta.validation.Valid;
import java.util.List;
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
 * Clase base abstracta que proporciona operaciones CRUD genéricas para controladores REST.
 * Reduce la duplicación de código en los controladores específicos.
 *
 * @param <RQ> Tipo de request DTO para crear (POST)
 * @param <RS> Tipo de response DTO
 * @param <PR> Tipo de patch request DTO
 * @param <UR> Tipo de update request DTO (PUT)
 */
public abstract class AbstractCrudController<RQ, RS, PR, UR> {

    protected abstract List<RS> getAll();

    protected abstract RS getById(Long id);

    protected abstract RS create(RQ request);

    protected abstract RS update(Long id, UR request);

    protected abstract RS patch(Long id, PR request);

    protected abstract void delete(Long id);

    @GetMapping
    public List<RS> list() {
        return getAll();
    }

    @GetMapping("/{id}")
    public RS get(@PathVariable Long id) {
        return getById(id);
    }

    @PostMapping
    public ResponseEntity<RS> post(@Valid @RequestBody RQ request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(create(request));
    }

    @PutMapping("/{id}")
    public RS put(@PathVariable Long id, @Valid @RequestBody UR request) {
        return update(id, request);
    }

    @PatchMapping("/{id}")
    public RS patchMethod(@PathVariable Long id, @RequestBody PR request) {
        return patch(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        delete(id);
        return ResponseEntity.noContent().build();
    }
}



