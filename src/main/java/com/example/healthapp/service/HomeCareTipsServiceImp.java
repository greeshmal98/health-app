package com.example.healthapp.service;

import com.example.healthapp.ai.GeminiClient;
import com.example.healthapp.dto.HomeCareTipsRequest;
import com.example.healthapp.dto.HomeCareTipsResponse;
import com.example.healthapp.entity.ConditionSource;
import com.example.healthapp.entity.User;
import com.example.healthapp.entity.UsersHealth;
import com.example.healthapp.repository.UsersHealthRepo;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class HomeCareTipsServiceImp implements AiHomeCareTipsService {

    private final GeminiClient geminiClient;
    private final UsersHealthRepo usersHealthRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();


    public HomeCareTipsServiceImp(GeminiClient geminiClient, UsersHealthRepo usersHealthRepo) {
        this.geminiClient = geminiClient;
        this.usersHealthRepo = usersHealthRepo;
    }

    @Override
    public HomeCareTipsResponse getHomeCareTipsForUser(User user, HomeCareTipsRequest tipsRequest){
        int age = LocalDate.now().getYear() - user.getDob().getYear();

        String knownConditions = buildKnownConditionsString(user);
        String riskConcerns = buildRiskConcernsString(user);

        String prompt = """
You are a nutrition assistant.

User profile:
- Gender: %s
- Age: %d
- Known health conditions, They have these health conditions already: %s
- Risk-based concerns, They don't have these conditions currently but are at risk of having these conditions in future : %s
Current Issue reported by user:
- issue, health issue they are having : %s
- severity, if it is high, medium or low: %s
- durationHrs, from how many hours they are having this issue: %s

Task:
1. If the issue appears MILD and the user has NO high-risk existing conditions:
   - Provide simple home-care or wellness tips.
   - Keep advice general (rest, hydration, food habits, lifestyle).
2. If the user HAS existing health conditions that could make this issue risky:
   - Increase caution.
   - Provide limited tips.
   - Include a stronger warning to monitor symptoms.
3. If the issue or severity suggests a potentially serious situation:
   - Do NOT provide home-care tips.
   - Clearly recommend seeking medical attention.
   - Also mention why this should be escalated , because of which existing user's health condition , mention it in the warning.
4. Do NOT mention disease names.
5. Do NOT recommend medications, dosages, or treatments.
6. Use calm, non-alarming language.
7. Always include a safety warning.


IMPORTANT OUTPUT RULES:
- Return ONLY raw JSON
- Do NOT use markdown
- Do NOT use ``` or ```json
- Do NOT add any text before or after the JSON
- Do NOT explain the JSON

JSON format:
{
  "severity": "string",
  "hometips": [
    "string",
    "string"
  ],
  "warning": "string",
  "escalationRequired": "string"
}
""".formatted(
                user.getGender(),
                age,
                knownConditions.isEmpty() ? "None" : knownConditions,
                riskConcerns.isEmpty() ? "None" : riskConcerns,
                tipsRequest.getIssue(),
                tipsRequest.getSeverity(),
                tipsRequest.getDurationHrs()
        );

        // Calling Gemini
        JsonNode geminiResponse = geminiClient.generateContent(prompt);

        // Extracting AI text
        JsonNode textNode =
                geminiResponse.at("/candidates/0/content/parts/0/text");

        if (textNode.isMissingNode()) {
            throw new RuntimeException("Gemini response missing text");
        }

        // ---------------- FIX 2: SANITIZE AI OUTPUT ----------------
        String rawText = textNode.asText();
        String cleanJson = extractPureJson(rawText);

        try {
            JsonNode rootNode = objectMapper.readTree(cleanJson);


            String severity="";
            if (rootNode.has("severity")) {
                severity = rootNode.get("severity").asText();
            }


            List<String> hometips = new ArrayList<>();
            if (rootNode.has("hometips") && rootNode.get("hometips").isArray()) {
                for (JsonNode n : rootNode.get("hometips")) {
                    hometips.add(n.asText());
                }
            }

            String warning="";
            if (rootNode.has("warning")) {
                warning = rootNode.get("warning").asText();
            }

            String escalationRequired="";
            if (rootNode.has("escalationRequired")) {
                escalationRequired = rootNode.get("escalationRequired").asText();
            }

            return new HomeCareTipsResponse(severity,hometips,warning,escalationRequired);

        } catch (Exception e) {
            throw new RuntimeException("Invalid AI response format", e);
        }

    }


    private String buildKnownConditionsString(User user) {

        List<UsersHealth> conditions =
                usersHealthRepo.findByUserId(user.getId());

        return conditions.stream()
                .filter(c -> c.getConditionsource() == ConditionSource.KNOWN)
                .map(c -> c.getHealthcondition().getName())
                .collect(Collectors.joining(", "));
    }

    private String buildRiskConcernsString(User user) {

        List<UsersHealth> conditions =
                usersHealthRepo.findByUserId(user.getId());

        return conditions.stream()
                .filter(c -> c.getConditionsource() == ConditionSource.RISK_BASED)
                .map(c -> c.getHealthcondition().getName())
                .collect(Collectors.joining(", "));
    }

    private String extractPureJson(String aiText) {

        String cleaned = aiText.trim();

        // Remove markdown code fences if present
        if (cleaned.startsWith("```")) {
            cleaned = cleaned.replaceAll("^```[a-zA-Z]*", "");
            cleaned = cleaned.replaceAll("```$", "");
            cleaned = cleaned.trim();
        }

        return cleaned;
    }
}
