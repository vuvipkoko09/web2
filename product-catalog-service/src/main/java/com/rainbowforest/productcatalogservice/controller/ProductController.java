package com.rainbowforest.productcatalogservice.controller;

import com.rainbowforest.productcatalogservice.entity.Product;
import com.rainbowforest.productcatalogservice.http.header.HeaderGenerator;
import com.rainbowforest.productcatalogservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest; 
import java.util.List;

@RestController
public class ProductController {

    @Autowired
    private ProductService productService;
    
    @Autowired
    private HeaderGenerator headerGenerator;

    // --- CÁC API ĐỌC DỮ LIỆU (GET) ---

    @GetMapping("/products")
    public ResponseEntity<List<Product>> getAllProducts(){
        List<Product> products = productService.getAllProduct();
        return products.isEmpty() 
            ? new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND)
            : new ResponseEntity<>(products, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    @GetMapping(value = "/products", params = "categoryId")
    public ResponseEntity<List<Product>> getAllProductByCategoryId(@RequestParam("categoryId") Integer categoryId){
        List<Product> products = productService.getAllProductByCategoryId(categoryId);
        return products.isEmpty()
            ? new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND)
            : new ResponseEntity<>(products, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    @GetMapping(value = "/products", params = "brandId")
    public ResponseEntity<List<Product>> getAllProductByBrandId(@RequestParam("brandId") Integer brandId){
        List<Product> products = productService.getAllProductsByBrandId(brandId);
        return products.isEmpty()
            ? new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND)
            : new ResponseEntity<>(products, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Product> getOneProductById(@PathVariable("id") long id){
        Product product = productService.getProductById(id);
        return (product != null)
            ? new ResponseEntity<>(product, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK)
            : new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND);
    }

    @GetMapping(value = "/products", params = "name")
    public ResponseEntity<List<Product>> getAllProductsByName(@RequestParam("name") String name){
        List<Product> products = productService.getAllProductsByName(name);
        return products.isEmpty()
            ? new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND)
            : new ResponseEntity<>(products, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    @GetMapping("/products/ai-search")
    public List<Product> getProductsForAi(
            @RequestParam("keyword") String keyword,
            @RequestParam("budget") java.math.BigDecimal budget) {
        return productService.findForAI(keyword, budget, org.springframework.data.domain.PageRequest.of(0, 3));
    }

    // --- CÁC API GHI DỮ LIỆU (POST, PUT, DELETE) ---

    @PostMapping("/products")
    public ResponseEntity<Product> addProduct(@RequestBody Product product, HttpServletRequest request) {
        try {
            // 👉 IN RA CONSOLE ĐỂ KIỂM TRA XEM LINK ẢNH CÓ VÀO ĐƯỢC ĐÂY CHƯA
            System.out.println("=== KIỂM TRA THÊM MỚI SẢN PHẨM ===");
            System.out.println("Tên SP: " + product.getProductName());
            System.out.println("Link ảnh: " + product.getImagePath()); 
            System.out.println("==================================");

            Product savedProduct = productService.addProduct(product);
            return new ResponseEntity<>(
                    savedProduct,
                    headerGenerator.getHeadersForSuccessPostMethod(request, savedProduct.getId()),
                    HttpStatus.CREATED);
        } catch (Exception e) {
            e.printStackTrace(); // In lỗi ra log nếu có
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable("id") Long id, @RequestBody Product productDetails) {
        Product existingProduct = productService.getProductById(id);
        
        if (existingProduct != null) {
            // 👉 BẮT BUỘC PHẢI SET LẠI TỪNG TRƯỜNG ĐỂ KHÔNG BỊ MẤT DỮ LIỆU CHỖ KHÁC
            existingProduct.setProductName(productDetails.getProductName());
            existingProduct.setPrice(productDetails.getPrice());
            existingProduct.setAvailability(productDetails.getAvailability());
            existingProduct.setCategory(productDetails.getCategory());
            existingProduct.setBrand(productDetails.getBrand());

            // Chỉ cập nhật link ảnh nếu người dùng có up ảnh mới
            if (productDetails.getImagePath() != null && !productDetails.getImagePath().trim().isEmpty()) {
                existingProduct.setImagePath(productDetails.getImagePath());
            }

            Product updatedProduct = productService.addProduct(existingProduct); 
            return new ResponseEntity<>(updatedProduct, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
        }
        return new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable("id") Long id) {
        Product product = productService.getProductById(id);
        if (product != null) {
            productService.deleteProduct(id);
            return new ResponseEntity<>(headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
        }
        return new ResponseEntity<>(headerGenerator.getHeadersForError(), HttpStatus.NOT_FOUND);
    }

    @PostMapping("/products/{id}/reduce-stock")
    public ResponseEntity<Void> reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity) {
        productService.reduceStock(id, quantity);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}