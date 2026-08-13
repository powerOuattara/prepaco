package com.peris.prepaco.api;

import com.peris.prepaco.model.Product;
import com.peris.prepaco.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductAPI {
    private final ProductService productService;

    @GetMapping public List<Product> findAll() { return productService.findAll(); }
    @PostMapping public Product save(@RequestBody Product product) { return productService.save(product); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { productService.delete(id); return ResponseEntity.ok().build(); }
}
