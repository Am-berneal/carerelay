package com.carerelay.service;

import com.carerelay.core.News2Calculator;
import com.carerelay.core.SummaryWriter;
import com.carerelay.model.Handoff;
import com.carerelay.model.VitalSign;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Short summary of a handoff for the incoming nurse.
 * Uses the Gemini API when a key is set; otherwise (or if the call fails) the built-in SummaryWriter.
 */
@Service
public class AiSummaryService {

    private static final Logger log = LoggerFactory.getLogger(AiSummaryService.class);

    public record Summary(String text, String source) { }

    private final String apiKey;
    private final String model;
    private final RestClient http = RestClient.create();
    private final ObjectMapper json = new ObjectMapper();

    public AiSummaryService(@Value("${app.gemini.api-key:}") String apiKey,
                            @Value("${app.gemini.model:gemini-2.0-flash}") String model) {
        this.apiKey = apiKey;
        this.model = model;
    }

    public boolean isEnabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    public Summary summarise(Handoff h, VitalSign latest, int previousScore, List<String> missed) {
        if (isEnabled()) {
            try {
                return new Summary(callGemini(h), "Gemini");
            } catch (Exception e) {
                log.warn("Gemini summary failed, using built-in summary: {}", e.getMessage());
            }
        }
        int score = latest == null ? 0 : latest.getNews2Score();
        News2Calculator.Risk risk = latest == null ? News2Calculator.Risk.LOW : latest.getRisk();
        String text = SummaryWriter.summarise(h.getPatient().getName(), score, risk, previousScore, missed,
                h.getPendingList(), h.getPatient().getNotes());
        return new Summary(text, "Auto");
    }

    private String callGemini(Handoff h) throws Exception {
        String prompt = "You are helping a hospital nurse. Summarise this shift handoff for the incoming nurse in at most "
                + "three short sentences, most urgent point first, plain words, no headings.\n"
                + "Situation: " + h.getSituation() + "\nBackground: " + h.getBackground()
                + "\nAssessment: " + h.getAssessment() + "\nRecommendation: " + h.getRecommendation()
                + "\nPending tasks: " + String.join("; ", h.getPendingList());
        Map<String, Object> body = Map.of("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
        String reply = http.post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(String.class);
        JsonNode node = json.readTree(reply).path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (node.isMissingNode() || node.asText().isBlank()) throw new IllegalStateException("empty reply");
        return node.asText().strip();
    }
}
