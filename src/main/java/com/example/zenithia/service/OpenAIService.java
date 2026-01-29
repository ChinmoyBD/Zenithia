package com.example.zenithia.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class OpenAIService {

    private static final Logger logger = LoggerFactory.getLogger(OpenAIService.class);
    private static final String MODEL = "gpt-4o-mini";  // Updated to GPT-4 Turbo Preview
    
    @Value("${openai.api.key}")
    private String apiKey;

    private final String CHAT_COMPLETION_ENDPOINT = "https://api.openai.com/v1/chat/completions";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        return headers;
    }

    public double scoreResume(String resumeText, String jobRequirements) {
        try {
            // Simplified prompt for faster processing
            String prompt = String.format("""
                Score this resume (0-100) for job fit:
                Skills (40%%), Experience (30%%), Education (20%%), Presentation (10%%)
                
                Job Requirements: %s
                
                Resume: %s
                
                Score (number only):
                """, jobRequirements, resumeText);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", MODEL);
            requestBody.put("temperature", 0.3);  // Slightly higher for more balanced scoring
            requestBody.put("max_tokens", 5);     // Reduced for faster response
            requestBody.put("top_p", 1.0);        // Added for more focused responses
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", "You are a resume scoring system. Respond only with a number 0-100."
            ));
            messages.add(Map.of(
                "role", "user",
                "content", prompt
            ));
            requestBody.put("messages", messages);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, createHeaders());
            JsonNode response = restTemplate.postForObject(CHAT_COMPLETION_ENDPOINT, request, JsonNode.class);

            String scoreText = response
                .get("choices")
                .get(0)
                .get("message")
                .get("content")
                .asText()
                .trim()
                .replaceAll("[^0-9.]", "");

            return Double.parseDouble(scoreText);
        } catch (Exception e) {
            logger.error("Failed to score resume", e);
            throw new RuntimeException("Failed to score resume: " + e.getMessage());
        }
    }

    public Map<String, String> extractCandidateInfo(String resumeText) {
        try {
            // Simplified prompt for faster processing
            String prompt = String.format("""
                Extract only name and email from this resume:
                %s
                
                Respond in JSON: {"name": "Name", "email": "email"}
                """, resumeText);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", MODEL);
            requestBody.put("temperature", 0.1);
            requestBody.put("max_tokens", 100);
            requestBody.put("response_format", Map.of("type", "json_object"));
            
            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of(
                "role", "system",
                "content", "Extract name and email only. Respond in JSON format."
            ));
            messages.add(Map.of(
                "role", "user",
                "content", prompt
            ));
            requestBody.put("messages", messages);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, createHeaders());
            JsonNode response = restTemplate.postForObject(CHAT_COMPLETION_ENDPOINT, request, JsonNode.class);

            String jsonResponse = response
                .get("choices")
                .get(0)
                .get("message")
                .get("content")
                .asText();

            JsonNode candidateInfo = objectMapper.readTree(jsonResponse);
            Map<String, String> result = new HashMap<>();
            result.put("name", candidateInfo.get("name").asText(null));
            result.put("email", candidateInfo.get("email").asText(null));
            return result;

        } catch (Exception e) {
            logger.error("Failed to extract candidate information", e);
            throw new RuntimeException("Failed to extract candidate information: " + e.getMessage());
        }
    }
} 