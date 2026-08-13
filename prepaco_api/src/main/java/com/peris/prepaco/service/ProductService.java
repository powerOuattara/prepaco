package com.peris.prepaco.service;

import com.peris.prepaco.dao.ProductDAO;
import com.peris.prepaco.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductDAO productDAO;

    public List<Product> findAll() { return productDAO.findAll(); }
    public Product findById(Long id) { return productDAO.findById(id).orElse(null); }
    public Product save(Product product) { return productDAO.save(product); }
    public void delete(Long id) { productDAO.deleteById(id); }
}
