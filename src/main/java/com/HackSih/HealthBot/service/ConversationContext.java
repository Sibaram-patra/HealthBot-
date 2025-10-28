package com.HackSih.HealthBot.service;

import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ConversationContext {
    
    private final Map<String, UserContext> sessions;
    
    public ConversationContext() {
        this.sessions = new ConcurrentHashMap<>();
    }
    
    public UserContext getOrCreateContext(String sessionId) {
        return sessions.computeIfAbsent(sessionId, k -> new UserContext());
    }
    
    public void clearContext(String sessionId) {
        sessions.remove(sessionId);
    }
    
    public void clearAllContexts() {
        sessions.clear();
    }
    
    public static class UserContext {
        private String userName;
        private final List<String> reportedSymptoms;
        private String lastIntent;
        private String lastTopic;
        private final Map<String, Object> attributes;
        private int messageCount;
        private long lastInteractionTime;
        
        public UserContext() {
            this.reportedSymptoms = new ArrayList<>();
            this.attributes = new HashMap<>();
            this.messageCount = 0;
            this.lastInteractionTime = System.currentTimeMillis();
        }
        
        public void addSymptom(String symptom) {
            if (!reportedSymptoms.contains(symptom)) {
                reportedSymptoms.add(symptom);
            }
        }
        
        public void addSymptoms(List<String> symptoms) {
            for (String symptom : symptoms) {
                addSymptom(symptom);
            }
        }
        
        public List<String> getReportedSymptoms() {
            return new ArrayList<>(reportedSymptoms);
        }
        
        public void clearSymptoms() {
            reportedSymptoms.clear();
        }
        
        public boolean hasSymptoms() {
            return !reportedSymptoms.isEmpty();
        }
        
        public void setAttribute(String key, Object value) {
            attributes.put(key, value);
        }
        
        public Object getAttribute(String key) {
            return attributes.get(key);
        }
        
        public void incrementMessageCount() {
            this.messageCount++;
        }
        
        public void updateLastInteractionTime() {
            this.lastInteractionTime = System.currentTimeMillis();
        }
        
        public long getTimeSinceLastInteraction() {
            return System.currentTimeMillis() - lastInteractionTime;
        }
        
        // Getters and Setters
        public String getUserName() {
            return userName;
        }
        
        public void setUserName(String userName) {
            this.userName = userName;
        }
        
        public String getLastIntent() {
            return lastIntent;
        }
        
        public void setLastIntent(String lastIntent) {
            this.lastIntent = lastIntent;
        }
        
        public String getLastTopic() {
            return lastTopic;
        }
        
        public void setLastTopic(String lastTopic) {
            this.lastTopic = lastTopic;
        }
        
        public int getMessageCount() {
            return messageCount;
        }
        
        public long getLastInteractionTime() {
            return lastInteractionTime;
        }
    }
}