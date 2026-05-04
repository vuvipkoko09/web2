package com.rainbowforest.productcatalogservice.service;

import com.rainbowforest.productcatalogservice.entity.Product;
import com.rainbowforest.productcatalogservice.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Override
    public List<Product> getAllProduct() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getAllProductByCategory(String category) {
        return productRepository.findAllByCategory(category);
    }

    @Override
    public Product getProductById(Long id) {
        return productRepository.getOne(id);
    }

    @Override
    public List<Product> getAllProductsByName(String name) {
        return productRepository.findAllByProductNameContainingIgnoreCase(name);
    }

    @Override
    public Product addProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long productId) {
        productRepository.deleteById(productId);
    }
    @Override
    public List<Product> getAllProductByCategoryId(Integer categoryId) {
        return productRepository.findAllByCategory_Id(categoryId);
    }
    
    @Override
    public List<Product> getAllProductsByBrandId(Integer brandId) {
        return productRepository.findAllByBrand_Id(brandId);
    }

    @Override
    public void reduceStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            int newAvailability = product.getAvailability() - quantity;
            if (newAvailability < 0) newAvailability = 0; // Tránh âm kho
            product.setAvailability(newAvailability);
            productRepository.save(product);
        }
    }
    @Override
    public List<Product> findForAI(String keyword, java.math.BigDecimal budget, org.springframework.data.domain.Pageable pageable) {
        return productRepository.findForAI(keyword, budget, pageable);
    }
}
