package com.HackSih.HealthBot.service;

import com.HackSih.HealthBot.model.Message;
import com.HackSih.HealthBot.model.User;
import com.HackSih.HealthBot.repository.MessageRepository;
import com.HackSih.HealthBot.repository.UserRepository;
import com.HackSih.HealthBot.service.ConversationContext.UserContext;
import com.HackSih.HealthBot.service.HealthKnowledgeBase.DiseaseInfo;
import com.HackSih.HealthBot.service.IntentClassifier.Intent;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ChatService {
    
    private final HealthKnowledgeBase knowledgeBase;
    private final IntentClassifier intentClassifier;
    private final ConversationContext conversationContext;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    
    public ChatService(HealthKnowledgeBase knowledgeBase, 
                      IntentClassifier intentClassifier,
                      ConversationContext conversationContext,
                      MessageRepository messageRepository,
                      UserRepository userRepository) {
        this.knowledgeBase = knowledgeBase;
        this.intentClassifier = intentClassifier;
        this.conversationContext = conversationContext;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }
    
    public String handleMessage(String sessionId, String userMessage) {
        // Get or create user context
        UserContext context = conversationContext.getOrCreateContext(sessionId);
        context.incrementMessageCount();
        context.updateLastInteractionTime();
        
        // Save user message
        saveMessage(sessionId, "user", userMessage);
        
        // Classify intent
        Intent intent = intentClassifier.classifyIntent(userMessage);
        context.setLastIntent(intent.name());
        
        // Generate response based on intent
        String botResponse = generateResponse(userMessage, intent, context);
        
        // Save bot response
        saveMessage(sessionId, "bot", botResponse);
        
        return botResponse;
    }
    
    private String generateResponse(String message, Intent intent, UserContext context) {
        // Check for emergency first
        if (knowledgeBase.isEmergency(message) || intent == Intent.EMERGENCY) {
            return handleEmergency();
        }
        
        switch (intent) {
            case GREETING:
                return handleGreeting(context);
                
            case SYMPTOM_CHECK:
                return handleSymptomCheck(message, context);
                
            case MEDICINE_INFO:
                return handleMedicineInfo(message);
                
            case HEALTH_TIP:
                return handleHealthTip();
                
            case APPOINTMENT:
                return handleAppointment(context);
                
            case GENERAL_HEALTH:
                return handleGeneralHealth(message);
                
            case GOODBYE:
                return handleGoodbye(context);
                
            case THANKS:
                return handleThanks();
                
            default:
                return handleUnknown(message, context);
        }
    }
    
    private String handleGreeting(UserContext context) {
        String greeting = "Hello! I'm your Health Assistant Bot. 👋\n\n";
        
        if (context.getMessageCount() == 1) {
            greeting += "I'm here to help you with:\n" +
                       "• Symptom checking\n" +
                       "• Medicine information\n" +
                       "• Health tips\n" +
                       "• General health advice\n\n" +
                       "How can I help you today?";
        } else {
            greeting += "How can I assist you today?";
        }
        
        return greeting;
    }
    
    private String handleSymptomCheck(String message, UserContext context) {
        // Extract symptoms from message
        List<String> symptoms = intentClassifier.extractSymptoms(message, knowledgeBase.getAllSymptoms());
        
        if (symptoms.isEmpty()) {
            return "I understand you're not feeling well. Could you please describe your symptoms more specifically? " +
                   "For example: fever, cough, headache, stomach pain, etc.";
        }
        
        // Add symptoms to context
        context.addSymptoms(symptoms);
        
        // Find possible diseases
        Map<String, Integer> diseaseScores = new HashMap<>();
        
        for (String symptom : symptoms) {
            List<String> diseases = knowledgeBase.getDiseasesForSymptom(symptom);
            for (String disease : diseases) {
                diseaseScores.put(disease, diseaseScores.getOrDefault(disease, 0) + 1);
            }
        }
        
        if (diseaseScores.isEmpty()) {
            return "I couldn't find specific information about these symptoms. " +
                   "I recommend consulting a doctor for proper diagnosis.";
        }
        
        // Sort diseases by score
        List<Map.Entry<String, Integer>> sortedDiseases = diseaseScores.entrySet()
            .stream()
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(3)
            .collect(Collectors.toList());
        
        StringBuilder response = new StringBuilder();
        response.append("Based on your symptoms (").append(String.join(", ", symptoms)).append("), ");
        response.append("here are some possible conditions:\n\n");
        
        for (int i = 0; i < sortedDiseases.size(); i++) {
            String disease = sortedDiseases.get(i).getKey();
            DiseaseInfo info = knowledgeBase.getDiseaseInfo(disease);
            
            response.append((i + 1)).append(". **").append(disease).append("**\n");
            
            if (info != null) {
                response.append("   ").append(info.getDescription()).append("\n");
                response.append("   Remedies:\n");
                for (String remedy : info.getRemedies()) {
                    response.append("   • ").append(remedy).append("\n");
                }
                
                if (info.requiresDoctorVisit()) {
                    response.append("   ⚠️ **Please consult a doctor for this condition.**\n");
                }
            }
            response.append("\n");
        }
        
        response.append("**Disclaimer:** This is not a medical diagnosis. Please consult a healthcare professional for accurate diagnosis and treatment.");
        
        return response.toString();
    }
    
    private String handleMedicineInfo(String message) {
        List<String> keywords = intentClassifier.extractKeywords(message);
        
        // Common medicine names to check
        String[] medicines = {"paracetamol", "ibuprofen", "cetirizine", "omeprazole", "amoxicillin"};
        
        for (String medicine : medicines) {
            if (message.toLowerCase().contains(medicine)) {
                String info = knowledgeBase.getMedicineInfo(medicine);
                return "**" + medicine.toUpperCase() + "**\n\n" + info + 
                       "\n\n⚠️ **Always consult a doctor or pharmacist before taking any medication.**";
            }
        }
        
        return "I can provide information about common medicines like:\n" +
               "• Paracetamol (for fever and pain)\n" +
               "• Ibuprofen (for pain and inflammation)\n" +
               "• Cetirizine (for allergies)\n" +
               "• Omeprazole (for acidity)\n\n" +
               "Which medicine would you like to know about?\n\n" +
               "⚠️ **Note:** Always consult a healthcare professional before taking any medication.";
    }
    
    private String handleHealthTip() {
        String tip = knowledgeBase.getRandomHealthTip();
        return "💡 **Health Tip:**\n\n" + tip + "\n\n" +
               "Would you like another health tip or have any health questions?";
    }
    
    private String handleEmergency() {
        return "🚨 **EMERGENCY ALERT** 🚨\n\n" +
               "This sounds like a medical emergency!\n\n" +
               "**Please do the following immediately:**\n" +
               "1. Call emergency services (108/102 in India)\n" +
               "2. Go to the nearest hospital emergency room\n" +
               "3. If someone is with you, ask them for help\n\n" +
               "DO NOT wait or try to treat this yourself.\n\n" +
               "For chest pain/heart attack: Call 108 immediately\n" +
               "For severe bleeding: Apply pressure and seek emergency care\n" +
               "For difficulty breathing: Go to ER immediately";
    }
    
    private String handleAppointment(UserContext context) {
        StringBuilder response = new StringBuilder();
        response.append("📅 **Doctor Consultation Advice**\n\n");
        
        if (context.hasSymptoms()) {
            response.append("Based on your symptoms (")
                    .append(String.join(", ", context.getReportedSymptoms()))
                    .append("), I recommend seeing a doctor.\n\n");
        }
        
        response.append("**When to see a doctor:**\n");
        response.append("• Symptoms persist for more than 3-5 days\n");
        response.append("• High fever (above 103°F/39.4°C)\n");
        response.append("• Severe pain or discomfort\n");
        response.append("• Symptoms are getting worse\n");
        response.append("• You have underlying health conditions\n\n");
        response.append("**Types of doctors:**\n");
        response.append("• General Physician - for common illnesses\n");
        response.append("• ENT Specialist - for ear, nose, throat issues\n");
        response.append("• Gastroenterologist - for stomach/digestive issues\n");
        response.append("• Cardiologist - for heart-related issues\n\n");
        response.append("You can book appointments through:\n");
        response.append("• Practo, PharmEasy, or other health apps\n");
        response.append("• Direct hospital contact\n");
        response.append("• Your local clinic");
        
        return response.toString();
    }
    
    private String handleGeneralHealth(String message) {
        String lowerMessage = message.toLowerCase();
        
        // Check for common health topics
        if (lowerMessage.contains("diabetes")) {
            return "**Diabetes** is a condition where blood sugar levels are too high.\n\n" +
                   "**Prevention tips:**\n" +
                   "• Maintain healthy weight\n" +
                   "• Exercise regularly\n" +
                   "• Eat balanced diet\n" +
                   "• Limit sugar intake\n" +
                   "• Get regular checkups\n\n" +
                   "If you have diabetes concerns, please consult a doctor.";
        } else if (lowerMessage.contains("blood pressure") || lowerMessage.contains("hypertension")) {
            return "**High Blood Pressure (Hypertension)** can lead to serious health issues.\n\n" +
                   "**Management tips:**\n" +
                   "• Reduce salt intake\n" +
                   "• Exercise regularly\n" +
                   "• Maintain healthy weight\n" +
                   "• Limit alcohol\n" +
                   "• Manage stress\n" +
                   "• Monitor BP regularly\n\n" +
                   "Consult a doctor for proper diagnosis and treatment.";
        } else if (lowerMessage.contains("diet") || lowerMessage.contains("nutrition")) {
            return "**Healthy Diet Tips:**\n\n" +
                   "• Eat plenty of fruits and vegetables (5 servings/day)\n" +
                   "• Choose whole grains over refined grains\n" +
                   "• Include lean proteins (fish, chicken, legumes)\n" +
                   "• Limit processed foods and sugar\n" +
                   "• Stay hydrated (8 glasses of water/day)\n" +
                   "• Eat smaller, frequent meals\n" +
                   "• Include healthy fats (nuts, olive oil)\n\n" +
                   "Would you like specific dietary advice?";
        } else if (lowerMessage.contains("exercise") || lowerMessage.contains("workout")) {
            return "**Exercise Recommendations:**\n\n" +
                   "• Adults: 150 minutes moderate activity/week\n" +
                   "• Include cardio (walking, running, cycling)\n" +
                   "• Add strength training 2-3 times/week\n" +
                   "• Try yoga or stretching for flexibility\n" +
                   "• Start slowly and increase gradually\n" +
                   "• Stay consistent\n\n" +
                   "Always consult a doctor before starting a new exercise program.";
        }
        
        return "I can help you with information about common health topics like:\n" +
               "• Diseases and conditions\n" +
               "• Symptoms and treatments\n" +
               "• Diet and nutrition\n" +
               "• Exercise and fitness\n" +
               "• Preventive care\n\n" +
               "What specific health topic would you like to know about?";
    }
    
    private String handleGoodbye(UserContext context) {
        String response = "Thank you for using Health Assistant! Take care of your health. 👋\n\n";
        
        if (context.hasSymptoms()) {
            response += "Remember: If your symptoms persist or worsen, please consult a healthcare professional.\n\n";
        }
        
        response += "Stay healthy and feel free to chat with me anytime!";
        
        // Clear context after goodbye
        context.clearSymptoms();
        
        return response;
    }
    
    private String handleThanks() {
        return "You're welcome! I'm glad I could help. 😊\n\n" +
               "Is there anything else you'd like to know about your health?";
    }
    
    private String handleUnknown(String message, UserContext context) {
        // Try to extract symptoms anyway
        List<String> symptoms = intentClassifier.extractSymptoms(message, knowledgeBase.getAllSymptoms());
        
        if (!symptoms.isEmpty()) {
            return handleSymptomCheck(message, context);
        }
        
        return "I'm not sure I understand. I can help you with:\n\n" +
               "• **Symptom checking** - Tell me what symptoms you're experiencing\n" +
               "• **Medicine information** - Ask about common medicines\n" +
               "• **Health tips** - Get daily health advice\n" +
               "• **General health** - Ask about diseases, diet, exercise\n\n" +
               "How can I assist you today?";
    }
    
    private void saveMessage(String sessionId, String sender, String content) {
        try {
            Message message = new Message();
            message.setSender(sender);
            message.setContent(content);
            message.setTimestamp(LocalDateTime.now());
            
            // Try to find or create user by sessionId (using sessionId as phone for now)
            User user = userRepository.findByPhoneNumber(sessionId);
            if (user == null) {
                user = new User();
                user.setPhoneNumber(sessionId);
                user.setName("User_" + sessionId.substring(0, Math.min(8, sessionId.length())));
                user = userRepository.save(user);
            }
            
            message.setUser(user);
            messageRepository.save(message);
        } catch (Exception e) {
            // Log error but don't fail the request
            System.err.println("Error saving message: " + e.getMessage());
        }
    }
}