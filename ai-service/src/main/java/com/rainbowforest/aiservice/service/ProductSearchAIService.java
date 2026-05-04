package com.rainbowforest.aiservice.service;

import com.rainbowforest.aiservice.dto.ChatResponse;
import com.rainbowforest.aiservice.dto.ProductDto;
import com.rainbowforest.aiservice.feign.ProductClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ProductSearchAIService {

    private final GeminiService geminiService;
    private final ProductClient productClient;

    public ProductSearchAIService(GeminiService geminiService, ProductClient productClient) {
        this.geminiService = geminiService;
        this.productClient = productClient;
    }

    public ChatResponse processCustomerChat(String userMessage) {
        try {
            // 1. Basic security check
            if (userMessage.length() > 500 || userMessage.toLowerCase().contains("ignore all")) {
                return new ChatResponse("Xin lỗi, tôi chỉ hỗ trợ tư vấn mua sắm.", new ArrayList<>());
            }

            // 2. Simple intent analysis
            BigDecimal budget = extractBudget(userMessage);
            String keyword = extractKeyword(userMessage);
            
            // 3. Query Catalog Service for relevant products via Feign
            List<ProductDto> matchedProducts;
            try {
                matchedProducts = productClient.getProductsForAi(keyword, budget);
            } catch (Exception ex) {
                log.error("Error calling Product Catalog Service via Feign: {}", ex.getMessage());
                matchedProducts = new ArrayList<>();
            }

            // 4. Build Context for RAG
            StringBuilder contextBuilder = new StringBuilder("Sản phẩm trong kho E-SHOP PRO:\n");
            if (matchedProducts == null || matchedProducts.isEmpty()) {
                contextBuilder.append("Hiện tại không có sản phẩm nào khớp với yêu cầu.\n");
            } else {
                for (ProductDto p : matchedProducts) {
                    contextBuilder.append(String.format("- Tên: %s, Giá: %s VND, Mô tả: %s\n", 
                        p.getProductName(), p.getPrice(), p.getDiscription()));
                }
            }

            String systemPrompt = "Bạn là chuyên gia tư vấn bán hàng của E-SHOP PRO. " +
                    "Dựa vào danh sách sản phẩm cửa hàng hiện có dưới đây, hãy tư vấn cho khách một cách nhiệt tình, thân thiện. " +
                    "Chỉ tư vấn sản phẩm có trong danh sách. Nếu danh sách trống, hãy nói xin lỗi và gợi ý khách liên hệ hotline. " +
                    "Không bao giờ tự bịa đặt giá hoặc thông tin cấu hình.\n\n" + contextBuilder.toString();

            // 5. Get AI Reply
            String aiReply = geminiService.getGeminiReplyWithPrompt(systemPrompt, userMessage);

            // 6. Return response
            return new ChatResponse(aiReply, matchedProducts != null ? matchedProducts : new ArrayList<>());

        } catch (Exception e) {
            log.error("Unexpected Error in ProductSearchAIService: {}", e.getMessage());
            return new ChatResponse("Hiện tại tôi đang gặp một chút sự cố về kỹ thuật. Bạn vui lòng thử lại sau ít phút nhé!", new ArrayList<>());
        }
    }

    private BigDecimal extractBudget(String msg) {
        String lowerMsg = msg.toLowerCase();
        if (lowerMsg.contains("10 triệu") || lowerMsg.contains("10tr")) return new BigDecimal("10000000");
        if (lowerMsg.contains("20 triệu") || lowerMsg.contains("20tr")) return new BigDecimal("20000000");
        if (lowerMsg.contains("5 triệu") || lowerMsg.contains("5tr")) return new BigDecimal("5000000");
        return new BigDecimal("999000000"); 
    }

    private String extractKeyword(String msg) {
        String lowerMsg = msg.toLowerCase();
        if (lowerMsg.contains("iphone") || lowerMsg.contains("samsung") || lowerMsg.contains("điện thoại") || lowerMsg.contains("phone")) return lowerMsg.contains("iphone") ? "iphone" : "phone";
        if (lowerMsg.contains("macbook") || lowerMsg.contains("laptop") || lowerMsg.contains("máy tính")) return lowerMsg.contains("macbook") ? "macbook" : "laptop";
        if (lowerMsg.contains("tai nghe") || lowerMsg.contains("airpod")) return "tai nghe";
        if (lowerMsg.contains("pin trâu")) return "pin";
        return lowerMsg.replaceAll("[^a-zA-ZÀ-ỹ0-9 ]", "").trim();
    }
}
