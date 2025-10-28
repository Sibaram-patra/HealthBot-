package com.HackSih.HealthBot.service;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Pattern;

@Component
public class IntentClassifier {
    
    private final Map<Intent, List<Pattern>> intentPatterns;
    
    public enum Intent {
        GREETING,
        SYMPTOM_CHECK,
        MEDICINE_INFO,
        HEALTH_TIP,
        EMERGENCY,
        APPOINTMENT,
        GENERAL_HEALTH,
        GOODBYE,
        THANKS,
        UNKNOWN
    }
    
    public IntentClassifier() {
        intentPatterns = new HashMap<>();
        initializePatterns();
    }
    
    private void initializePatterns() {
        // Greeting patterns - MORE FLEXIBLE
        intentPatterns.put(Intent.GREETING, Arrays.asList(
            Pattern.compile("\\b(hi+|hello+|hey+|hii+|hiii+|helo+)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(good morning|good afternoon|good evening|good day)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(greetings|howdy|yo|sup|what's up|whats up)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("^(hi|hey|hello|hii|hiii)\\s*(there|bot|assistant)?\\s*$", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(start|begin)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Symptom check patterns
        intentPatterns.put(Intent.SYMPTOM_CHECK, Arrays.asList(
            Pattern.compile("\\b(i have|i am experiencing|i feel|i got|suffering from)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(symptom|symptoms|pain|ache|fever|cough|cold)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(not feeling well|feeling sick|unwell|ill)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(what (is|are) (the )?symptoms? (of|for))\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Medicine info patterns
        intentPatterns.put(Intent.MEDICINE_INFO, Arrays.asList(
            Pattern.compile("\\b(medicine|medication|drug|tablet|pill|capsule)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(paracetamol|ibuprofen|aspirin|antibiotic|cetirizine)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(how (to|do i) take|dosage|side effect)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(what medicine|which medicine)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Health tip patterns
        intentPatterns.put(Intent.HEALTH_TIP, Arrays.asList(
            Pattern.compile("\\b(health tip|healthy|wellness|advice|suggestion)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(how to (stay|keep|be) healthy)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(prevent|prevention|avoid)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(tip|tips)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Emergency patterns
        intentPatterns.put(Intent.EMERGENCY, Arrays.asList(
            Pattern.compile("\\b(emergency|urgent|critical|severe|serious)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(chest pain|heart attack|stroke|can't breathe|cannot breathe)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(unconscious|bleeding heavily|severe bleeding)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(help|urgent help)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Appointment patterns
        intentPatterns.put(Intent.APPOINTMENT, Arrays.asList(
            Pattern.compile("\\b(appointment|doctor|consult|visit|see a doctor)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(book|schedule|make an appointment)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(when should i see)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // General health patterns
        intentPatterns.put(Intent.GENERAL_HEALTH, Arrays.asList(
            Pattern.compile("\\b(what is|what are|tell me about|explain)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(disease|condition|illness|infection)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(how does|why does|can you explain)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Goodbye patterns
        intentPatterns.put(Intent.GOODBYE, Arrays.asList(
            Pattern.compile("\\b(bye|goodbye|see you|take care|exit|quit)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(that's all|thats all|no more questions)\\b", Pattern.CASE_INSENSITIVE)
        ));
        
        // Thanks patterns
        intentPatterns.put(Intent.THANKS, Arrays.asList(
            Pattern.compile("\\b(thank|thanks|appreciate|grateful)\\b", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\b(that helps|that helped|helpful)\\b", Pattern.CASE_INSENSITIVE)
        ));
    }
    
    public Intent classifyIntent(String message) {
        if (message == null || message.trim().isEmpty()) {
            return Intent.UNKNOWN;
        }
        
        String lowerMessage = message.toLowerCase().trim();
        
        // Check each intent's patterns
        for (Map.Entry<Intent, List<Pattern>> entry : intentPatterns.entrySet()) {
            for (Pattern pattern : entry.getValue()) {
                if (pattern.matcher(lowerMessage).find()) {
                    return entry.getKey();
                }
            }
        }
        
        return Intent.UNKNOWN;
    }
    
    public List<String> extractSymptoms(String message, Set<String> knownSymptoms) {
        List<String> foundSymptoms = new ArrayList<>();
        String lowerMessage = message.toLowerCase();
        
        for (String symptom : knownSymptoms) {
            if (lowerMessage.contains(symptom)) {
                foundSymptoms.add(symptom);
            }
        }
        
        return foundSymptoms;
    }
    
    public List<String> extractKeywords(String message) {
        // Remove common words and extract meaningful keywords
        String[] commonWords = {"i", "am", "have", "the", "a", "an", "is", "are", "was", "were", 
                                 "been", "being", "my", "me", "and", "or", "but", "in", "on", "at"};
        Set<String> stopWords = new HashSet<>(Arrays.asList(commonWords));
        
        String[] words = message.toLowerCase().split("\\s+");
        List<String> keywords = new ArrayList<>();
        
        for (String word : words) {
            word = word.replaceAll("[^a-zA-Z]", "");
            if (!word.isEmpty() && !stopWords.contains(word) && word.length() > 2) {
                keywords.add(word);
            }
        }
        
        return keywords;
    }
}