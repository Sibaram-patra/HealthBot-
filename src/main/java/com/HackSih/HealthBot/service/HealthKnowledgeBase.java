package com.HackSih.HealthBot.service;

import org.springframework.stereotype.Component;
import java.util.*;

@Component
public class HealthKnowledgeBase {
    
    private final Map<String, List<String>> symptomToDiseases;
    private final Map<String, DiseaseInfo> diseaseInfo;
    private final Map<String, String> medicineInfo;
    private final List<String> emergencySymptoms;
    private final List<String> healthTips;
    
    public HealthKnowledgeBase() {
        symptomToDiseases = new HashMap<>();
        diseaseInfo = new HashMap<>();
        medicineInfo = new HashMap<>();
        emergencySymptoms = new ArrayList<>();
        healthTips = new ArrayList<>();
        initializeKnowledgeBase();
    }
    
    private void initializeKnowledgeBase() {
        // Symptom to Disease mapping
        symptomToDiseases.put("fever", Arrays.asList("Common Cold", "Flu", "Malaria", "Typhoid", "COVID-19"));
        symptomToDiseases.put("cough", Arrays.asList("Common Cold", "Flu", "Bronchitis", "Pneumonia", "COVID-19"));
        symptomToDiseases.put("headache", Arrays.asList("Tension Headache", "Migraine", "Dehydration", "Flu", "High Blood Pressure"));
        symptomToDiseases.put("sore throat", Arrays.asList("Common Cold", "Tonsillitis", "Strep Throat", "Flu"));
        symptomToDiseases.put("runny nose", Arrays.asList("Common Cold", "Allergies", "Flu", "Sinusitis"));
        symptomToDiseases.put("body ache", Arrays.asList("Flu", "Viral Fever", "Muscle Strain", "Dengue"));
        symptomToDiseases.put("fatigue", Arrays.asList("Anemia", "Thyroid Problems", "Depression", "Chronic Fatigue Syndrome"));
        symptomToDiseases.put("nausea", Arrays.asList("Food Poisoning", "Gastritis", "Pregnancy", "Migraine"));
        symptomToDiseases.put("vomiting", Arrays.asList("Food Poisoning", "Gastroenteritis", "Appendicitis", "Migraine"));
        symptomToDiseases.put("diarrhea", Arrays.asList("Food Poisoning", "Gastroenteritis", "IBS", "Cholera"));
        symptomToDiseases.put("stomach pain", Arrays.asList("Gastritis", "Appendicitis", "Ulcer", "Food Poisoning"));
        symptomToDiseases.put("chest pain", Arrays.asList("Heart Attack", "Angina", "Acid Reflux", "Anxiety"));
        symptomToDiseases.put("shortness of breath", Arrays.asList("Asthma", "Pneumonia", "Heart Disease", "Anxiety"));
        symptomToDiseases.put("dizziness", Arrays.asList("Low Blood Pressure", "Dehydration", "Vertigo", "Anemia"));
        symptomToDiseases.put("skin rash", Arrays.asList("Allergies", "Eczema", "Psoriasis", "Measles", "Dengue"));
        
        // Disease Information
        diseaseInfo.put("Common Cold", new DiseaseInfo(
            "A viral infection of the upper respiratory tract",
            Arrays.asList("Rest", "Stay hydrated", "Use saline nasal drops", "Take vitamin C"),
            Arrays.asList("fever", "cough", "runny nose", "sore throat"),
            false
        ));
        
        diseaseInfo.put("Flu", new DiseaseInfo(
            "Influenza is a viral infection that attacks the respiratory system",
            Arrays.asList("Rest", "Drink plenty of fluids", "Take antiviral medication if prescribed", "Use fever reducers"),
            Arrays.asList("fever", "cough", "body ache", "headache", "fatigue"),
            false
        ));
        
        diseaseInfo.put("COVID-19", new DiseaseInfo(
            "A contagious respiratory illness caused by the SARS-CoV-2 virus",
            Arrays.asList("Isolate yourself", "Monitor oxygen levels", "Rest and stay hydrated", "Consult doctor immediately"),
            Arrays.asList("fever", "cough", "shortness of breath", "loss of taste or smell"),
            true
        ));
        
        diseaseInfo.put("Migraine", new DiseaseInfo(
            "A neurological condition characterized by intense headaches",
            Arrays.asList("Rest in a dark, quiet room", "Apply cold compress", "Stay hydrated", "Take prescribed pain relievers"),
            Arrays.asList("headache", "nausea", "sensitivity to light", "dizziness"),
            false
        ));
        
        diseaseInfo.put("Food Poisoning", new DiseaseInfo(
            "Illness caused by eating contaminated food",
            Arrays.asList("Stay hydrated with ORS", "Rest", "Eat bland foods", "Avoid dairy temporarily"),
            Arrays.asList("nausea", "vomiting", "diarrhea", "stomach pain"),
            false
        ));
        
        diseaseInfo.put("Gastritis", new DiseaseInfo(
            "Inflammation of the stomach lining",
            Arrays.asList("Avoid spicy foods", "Eat smaller meals", "Avoid alcohol", "Take antacids if needed"),
            Arrays.asList("stomach pain", "nausea", "bloating", "indigestion"),
            false
        ));
        
        diseaseInfo.put("Asthma", new DiseaseInfo(
            "A chronic respiratory condition causing airway inflammation",
            Arrays.asList("Use prescribed inhaler", "Avoid triggers", "Practice breathing exercises", "Keep rescue inhaler handy"),
            Arrays.asList("shortness of breath", "wheezing", "cough", "chest tightness"),
            true
        ));
        
        // Medicine Information
        medicineInfo.put("paracetamol", "Used for fever and pain relief. Dosage: 500-1000mg every 4-6 hours. Max: 4000mg/day. Take with food.");
        medicineInfo.put("ibuprofen", "Anti-inflammatory pain reliever. Dosage: 200-400mg every 4-6 hours. Take with food to avoid stomach upset.");
        medicineInfo.put("cetirizine", "Antihistamine for allergies. Dosage: 10mg once daily. May cause drowsiness.");
        medicineInfo.put("omeprazole", "Reduces stomach acid for gastritis/GERD. Dosage: 20mg once daily before breakfast.");
        medicineInfo.put("amoxicillin", "Antibiotic for bacterial infections. Must be prescribed by doctor. Complete full course.");
        medicineInfo.put("cough syrup", "For dry or wet cough. Follow label instructions. Avoid before driving if it causes drowsiness.");
        
        // Emergency Symptoms
        emergencySymptoms.addAll(Arrays.asList(
            "severe chest pain",
            "difficulty breathing",
            "sudden confusion",
            "loss of consciousness",
            "severe bleeding",
            "severe allergic reaction",
            "suspected heart attack",
            "suspected stroke",
            "high fever above 104°F",
            "severe abdominal pain"
        ));
        
        // Health Tips
        healthTips.addAll(Arrays.asList(
            "Drink at least 8 glasses of water daily to stay hydrated",
            "Get 7-9 hours of quality sleep each night",
            "Exercise for at least 30 minutes, 5 days a week",
            "Eat a balanced diet with fruits, vegetables, and whole grains",
            "Wash your hands regularly to prevent infections",
            "Practice stress management through meditation or yoga",
            "Get regular health checkups and screenings",
            "Limit alcohol consumption and avoid smoking",
            "Maintain a healthy weight through diet and exercise",
            "Stay up to date with vaccinations"
        ));
    }
    
    public List<String> getDiseasesForSymptom(String symptom) {
        return symptomToDiseases.getOrDefault(symptom.toLowerCase(), new ArrayList<>());
    }
    
    public DiseaseInfo getDiseaseInfo(String disease) {
        return diseaseInfo.get(disease);
    }
    
    public String getMedicineInfo(String medicine) {
        return medicineInfo.getOrDefault(medicine.toLowerCase(), 
            "I don't have information about this medicine. Please consult a doctor or pharmacist.");
    }
    
    public boolean isEmergency(String text) {
        String lowerText = text.toLowerCase();
        return emergencySymptoms.stream().anyMatch(lowerText::contains);
    }
    
    public String getRandomHealthTip() {
        Random random = new Random();
        return healthTips.get(random.nextInt(healthTips.size()));
    }
    
    public Set<String> getAllSymptoms() {
        return symptomToDiseases.keySet();
    }
    
    // Inner class for disease information
    public static class DiseaseInfo {
        private final String description;
        private final List<String> remedies;
        private final List<String> symptoms;
        private final boolean requiresDoctorVisit;
        
        public DiseaseInfo(String description, List<String> remedies, List<String> symptoms, boolean requiresDoctorVisit) {
            this.description = description;
            this.remedies = remedies;
            this.symptoms = symptoms;
            this.requiresDoctorVisit = requiresDoctorVisit;
        }
        
        public String getDescription() { return description; }
        public List<String> getRemedies() { return remedies; }
        public List<String> getSymptoms() { return symptoms; }
        public boolean requiresDoctorVisit() { return requiresDoctorVisit; }
    }
}