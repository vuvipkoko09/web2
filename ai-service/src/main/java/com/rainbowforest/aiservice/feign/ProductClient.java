package com.rainbowforest.aiservice.feign;

import com.rainbowforest.aiservice.dto.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "product-catalog-service")
public interface ProductClient {

    @GetMapping("/catalog/products/ai-search")
    List<ProductDto> getProductsForAi(
            @RequestParam("keyword") String keyword,
            @RequestParam("budget") BigDecimal budget
    );
}
