package com.rainbowforest.aiservice.service;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Collections;

@Service
@Slf4j
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    /**
     * Hàm gọi Gemini API sử dụng SDK chính thức của Google
     * @param systemPrompt Lời dẫn hệ thống (context)
     * @param userMessage Tin nhắn từ người dùng
     * @return Nội dung phản hồi từ AI
     */
    public String askGemini(String systemPrompt, String userMessage) {
        // Kiểm tra API Key
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("API Key Gemini chưa được cấu hình!");
            return "Lỗi: API Key AI chưa được cấu hình.";
        }

        try {
            // Khởi tạo Client bằng API key
            Client client = Client.builder()
                    .apiKey(apiKey.trim())
                    .build();

            // Gộp systemPrompt và userMessage lại thành một chuỗi prompt
            String promptText = (systemPrompt == null ? "" : systemPrompt) + "\n\n" + (userMessage == null ? "" : userMessage);

            // Tạo đối tượng Content từ prompt
            Content content = Content.builder()
                    .parts(Collections.singletonList(Part.builder().text(promptText).build()))
                    .build();

            // Gọi hàm generateContent với model gemini-1.5-flash
            // Sử dụng signature (String model, List<Content> contents, GenerateContentConfig config)
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-1.5-flash",
                    Collections.singletonList(content),
                    null
            );

            // Trả về text của response
            return response.text();

        } catch (Exception e) {
            // In log ra console và trả về thông báo lỗi
            e.printStackTrace();
            log.error("Lỗi từ SDK Google: {}", e.getMessage());
            return "Lỗi từ SDK Google: " + e.getMessage();
        }
    }

    // Giữ lại hàm cũ để tránh lỗi compile cho các service khác, nhưng chuyển sang dùng SDK mới
    public String getGeminiReplyWithPrompt(String systemPrompt, String userMessage) {
        return askGemini(systemPrompt, userMessage);
    }

    public String getGeminiReply(String message) {
        return askGemini("", message);
    }
}
