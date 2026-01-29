package com.connectifyapp.connectifyapp_backend.service;

import com.connectifyapp.connectifyapp_backend.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiAIService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiAIService.class);

    private final ChatClient chatClient;

    @Value("${spring.ai.openai.chat.model:gemini-1.5-flash}")
    private String modelName;

    @Autowired
    public GeminiAIService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String generateProfileDescription(String name, String jobTitle, String company,
                                             String existingDescription, String profession) {
        try {
            logger.info("Generating profile description using model: {}", modelName);

            // Start with a simple prompt for testing
            String testPrompt = """
            Create a short professional bio for %s who works as a %s at %s.
            Keep it to 2-3 sentences maximum. Don't add any placeholders [ ]
            """.formatted(name, jobTitle, company != null ? company : "their company");

            logger.info("Test prompt: {}", testPrompt);

            String response = chatClient.prompt()
                    .user(testPrompt)
                    .options(OpenAiChatOptions.builder()
                            .model(modelName)
                            .temperature(0.7)
                            .maxTokens(500)
                            .build())
                    .call()
                    .content();

            logger.info("Test response: '{}'", response);

            if (response == null || response.trim().isEmpty()) {
                return "Unable to generate description at this time. Please try again later.";
            }

            return cleanGeneratedText(response);
        } catch (Exception e) {
            logger.error("Error generating profile description: {}", e.getMessage(), e);
            throw new BusinessException("Failed to generate AI description: " + e.getMessage());
        }
    }

//    public String generateProfileDescription(String name, String jobTitle, String company,
//                                             String existingDescription, String profession) {
//        try {
//            logger.info("Generating profile description using model: {}", modelName);
//
//            String prompt = buildProfilePrompt(name, jobTitle, company, existingDescription, profession);
//
//            String response = chatClient.prompt()
//                    .user(prompt)
//                    .options(OpenAiChatOptions.builder()
//                            .model(modelName)
//                            .temperature(0.7)
//                            .maxTokens(1000)
//                            .build())
//                    .call()
//                    .content();
//
//            return cleanGeneratedText(response);
//        } catch (Exception e) {
//            logger.error("Error generating profile description: {}", e.getMessage(), e);
//            throw new BusinessException("Failed to generate AI description: " + e.getMessage());
//        }
//    }

    public String generateProfessionBasedTheme(String profession) {
        try {
            logger.info("Generating theme for profession: {} using model: {}", profession, modelName);

            String prompt = """
                Suggest a color scheme and design style for a digital business card for a %s.
                Return only a JSON format with primaryColor, secondaryColor, fontFamily, and layoutType.
                Make it professional and industry-appropriate.
                
                Example JSON format:
                {
                    "primaryColor": "#3B82F6",
                    "secondaryColor": "#1E40AF",
                    "fontFamily": "Arial, sans-serif",
                    "layoutType": "MODERN"
                }
                """.formatted(profession);

            String response = chatClient.prompt()
                    .user(prompt)
                    .options(OpenAiChatOptions.builder()
                            .model(modelName)
                            .temperature(0.7)
                            .maxTokens(1000)
                            .build())
                    .call()
                    .content();

            return response;
        } catch (Exception e) {
            logger.error("Error generating theme: {}", e.getMessage(), e);
            return getDefaultTheme();
        }
    }

    private String buildProfilePrompt(String name, String jobTitle, String company,
                                      String existingDescription, String profession) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Generate a professional profile description for a digital business card. ")
                .append("Make it engaging, professional, and concise (max 150 words).\n\n")
                .append("Basic information:\n")
                .append("- Name: ").append(name).append("\n")
                .append("- Job Title: ").append(jobTitle).append("\n");

        if (company != null && !company.trim().isEmpty()) {
            prompt.append("- Company: ").append(company).append("\n");
        }

        if (profession != null && !profession.trim().isEmpty()) {
            prompt.append("- Profession/Industry: ").append(profession).append("\n");
        }

        if (existingDescription != null && !existingDescription.trim().isEmpty()) {
            prompt.append("\nExisting description to improve upon:\n")
                    .append(existingDescription).append("\n")
                    .append("Please enhance this description, making it more professional and engaging.");
        } else {
            prompt.append("\nPlease create a compelling professional description that highlights expertise and value proposition.");
        }

        prompt.append("\n\nRequirements:")
                .append("- Keep it professional but approachable\n")
                .append("- Focus on key skills and value proposition\n")
                .append("- Use industry-appropriate terminology\n")
                .append("- Maximum 150 words\n")
                .append("- Avoid clichés and generic phrases");

        return prompt.toString();
    }

    private String cleanGeneratedText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "";
        }

        text = text.replaceAll("\\*\\*|\\*", "");
        text = text.replaceAll("\\#+", "");
        text = text.replaceAll("\\`\\`\\`[\\w]*", "");

        text = text.replaceAll("\\n\\s*\\n", "\n").trim();

        if (!text.endsWith(".") && !text.endsWith("!") && !text.endsWith("?")) {
            text += ".";
        }

        return text;
    }

    private String getDefaultTheme() {
        return """
            {
                "primaryColor": "#3B82F6",
                "secondaryColor": "#1E40AF",
                "fontFamily": "Arial, sans-serif",
                "layoutType": "MODERN"
            }
            """;
    }
}