package com.example.customerservice.controller;

import com.example.customerservice.dto.CustomerPatchRequest;
import com.example.customerservice.dto.CustomerRequest;
import com.example.customerservice.entity.Customer;
import com.example.customerservice.service.CustomerService;
import com.example.customerservice.util.IdempotencyStore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {
    private final CustomerService service;
    private final IdempotencyStore idempotencyStore;

    public CustomerController(CustomerService service, IdempotencyStore store) {
        this.service = service;
        this.idempotencyStore = store;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody @Valid CustomerRequest req,
                                    @RequestHeader(value = "Idempotency-Key", required = false) String key,
                                    HttpServletRequest http) {

        if (key != null && idempotencyStore.hasKey(key)) {
            return idempotencyStore.getResponse(key);
        }

        Customer created = service.create(new Customer(null, req.getName(), req.getEmail(), req.getPhone()));

        EntityModel<Customer> model = EntityModel.of(created,
                linkTo(methodOn(CustomerController.class).get(created.getId())).withSelfRel());

        ResponseEntity<?> response = ResponseEntity
                .created(URI.create("/api/v1/customers/" + created.getId()))
                .body(model);

        if (key != null) idempotencyStore.save(key, response);
        return response;
    }

    @GetMapping("/{id}")
    public EntityModel<Customer> get(@PathVariable UUID id) {
        Customer c = service.get(id);
        return EntityModel.of(c,
                linkTo(methodOn(CustomerController.class).get(id)).withSelfRel(),
                linkTo(methodOn(CustomerController.class).delete(id)).withRel("delete"));
    }

    @GetMapping
    public PagedModel<EntityModel<Customer>> search(@RequestParam(required = false) String name,
                                                    Pageable pageable,
                                                    PagedResourcesAssembler<Customer> assembler) {
        Page<Customer> page = service.search(name, pageable);
        return assembler.toModel(page, c ->
                EntityModel.of(c, linkTo(methodOn(CustomerController.class).get(c.getId())).withSelfRel()));
    }

    @PutMapping("/{id}")
    public EntityModel<Customer> update(@PathVariable UUID id, @RequestBody @Valid CustomerRequest req) {
        return EntityModel.of(service.update(id, req));
    }

    @PatchMapping("/{id}")
    public EntityModel<Customer> patch(@PathVariable UUID id, @RequestBody CustomerPatchRequest req) {
        return EntityModel.of(service.patch(id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
