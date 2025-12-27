package com.healthcare.chatbot.service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.chatbot.model.ChatResponse;

@RestController
@RequestMapping("/api/chatbot")
@CrossOrigin(origins = "*")
public class ChatbotService {

    private static final Set<String> VALID_GENDERS = Set.of("male", "female");
    private static final Set<String> VALID_AGES = Set.of("kid", "minor", "adult");
    private static final Set<String> VALID_DISEASES = Set.of("fever", "cold", "headache", 
    "cough", "muscle pain", "injuries", "dengue", 
"malaria", "typhoid", "chikungunya", "stomach pain", "body pains", "asthma", 
"back pain","joint pain","ear infection","rashes","allergies","stress","depression",
"heart disease", "stroke", "influenza", "hepatitis", 
"chickenpox", "mumps", "covid-19", "lyme disease", "food poison", "gastritis",
"hypertension", "diabetes", "migraine", "gout", "psoriasis", "eczema", "acne","fungal infections",  
"kidney stones", "chronic kidney disease","bladder infection","overactive bladder", "lupus",  
"breast cancer","colon cancer", "prostate cancer","leukemia", "lymphoma", "hiv", "rubella", "cholera",
"whooping cough", "rabies", "ebola", "zika virus", "sinusitis",  
"lung cancer","emphysema", "tonsils", "sore throat",  
"high blood pressure", "heart attack","pericarditis", "endocarditis",  "multiple sclerosis",  
"dementia", "brain tumor", "cerebral palsy",   
"brain abscess", "concussion", "seizure disorders", 
"peptic ulcers", "liver cirrhosis", "fatty liver disease","appendicitis","pancreatitis", 
"obesity", "acromegaly","arthritis", "muscular dystrophy", "rickets");

    private static final Set<String> VALID_SEVERITIES = Set.of("mild", "moderate", "severe");

    public static Set<String> getVALID_DISEASES() {
        return VALID_DISEASES;
    }
    @PostMapping("/getAdvice")
public ChatResponse getAdvice(@RequestBody Map<String, String> userInput) {
    // ✅ Only check needHelp at the very start
    if (userInput.containsKey("needHelp")) {
        String needHelp = userInput.getOrDefault("needHelp", "").trim().toLowerCase();
        if (!needHelp.equals("yes") && !needHelp.equals("no")) {
            return new ChatResponse("Invalid input! Please type 'Yes' or 'No' to continue.", "", "", "", "", "Need help?");
        }
        if (needHelp.equals("no")) {
            return new ChatResponse("Thank you for using AI Healthcare Chatbot! Stay healthy! 😊", "", "", "", "", "Goodbye!");
        }
        userInput.remove("needHelp"); // 🔹 Remove "needHelp" after checking it
    }

    // ✅ Now process gender, age, disease, etc. without interference from "needHelp"
    String gender = userInput.getOrDefault("gender", "").trim().toLowerCase();
    String age = userInput.getOrDefault("age", "").trim().toLowerCase();
    String disease = userInput.getOrDefault("disease", "").trim().toLowerCase();
    String sinceStr = userInput.getOrDefault("since", "0").trim();
    String severity = userInput.getOrDefault("severity", "").trim().toLowerCase();

    // ✅ Validate inputs properly
    if (!VALID_GENDERS.contains(gender)) {
        return new ChatResponse("Invalid gender! Please enter 'Male' or 'Female'.", "", "", "", "", "Try again?");
    }
    if (!VALID_AGES.contains(age)) {
        return new ChatResponse("Invalid age group! Please enter 'Kid', 'Minor', or 'Adult'.", "", "", "", "", "Try again?");
    }
    if (!VALID_DISEASES.contains(disease)) {
        return new ChatResponse("Invalid disease! Please choose from Fever, Cold, Headache, Cough, Muscle Pain, Stomach Pain.", "", "", "", "", "Need help?");
    }
    if (!VALID_SEVERITIES.contains(severity)) {
        return new ChatResponse("Invalid severity! Please enter 'Mild', 'Moderate', or 'Severe'.", "", "", "", "", "Try again?");
    }

    // ✅ Validate number of days properly
    int since;
    try {
        since = Integer.parseInt(sinceStr);
        if (since < 1) {
            return new ChatResponse("Invalid duration! Please enter a positive number for the number of days you've been sick.", "", "", "", "", "Try again?");
        }
    } catch (NumberFormatException e) {
        return new ChatResponse("Invalid duration! Please enter a valid number for the number of days you've been sick.", "", "", "", "", "Try again?");
    }

    // ✅ Generate correct responses
    String advice = getMedicalAdvice(gender, age, disease, since, severity);
    String precautions = getPrecautions(disease, gender, age);
    String foods = getRecommendedFoods(disease);

    return new ChatResponse(advice, precautions, foods, disease, severity, "Do you need any more help? (Yes/No)");
}
    //         if (since < 0) {
    private String getMedicalAdvice(String gender, String age, String disease, int since, String severity) {
    Map<String, Map<String, String>> adviceMap = new HashMap<>();

adviceMap.put("fever", Map.of( 
    "mild", "Take rest, drink warm fluids, stay hydrated.\nTablet: Paracetamol (if needed).",
    "moderate", "Monitor temperature, take fever reducers, avoid cold exposure.\nTablet: Ibuprofen. ",
    "severe", "Seek medical help if fever persists for more than 3 days."
));  

adviceMap.put("cold", Map.of(
    "mild", "Drink warm fluids, rest well, use steam inhalation.\nTablet: Cetirizine .",
    "moderate", "Take vitamin C supplements, use a nasal spray, avoid cold drinks.\nTablet: Levocetirizine 5mg.",
    "severe", "Consult a doctor if symptoms persist or worsen."
));  

adviceMap.put("cough", Map.of(
    "mild", "Drink honey with warm water, avoid cold foods.\nTablet: Dextromethorphan lozenges.",
    "moderate", "Use cough syrup, take warm herbal tea, rest your voice.\nTablet: Bromhexine.",
    "severe", "Seek medical attention if coughing persists for more than 2 weeks."
));  

adviceMap.put("back pain", Map.of(
    "mild", "Maintain good posture, do gentle stretching, apply a warm compress.\nTablet: Acetaminophen .",
    "moderate", "Use pain relief ointments, do low-impact exercises, avoid heavy lifting.\nTablet: Ibuprofen .",
    "severe", "Consult a doctor if pain persists or worsens, consider physiotherapy."
));

adviceMap.put("joint pain", Map.of(
    "mild", "Stay active with light exercises, apply a warm or cold compress.\nTablet: Acetaminophen .",
    "moderate", "Take over-the-counter pain relievers, avoid excessive strain on joints.\nTablet: Naproxen .",
    "severe", "Seek medical advice for persistent pain or swelling; consider specialist consultation."
));

adviceMap.put("ear infection", Map.of(
    "mild", "Apply a warm compress, avoid inserting objects into the ear.\nTablet: Paracetamol  (for pain).",
    "moderate", "Take prescribed antibiotics if necessary, keep the ear dry.\nTablet: Amoxicillin .",
    "severe", "Visit a doctor if pain is intense, hearing loss occurs, or symptoms persist."
));

adviceMap.put("rashes", Map.of(
    "mild", "Keep the skin moisturized, avoid irritants like harsh soaps.\nTablet: Cetirizine 10mg.",
    "moderate", "Use antihistamine creams, apply aloe vera for soothing relief.\nTablet: Loratadine 10mg.",
    "severe", "Seek medical advice if the rash spreads, causes pain, or has blisters."
));

adviceMap.put("allergies", Map.of(
    "mild", "Avoid known allergens, use a saline rinse for nasal relief.\nTablet: Cetirizine 10mg.",
    "moderate", "Take antihistamines, stay indoors during high pollen seasons.\nTablet: Fexofenadine 120mg.",
    "severe", "Seek medical help for difficulty breathing or severe allergic reactions."
));

adviceMap.put("stress", Map.of(
    "mild", "Practice deep breathing exercises, take short breaks to relax.\nTablet: Ashwagandha supplement.",
    "moderate", "Engage in meditation, exercise, or talk to a friend for support.\nTablet: Alprazolam 0.25mg (if prescribed).",
    "severe", "Consider professional counseling if stress is overwhelming and persistent."
));

adviceMap.put("depression", Map.of(
    "mild", "Stay physically active, maintain a routine, connect with loved ones.\nTablet: St. John’s Wort supplement.",
    "moderate", "Try mindfulness techniques, get enough sleep, seek social support.\nTablet: Fluoxetine 10mg (if prescribed).",
    "severe", "Consult a mental health professional if symptoms persist or worsen."
));

adviceMap.put("muscle pain", Map.of(
    "mild", "Apply a warm compress, do light stretching.\nTablet: Paracetamol .",
    "moderate", "Use pain relievers, get a massage, rest the affected area.\nTablet: Diclofenac .",
    "severe", "See a doctor if pain is intense and persistent."
));  

adviceMap.put("injuries", Map.of(
    "mild", "Clean the wound, apply antiseptic.\nTablet: Ibuprofen  (for pain).",
    "moderate", "Keep the wound covered, apply ice for swelling, monitor for infection.\nTablet: Amoxicillin (if needed).",
    "severe", "Seek immediate medical help for deep cuts or fractures."
));  

adviceMap.put("dengue", Map.of(
    "mild", "Drink plenty of fluids, rest well.\nTablet: Paracetamol (for fever, avoid aspirin).",
    "moderate", "Take paracetamol for fever, avoid aspirin, monitor platelet count.\nTablet: Carica Papaya extract.",
    "severe", "Seek urgent medical care if there is bleeding or severe dehydration."
));  

adviceMap.put("typhoid", Map.of(
    "mild", "Eat light food, drink boiled water, take rest.\nTablet: Paracetamol (for fever).",
    "moderate", "Take antibiotics as prescribed, maintain hygiene, avoid outside food.\nTablet: Ciprofloxacin 500mg.",
    "severe", "Hospitalization is required for severe dehydration and complications."
));
adviceMap.put("hiv", Map.of(
    "mild", "Maintain a healthy lifestyle and take prescribed medications regularly.\nTablet: Antiretroviral therapy (ART)",
    "moderate", "Monitor CD4 counts and consult a doctor for antiviral therapy.\nTablet: Tenofovir, Lamivudine",
    "severe", "Seek immediate medical care if experiencing severe infections or complications."
));

adviceMap.put("chickenpox", Map.of(
    "mild", "Use calamine lotion to soothe itching and take lukewarm baths.\nTablet: Paracetamol",
    "moderate", "Avoid scratching to prevent scarring and secondary infections.\nTablet: Antihistamines",
    "severe", "Seek medical care if blisters become infected or fever persists."
));

adviceMap.put("mumps", Map.of(
    "mild", "Apply warm or cold compresses to swollen glands and rest well.\nTablet: Ibuprofen",
    "moderate", "Drink plenty of fluids and avoid acidic foods to reduce discomfort.\nTablet: Acetaminophen",
    "severe", "Consult a doctor if experiencing severe swelling or complications."
));

adviceMap.put("whooping cough", Map.of(
    "mild", "Drink warm fluids and use a humidifier to ease coughing.\nTablet: Cough suppressants",
    "moderate", "Take prescribed antibiotics and monitor for breathing difficulties.\nTablet: Azithromycin",
    "severe", "Seek emergency care if experiencing prolonged coughing fits or respiratory distress."
));

adviceMap.put("rabies", Map.of(
    "mild", "Clean the wound immediately with soap and water.\nTablet: No specific tablet, immediate vaccine required",
    "moderate", "Seek medical care for post-exposure vaccination.\nTablet: Rabies immunoglobulin",
    "severe", "Emergency medical care is required for neurological symptoms."
));

adviceMap.put("ebola", Map.of(
    "mild", "Isolate yourself and monitor for fever and flu-like symptoms.\nTablet: Rehydration salts",
    "moderate", "Seek medical attention for persistent fever and dehydration.\nTablet: Pain relievers (Paracetamol)",
    "severe", "Immediate hospitalization is required for severe hemorrhagic symptoms."
));

adviceMap.put("zika virus", Map.of(
    "mild", "Rest, stay hydrated, and use pain relievers as needed.\nTablet: Acetaminophen",
    "moderate", "Monitor for joint pain and rash, and consult a doctor if symptoms persist.\nTablet: Ibuprofen",
    "severe", "Pregnant women should seek medical advice due to risks to the baby."
));

adviceMap.put("sinusitis", Map.of(
    "mild", "Use saline nasal sprays and steam inhalation for relief.\nTablet: Antihistamines",
    "moderate", "Take decongestants and pain relievers if symptoms persist.\nTablet: Ibuprofen, Pseudoephedrine",
    "severe", "Consult a doctor if symptoms last longer than 10 days or worsen."
));

adviceMap.put("tonsils", Map.of(
    "mild", "Gargle with warm salt water and drink warm fluids.\nTablet: Paracetamol",
    "moderate", "Take prescribed antibiotics for bacterial infections.\nTablet: Amoxicillin",
    "severe", "Consult a doctor if difficulty breathing or swallowing occurs."
));

adviceMap.put("high blood pressure", Map.of(
    "mild", "Follow a low-sodium diet and engage in regular exercise.\nTablet: Lifestyle changes recommended",
    "moderate", "Monitor blood pressure and take prescribed medications.\nTablet: Amlodipine, Losartan",
    "severe", "Seek immediate medical care if experiencing severe headache or chest pain."
));

adviceMap.put("peptic ulcers", Map.of(
    "mild", "Avoid spicy foods and take antacids if needed.\nTablet: Antacids",
    "moderate", "Follow prescribed treatments and reduce stress.\nTablet: Omeprazole, Ranitidine",
    "severe", "Seek medical care if experiencing severe stomach pain or bleeding."
));

adviceMap.put("liver cirrhosis", Map.of(
    "mild", "Limit alcohol intake and eat a liver-friendly diet.\nTablet: Vitamin supplements",
    "moderate", "Monitor liver function and take prescribed medications.\nTablet: Diuretics (Spironolactone)",
    "severe", "Seek immediate care if experiencing jaundice or severe fluid retention."
));
adviceMap.put("pancreatitis", Map.of(
    "mild", "Avoid alcohol and follow a low-fat diet.\nTablet: Pancreatin",
    "moderate", "Take prescribed enzyme supplements and stay hydrated.\nTablet: Pancreatin",
    "severe", "Seek emergency care if experiencing severe abdominal pain."
));

adviceMap.put("emphysema", Map.of(
    "mild", "Avoid smoking and pollution.\nTablet: Salbutamol",
    "moderate", "Follow pulmonary rehabilitation and prescribed medications.\nTablet: Salbutamol",
    "severe", "Seek medical care for oxygen therapy or lung surgery if require."
));

adviceMap.put("heart attack", Map.of(
    "mild", "Manage stress and follow a heart-healthy lifestyle.\nTablet: Aspirin",
    "moderate", "Take prescribed heart medications and attend cardiac rehab.\nTablet: Aspirin",
    "severe", "Seek emergency medical care for chest pain or discomfort."
));

adviceMap.put("pericarditis", Map.of(
    "mild", "Rest and avoid strenuous activity.\nTablet: Ibuprofen",
    "moderate", "Take prescribed anti-inflammatory medications.\nTablet: Ibuprofen",
    "severe", "Seek medical attention if chest pain worsens."
));

adviceMap.put("endocarditis", Map.of(
    "mild", "Maintain good oral hygiene and avoid infections.\nTablet: Amoxicillin",
    "moderate", "Follow prescribed antibiotic treatments.\nTablet: Amoxicillin",
    "severe", "Seek immediate medical care for fever and heart-related symptoms."
));

adviceMap.put("cerebral palsy", Map.of(
    "mild", "Engage in physical therapy and maintain mobility.\nTablet: Baclofen",
    "moderate", "Use assistive devices and follow prescribed medications.\nTablet: Baclofen",
    "severe", "Seek specialized care for severe mobility or speech difficulties."
));

adviceMap.put("brain abscess", Map.of(
    "mild", "Monitor for symptoms and maintain good hygiene.\nTablet: Metronidazole",
    "moderate", "Take prescribed antibiotics and attend regular medical checkups.\nTablet: Metronidazole",
    "severe", "Seek emergency medical treatment for severe pain or neurological symptoms."
));

adviceMap.put("concussion", Map.of(
    "mild", "Rest, avoid screens, and monitor for symptoms.\nTablet: Acetaminophen",
    "moderate", "Follow prescribed medications and avoid physical exertion.\nTablet: Ibuprofen",
    "severe", "Seek medical attention for persistent headache or memory loss."
));

adviceMap.put("seizure disorders", Map.of(
    "mild", "Avoid triggers like stress and flashing lights.\nTablet: Magnesium sulfate",
    "moderate", "Take prescribed anti-seizure medications regularly.\nTablet: Diazepam",
    "severe", "Seek emergency care if seizures last longer than five minutes."
));

adviceMap.put("fatty liver disease", Map.of(
    "mild", "Maintain a healthy weight and avoid excessive alcohol intake.\nTablet: Vitamin E",
    "moderate", "Follow prescribed treatments and adopt a balanced diet.\nTablet: Ursodeoxycholic acid",
    "severe", "Seek medical attention if symptoms like fatigue or pain persist."
));

adviceMap.put("appendicitis", Map.of(
    "mild", "Monitor symptoms and avoid heavy meals.\nTablet: Paracetamol",
    "moderate", "Seek medical attention for persistent pain.\nTablet: Cefuroxime",
    "severe", "Emergency surgery may be required."
));

adviceMap.put("diabetes", Map.of(
    "mild", "Monitor blood sugar levels and eat a low-carb diet.\nTablet: Metformin",
    "moderate", "Take prescribed medication, exercise regularly, and avoid sugary foods..\nTablet: Insulin",
    "severe", "Seek medical help for uncontrolled blood sugar or complications"
));

adviceMap.put("dementia", Map.of(
    "mild", "Engage in cognitive exercises and maintain social connections.\nTablet: Donepezil",
    "moderate", "Take prescribed medications and follow a structured routine.\nTablet: Memantine",
    "severe", "Seek specialized care for memory loss and behavioral changes."
));

adviceMap.put("covid-19", Map.of(
    "mild", "Rest at home, drink fluids, and monitor symptoms.\nTablet: Paracetamol",
    "moderate", "Take prescribed antiviral medication, isolate, and use oxygen therapy if needed.\nTablet: Remdesivir",
    "severe", "Seek emergency care if experiencing severe breathlessness."
));

adviceMap.put("migraine", Map.of(
    "mild", "Rest in a dark room, avoid bright lights, and apply a cold compress.\nTablet: Ibuprofen",
    "moderate", "Take prescribed pain relievers, manage stress, and maintain a regular sleep pattern.\nTablet: Sumatriptan",
    "severe", "Seek medical help if migraines are frequent and disabling."
));

adviceMap.put("rickets", Map.of(
    "mild", "Increase vitamin D and calcium intake through diet and sunlight exposure.\nTablet: Cholecalciferol",
    "moderate", "Follow prescribed calcium and vitamin D supplements.\nTablet: Ergocalciferol",
    "severe", "Seek medical care if severe bone deformities develop."
));

adviceMap.put("acne", Map.of(
    "mild", "Wash your face regularly with a gentle cleanser and avoid oily foods.\nTablet: Benzoyl peroxide",
    "moderate", "Use prescribed topical treatments like benzoyl peroxide or salicylic acid.\nTablet: Isotretinoin",
    "severe", "Consult a dermatologist for advanced treatments like retinoids or antibiotics."
));

adviceMap.put("eczema", Map.of(
    "mild", "Keep skin moisturized and avoid harsh soaps.\nTablet: Hydrocortisone",
    "moderate", "Use prescribed anti-inflammatory creams and avoid allergens.\nTablet: Cyclosporine",
    "severe", "Seek medical advice for advanced treatments like immunosuppressants."
));

adviceMap.put("headache", Map.of(
    "mild", "Stay hydrated and get enough sleep.\nTablet: Paracetamol",
    "moderate", "Avoid screen exposure, rest, and take a mild painkiller if needed.\nTablet: Sumatriptan",
    "severe", "Seek medical advice for persistent headaches."
));
adviceMap.put("asthma", Map.of( 
    "mild", "Use prescribed inhalers and avoid allergens.\n Tablet: Salbutamol",
    "moderate", "Monitor breathing and use medication as prescribed.\n Tablet: Budesonide",
    "severe", "Seek immediate medical attention if breathing worsens."
));

adviceMap.put("breast cancer", Map.of(
    "mild", "Follow a healthy diet and perform self-examinations.\n Tablet: Tamoxifen",
    "moderate", "Consult an oncologist for further evaluation.\n Tablet: Anastrozole",
    "severe", "Seek immediate treatment including surgery or chemotherapy."
));

adviceMap.put("brain tumor", Map.of(
    "mild", "Monitor symptoms and consult a neurologist.\n Tablet: Dexamethasone",
    "moderate", "Undergo necessary imaging and follow medical advice.\n Tablet: Temozolomide",
    "severe", "Seek urgent medical intervention and treatment."
));

adviceMap.put("chikungunya", Map.of(
    "mild", "Stay hydrated and rest adequately.\n Tablet: Paracetamol",
    "moderate", "Take fever-reducing medication and manage joint pain.\n Tablet: Ibuprofen",
    "severe", "Seek medical help if symptoms worsen or persist."
));

adviceMap.put("cholera", Map.of(
    "mild", "Rehydrate with oral rehydration salts (ORS).\n Tablet: Zinc Supplements",
    "moderate", "Increase fluid intake and maintain hygiene.\n Tablet: Doxycycline",
    "severe", "Seek emergency care to prevent dehydration."
));

adviceMap.put("influenza", Map.of(
    "mild", "Rest, stay hydrated, and take over-the-counter medication.\n Tablet: Acetaminophen",
    "moderate", "Monitor symptoms and seek medical advice if needed.\n Tablet: Oseltamivir",
    "severe", "Consult a doctor if breathing difficulty or fever persists."
));

adviceMap.put("food poison", Map.of(
    "mild", "Stay hydrated and eat bland foods.\n Tablet: Activated Charcoal",
    "moderate", "Take electrolytes and rest adequately.\n Tablet: Metoclopramide",
    "severe", "Seek medical attention if symptoms persist or worsen."
));

adviceMap.put("fungal infection", Map.of(
    "mild", "Apply antifungal cream and keep the area dry.\n Tablet: Clotrimazole",
    "moderate", "Take prescribed antifungal medication.\n Tablet: Fluconazole",
    "severe", "Consult a dermatologist for advanced treatment."
));

adviceMap.put("heart disease", Map.of(
    "mild", "Maintain a healthy lifestyle and diet.\n Tablet: Aspirin",
    "moderate", "Monitor blood pressure and follow prescribed medications.\n Tablet: Atorvastatin",
    "severe", "Seek emergency medical help if experiencing chest pain."
));

adviceMap.put("hypertension", Map.of(
    "mild", "Reduce salt intake and manage stress.\n Tablet: Amlodipine",
    "moderate", "Take prescribed medication and monitor blood pressure.\n Tablet: Lisinopril",
    "severe", "Seek immediate medical help if pressure is extremely high."
));

adviceMap.put("kidney stones", Map.of(
    "mild", "Drink plenty of water and avoid high-oxalate foods.\n Tablet: Potassium Citrate",
    "moderate", "Take pain relievers and consult a doctor if needed.\n Tablet: Tamsulosin",
    "severe", "Seek medical intervention for large stones."
));

adviceMap.put("lung cancer", Map.of(
    "mild", "Quit smoking and maintain a healthy diet.\n Tablet: Erlotinib",
    "moderate", "Consult an oncologist and follow treatment plans.\n Tablet: Gefitinib",
    "severe", "Seek immediate medical treatment for severe symptoms."
));

adviceMap.put("malaria", Map.of(
    "mild", "Take rest and stay hydrated.\n Tablet: Chloroquine",
    "moderate", "Take antimalarial medication as prescribed.\n Tablet: Artemether-Lumefantrine",
    "severe", "Seek urgent medical care if fever persists."
));

adviceMap.put("arthritis", Map.of(
    "mild", "Maintain a healthy weight and do gentle exercises.\n Tablet: Paracetamol",
    "moderate", "Use anti-inflammatory medications and physical therapy.\n Tablet: Naproxen",
    "severe", "Consult a rheumatologist for advanced treatment options."
));

adviceMap.put("bladder infection", Map.of(
    "mild", "Drink plenty of water and urinate frequently.\n Tablet: Cranberry Extract",
    "moderate", "Take prescribed antibiotics and avoid caffeine.\n Tablet: Nitrofurantoin",
    "severe", "Seek immediate medical care if fever or back pain develops."
));

adviceMap.put("body pains", Map.of(
    "mild", "Rest well and apply a warm compress.\n Tablet: Acetaminophen",
    "moderate", "Use over-the-counter pain relievers and stay hydrated.\n Tablet: Ibuprofen",
    "severe", "Consult a doctor if pain persists or worsens."
));
adviceMap.put("acromegaly", Map.of( 
    "mild", "Monitor symptoms and maintain a healthy lifestyle.\nTablet: Paracetamol or Ibuprofen 200mg",
    "moderate", "Follow up regularly with an endocrinologist.\nTablet: Paracetamol (every 6 hours)  or  Ibuprofen (if needed)",
    "severe", "Consider surgical or medical treatment as recommended."
));

adviceMap.put("chronic kidney disease", Map.of(
    "mild", "Control blood pressure and stay hydrated.\nTablet: Furosemide \nTablet: Lisinopril 10mg",
    "moderate", "Follow a kidney-friendly diet and take prescribed medication.\nTablet: Furosemide \nTablet: Lisinopril ",
    "severe", "Dialysis or transplant may be needed; consult a nephrologist."
));

adviceMap.put("colon cancer", Map.of(
    "mild", "Follow a high-fiber diet and attend regular screenings.\nTablet: Multivitamin daily\nTablet: Aspirin ",
    "moderate", "Undergo chemotherapy or radiation as advised.\nTablet: FOLFOX chemotherapy regimen",
    "severe", "Surgical intervention may be necessary; consult an oncologist."
));

adviceMap.put("gout", Map.of(
    "mild", "Avoid high-purine foods and drink plenty of water.\nTablet: Colchicine 0.6mg\nTablet: Allopurinol ",
    "moderate", "Use prescribed medications like colchicine or NSAIDs.\nTablet: Colchicine 0.6mg (as prescribed)\nTablet: Indomethacin",
    "severe", "Seek medical care if symptoms are persistent or worsen."
));

adviceMap.put("gastritis", Map.of(
    "mild", "Avoid spicy foods and caffeine; eat smaller meals.\nTablet: Antacids as needed\nTablet: Sucralfate 1g",
    "moderate", "Take prescribed antacids or proton pump inhibitors.\nTablet: Omeprazole 20mg\nTablet: Ranitidine 150mg",
    "severe", "Consult a doctor if symptoms include vomiting blood."
));

adviceMap.put("endocarditis", Map.of(
    "mild", "Maintain good oral hygiene and monitor symptoms.\nTablet: Amoxicillin",
    "moderate", "Take antibiotics as prescribed by a doctor.\nTablet: Penicillin G 1 million units IV",
    "severe", "Hospitalization and intravenous antibiotics may be required."
));

adviceMap.put("liver cirrhosis", Map.of(
    "mild", "Avoid alcohol and eat a balanced diet.\nTablet: Spironolactone 25mg\nTablet: Lactulose 30mg",
    "moderate", "Monitor liver function and take prescribed medication.\nTablet: Spironolactone 50mg\nTablet: Propranolol 40mg",
    "severe", "Liver transplant evaluation may be necessary."
));

adviceMap.put("lymphoma", Map.of(
    "mild", "Follow a healthy lifestyle and monitor symptoms.\nTablet: Multivitamin daily",
    "moderate", "Chemotherapy or radiation may be required.\nTablet: R-CHOP regimen",
    "severe", "Advanced treatment such as stem cell therapy may be necessary."
));

adviceMap.put("leukemia", Map.of(
    "mild", "Regular check-ups and a healthy diet can help.\nTablet: Folic acid 1mg\nTablet: Iron supplements",
    "moderate", "Follow chemotherapy or targeted therapy as prescribed.\nTablet: Imatinib 400mg daily",
    "severe", "Bone marrow transplant may be needed; consult an oncologist."
));

adviceMap.put("lyme disease", Map.of(
    "mild", "Take prescribed antibiotics and rest well.\nTablet: Doxycycline 100mg twice daily",
    "moderate", "Monitor for joint pain and neurological symptoms.\nTablet: Amoxicillin 500mg\nTablet: Cefuroxime 500mg",
    "severe", "Seek urgent care if symptoms persist or worsen."
));

adviceMap.put("rubella", Map.of(
    "mild", "Rest and stay hydrated to ease symptoms.\nTablet: Paracetamol 500mg\nTablet: Ibuprofen 200mg",
    "moderate", "Take fever-reducing medications if needed.\nTablet: Acetaminophen 500mg\nTablet: Aspirin 81mg",
    "severe", "Seek medical attention if complications arise."
));

adviceMap.put("multiple sclerosis", Map.of(
    "mild", "Exercise regularly and maintain a balanced diet.\nTablet: Vitamin D supplements\nTablet: Multivitamins",
    "moderate", "Take disease-modifying therapy as prescribed.\nTablet: Interferon beta-1a\nTablet: Glatiramer acetate",
    "severe", "Consider advanced treatment options and rehabilitation."
));

adviceMap.put("stroke", Map.of(
    "mild", "Control risk factors like high blood pressure and cholesterol.\nTablet: Aspirin 81mg\nTablet: Atorvastatin 20mg",
    "moderate", "Undergo rehabilitation and take prescribed medications.\nTablet: Clopidogrel 75mg\nTablet: Aspirin 325mg",
    "severe", "Seek emergency care immediately in case of symptoms."
));

adviceMap.put("psoriasis", Map.of(
    "mild", "Use moisturizing creams and avoid triggers.\nTablet: Hydrocortisone cream 1%",
    "moderate", "Take prescribed topical treatments or phototherapy.\nTablet: Clobetasol 0.05%\nTablet: Calcipotriene ointment",
    "severe", "Consult a dermatologist for systemic therapies."
));

adviceMap.put("obesity", Map.of(
    "mild", "Maintain a balanced diet and exercise regularly.\nTablet: Orlistat 120mg",
    "moderate", "Consult a nutritionist and follow a structured weight loss plan.\nTablet: Phentermine 37.5mg",
    "severe", "Seek medical help for weight management strategies."
));

adviceMap.put("stomach pain", Map.of(
    "mild", "Avoid spicy food and stay hydrated.\nTablet: Antacids as needed\nTablet: Loperamide 2mg",
    "moderate", "Take antacids and monitor symptoms.\nTablet: Omeprazole 20mg\nTablet: Ranitidine 150mg",
    "severe", "Seek medical attention for persistent pain."
));

adviceMap.put("sore throat", Map.of(
    "mild", "Gargle with warm salt water and drink warm fluids.\nTablet: Lozenges as needed\nTablet: Paracetamol 500mg",
    "moderate", "Take throat lozenges and stay hydrated.\nTablet: Ibuprofen 200mg\nTablet: Acetaminophen 500mg",
    "severe", "Consult a doctor if symptoms persist or worsen."
));

    if (since > 7) {
        return "Since symptoms have lasted more than a week, please consult a doctor immediately.";
    }

    String generalAdvice = adviceMap.getOrDefault(disease, Map.of("default", "Please Consult a doctor for better advices."))
                                   .getOrDefault(severity, "Please Consult a doctor for better advices.");
    // if(gender.equals("male")){
    //     return "Eat a balanced diet rich in lean proteins, whole grains, fruits, and vegetables.\nStay hydrated by drinking at least 4-5 liters of water daily.\nPrioritize heart-healthy foods like fish, nuts, olive oil, and leafy greens." + generalAdvice;
    // }
    if (gender.equals("female")) {
        return "Women should ensure extra hydration and avoid overexertion.\ndrink at least 2-3 liters of water daily.\n" + generalAdvice;
    }
    if (age.equals("kid")) {
        return "For kids, ensure a comfortable environment.\nEncourage calcium-rich foods (milk, yogurt, cheese) for strong bones.\n" + generalAdvice;
    }
    return generalAdvice;
}


private String getPrecautions(String disease, String gender, String age) {
Map<String, String> precautionMap = new HashMap<>();
        
//precautionMap.put("headache", "Avoid stress, get proper sleep, and stay hydrated.");
precautionMap.put("fever", "Avoid cold water, wear warm clothes, and monitor body temperature.");
precautionMap.put("cold", "Wash hands frequently, avoid cold drinks, and wear a mask.");
precautionMap.put("headache", "Avoid stress, get proper sleep, and stay hydrated.");
precautionMap.put("cough", "Drink warm fluids, avoid smoking, and use cough syrup if necessary.");
precautionMap.put("muscle pain", "Rest well, apply warm compresses, and stay hydrated.");
precautionMap.put("injuries", "Clean wounds immediately, apply antiseptic, and keep the area covered.");
precautionMap.put("dengue", "Use mosquito nets, wear full-sleeved clothes, and avoid stagnant water.");
precautionMap.put("malaria", "Use mosquito repellents, sleep under nets, and avoid mosquito breeding areas.");
precautionMap.put("typhoid", "Drink clean water, avoid street food, and maintain hygiene.");
precautionMap.put("chikungunya", "Use mosquito repellents, rest well, and stay hydrated.");
precautionMap.put("stomach pain", "Avoid oily food, eat small meals, and drink plenty of water.");
precautionMap.put("body pains", "Take proper rest, stay hydrated, and apply pain relief balms.");
precautionMap.put("asthma", "Avoid dust and smoke, use inhalers, and do breathing exercises.");
precautionMap.put("back pain", "Maintain good posture, avoid prolonged sitting, and do regular stretching exercises.");
precautionMap.put("joint pain", "Maintain a healthy weight, stay physically active, and avoid excessive joint strain.");
precautionMap.put("ear infection", "Keep ears dry, avoid inserting objects into the ear, and manage allergies properly.");
precautionMap.put("rashes", "Use mild soaps, wear breathable fabrics, and avoid known skin irritants.");
precautionMap.put("allergies", "Identify and avoid allergens, keep windows closed during allergy season, and clean your surroundings regularly.");
precautionMap.put("stress", "Practice relaxation techniques, maintain a work-life balance, and get enough sleep.");
precautionMap.put("depression", "Stay socially connected, engage in regular exercise, and seek professional help if needed.");
precautionMap.put("heart disease", "Eat a heart-healthy diet, exercise regularly, and avoid stress.");
precautionMap.put("stroke", "Control blood pressure, avoid smoking, and maintain a healthy weight.");
precautionMap.put("influenza", "Get vaccinated, wash hands regularly, and avoid close contact with sick people.");
precautionMap.put("hepatitis", "Avoid contaminated food and water, practice safe sex, and get vaccinated.");
precautionMap.put("chickenpox", "Avoid scratching, keep skin clean, and stay isolated to prevent spread.");
precautionMap.put("mumps", "Get vaccinated, avoid sharing personal items, and practice good hygiene.");
precautionMap.put("covid-19", "Wear masks, practice social distancing, and get vaccinated.");
precautionMap.put("lyme disease", "Use insect repellents, wear full-sleeved clothes, and check for tick bites.");
precautionMap.put("food poison", "Avoid street food, drink clean water, and cook food properly.");
precautionMap.put("gastritis", "Avoid spicy food, eat small meals, and reduce stress.");
precautionMap.put("hypertension", "Limit salt intake, exercise regularly, and avoid stress.");
precautionMap.put("diabetes", "Monitor blood sugar levels, eat a balanced diet, and exercise regularly.");
precautionMap.put("migraine", "Avoid bright lights, reduce stress, and maintain a regular sleep schedule.");
precautionMap.put("gout", "Reduce red meat consumption, drink plenty of water, and limit alcohol intake.");
precautionMap.put("psoriasis", "Moisturize skin, avoid harsh soaps, and manage stress.");
precautionMap.put("eczema", "Use fragrance-free lotions, avoid allergens, and keep skin hydrated.");
precautionMap.put("acne", "Keep skin clean, avoid oily foods, and drink plenty of water.");
precautionMap.put("fungal infections", "Keep skin dry, avoid sharing personal items, and use antifungal creams.");
precautionMap.put("kidney stones", "Drink plenty of water, avoid high-oxalate foods, and limit salt intake.");
precautionMap.put("chronic kidney disease", "Monitor blood pressure, limit protein intake, and avoid NSAIDs.");
precautionMap.put("bladder infection", "Drink plenty of water, practice good hygiene, and avoid holding urine.");
precautionMap.put("overactive bladder", "Limit caffeine, practice bladder training, and maintain a healthy weight.");
precautionMap.put("lupus", "Avoid sun exposure, manage stress, and follow prescribed medications.");
precautionMap.put("breast cancer", "Maintain a healthy weight, limit alcohol, and get regular screenings.");
precautionMap.put("colon cancer", "Eat a high-fiber diet, limit red meat, and get regular screenings.");
precautionMap.put("prostate cancer", "Maintain a healthy diet, exercise regularly, and get regular screenings.");
precautionMap.put("leukemia", "Avoid smoking, limit exposure to chemicals, and maintain a healthy lifestyle.");
precautionMap.put("lymphoma", "Avoid exposure to harmful chemicals, maintain a healthy diet, and get regular checkups.");
precautionMap.put("hiv", "Practice safe sex, avoid sharing needles, and get tested regularly.");
precautionMap.put("rubella", "Get vaccinated, practice good hygiene, and avoid contact with infected individuals.");
precautionMap.put("cholera", "Drink clean water, maintain proper sanitation, and eat hygienic food.");
precautionMap.put("whooping cough", "Get vaccinated, practice good hygiene, and avoid close contact with infected individuals.");
precautionMap.put("rabies", "Vaccinate pets, avoid stray animals, and seek medical care if bitten.");
precautionMap.put("ebola", "Avoid contact with infected individuals, practice proper hygiene, and follow travel advisories.");
precautionMap.put("zika virus", "Avoid mosquito bites, use insect repellents, and avoid traveling to outbreak areas.");
precautionMap.put("sinusitis", "Stay hydrated, use a humidifier, and avoid allergens.");
precautionMap.put("tonsils", "Maintain oral hygiene, avoid smoking, and get adequate rest.");
precautionMap.put("sore throat", "Stay hydrated, avoid irritants, and practice good hygiene.");
precautionMap.put("high blood pressure", "Reduce salt intake, exercise regularly, and manage stress.");
precautionMap.put("heart attack", "Manage cholesterol, exercise regularly, and avoid smoking.");
precautionMap.put("pericarditis", "Maintain good hygiene, avoid infections, and stay hydrated.");
precautionMap.put("endocarditis", "Practice good dental hygiene and avoid IV drug use.");
precautionMap.put("multiple sclerosis", "Stay active, manage stress, and follow a balanced diet.");
precautionMap.put("dementia", "Engage in cognitive activities, maintain social interactions, and eat a brain-healthy diet.");
precautionMap.put("brain tumor", "Avoid radiation exposure, maintain a healthy lifestyle, and get regular medical checkups.");
precautionMap.put("cerebral palsy", "Ensure proper prenatal care, avoid infections during pregnancy, and seek early therapy.");
precautionMap.put("brain abscess", "Practice good dental hygiene, treat infections early, and avoid sharing needles.");
precautionMap.put("concussion", "Wear protective gear during sports, avoid risky activities, and seek medical attention after head injuries.");
precautionMap.put("seizure disorders", "Avoid sleep deprivation, manage stress, and take prescribed medications.");
precautionMap.put("peptic ulcers", "Avoid NSAIDs, reduce stress, and eat a balanced diet.");
precautionMap.put("liver cirrhosis", "Avoid alcohol, follow a liver-friendly diet, and manage hepatitis infections.");
precautionMap.put("fatty liver disease", "Exercise regularly, follow a healthy diet, and maintain a healthy weight.");
precautionMap.put("appendicitis", "Maintain a high-fiber diet and seek medical attention for persistent abdominal pain.");
precautionMap.put("pancreatitis", "Avoid alcohol, eat a low-fat diet, and stay hydrated.");
precautionMap.put("obesity", "Maintain a healthy diet, exercise regularly, and control portion sizes.");
precautionMap.put("acromegaly", "Monitor growth hormone levels, seek early medical intervention, and manage complications.");
precautionMap.put("arthritis", "Stay physically active, maintain a healthy diet, and avoid smoking.");
precautionMap.put("muscular dystrophy", "Engage in physical therapy, maintain a healthy diet, and avoid excessive strain.");
precautionMap.put("rickets", "Get sufficient vitamin D, consume calcium-rich foods, and spend time in sunlight.");


        String basePrecaution = precautionMap.getOrDefault(disease, " Follow general health precautions.");
        if (age.equals("kid")) return "For kids: " + basePrecaution;
        if (gender.equals("female")) return "For women: " + basePrecaution;
        return basePrecaution;
    }

    private String getRecommendedFoods(String disease) {
        Map<String, String> foodMap = new HashMap<>();
        // foodMap.put("fever", "Eat easily digestible foods like porridge, soup, and boiled vegetables.\nRecommended fruits: apples, oranges, and pomegranates.");  
        //foodMap.put("cold", "Consume honey, ginger tea, and warm soups.\nRecommended fruits: oranges, lemons, and kiwis.");  
foodMap.put("fever", "Stay hydrated with water, herbal teas, and clear broths.\nRecommended fruits: watermelon, oranges, and berries.");
foodMap.put("cold", "Consume honey, ginger tea, and warm soups.\nRecommended fruits: oranges, lemons, and kiwis.");
foodMap.put("headache", "Drink plenty of water, herbal teas, and avoid caffeine.\nRecommended fruits: watermelon, bananas, and apples.");
foodMap.put("cough", "Drink warm fluids, herbal teas, and honey.\nRecommended fruits: pineapple, pears, and guavas.");
foodMap.put("muscle pain", "Consume anti-inflammatory foods like turmeric, ginger, and omega-3-rich foods.\nRecommended fruits: cherries, blueberries, and oranges.");
foodMap.put("injuries", "Eat protein-rich foods, vitamin C-rich fruits, and leafy greens.\nRecommended fruits: oranges, strawberries, and kiwis.");
foodMap.put("dengue", "Stay hydrated with coconut water, papaya leaf juice, and herbal teas.\nRecommended fruits: papaya, oranges, and pomegranates.");
foodMap.put("malaria", "Consume nutrient-rich foods, stay hydrated, and eat easily digestible meals.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("typhoid", "Eat light, easily digestible foods like boiled vegetables and soups.\nRecommended fruits: bananas, apples, and pomegranates.");
foodMap.put("chikungunya", "Stay hydrated, consume anti-inflammatory foods, and eat fruits rich in antioxidants.\nRecommended fruits: papaya, oranges, and berries.");
foodMap.put("stomach pain", "Eat bland foods like bananas, rice, and toast.\nRecommended fruits: bananas, apples, and papayas.");
foodMap.put("body pains", "Consume anti-inflammatory foods like turmeric, ginger, and omega-3-rich foods.\nRecommended fruits: cherries, blueberries, and oranges.");
foodMap.put("asthma", "Eat foods rich in omega-3 fatty acids and antioxidants.\nRecommended fruits: apples, berries, and oranges.");
foodMap.put("back pain", "Consume anti-inflammatory foods like turmeric, ginger, and omega-3-rich foods.\nRecommended fruits: cherries, blueberries, and oranges.");
foodMap.put("joint pain", "Eat anti-inflammatory foods like turmeric, ginger, and omega-3-rich foods.\nRecommended fruits: cherries, blueberries, and oranges.");
foodMap.put("ear infection", "Consume foods rich in vitamin C and zinc to boost immunity.\nRecommended fruits: oranges, kiwis, and strawberries.");
foodMap.put("rashes", "Eat anti-inflammatory foods and avoid allergens.\nRecommended fruits: apples, pears, and bananas.");
foodMap.put("allergies", "Consume foods rich in quercetin and omega-3 fatty acids.\nRecommended fruits: apples, berries, and pears.");
foodMap.put("stress", "Eat foods rich in magnesium and omega-3 fatty acids.\nRecommended fruits: bananas, avocados, and berries.");
foodMap.put("depression", "Consume foods rich in omega-3 fatty acids, folate, and antioxidants.\nRecommended fruits: berries, bananas, and oranges.");
foodMap.put("heart disease", "Eat heart-healthy foods like oats, nuts, and fatty fish.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("stroke", "Consume foods rich in potassium, magnesium, and antioxidants.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("influenza", "Stay hydrated with warm fluids, herbal teas, and broths.\nRecommended fruits: oranges, kiwis, and berries.");
foodMap.put("hepatitis", "Eat easily digestible foods, avoid fatty foods, and stay hydrated.\nRecommended fruits: papayas, apples, and pears.");
foodMap.put("chickenpox", "Consume cooling foods, stay hydrated, and eat easily digestible meals.\nRecommended fruits: watermelon, oranges, and pears.");
foodMap.put("mumps", "Eat soft, easy-to-chew foods and stay hydrated.\nRecommended fruits: bananas, applesauce, and pears.");
foodMap.put("covid-19", "Stay hydrated, consume immune-boosting foods, and eat easily digestible meals.\nRecommended fruits: oranges, kiwis, and berries.");
foodMap.put("lyme disease", "Eat anti-inflammatory foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("food poison", "Stay hydrated with clear fluids and eat bland foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("gastritis", "Eat small, frequent meals and avoid spicy, acidic foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("hypertension", "Consume foods rich in potassium, magnesium, and fiber.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("diabetes", "Eat low-glycemic index foods and fiber-rich foods.\nRecommended fruits: berries, apples, and pears.");
foodMap.put("migraine", "Avoid trigger foods, stay hydrated, and eat magnesium-rich foods.\nRecommended fruits: bananas, avocados, and berries.");
foodMap.put("gout", "Avoid purine-rich foods and consume anti-inflammatory foods.\nRecommended fruits: cherries, oranges, and pineapples.");
foodMap.put("psoriasis", "Eat anti-inflammatory foods and avoid trigger foods.\nRecommended fruits: berries, apples, and pears.");
foodMap.put("eczema", "Consume anti-inflammatory foods and avoid allergens.\nRecommended fruits: apples, pears, and bananas.");
foodMap.put("acne", "Eat foods rich in antioxidants and avoid high-glycemic foods.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("fungal infections", "Consume foods rich in probiotics and avoid sugary foods.\nRecommended fruits: coconut, papaya, and pineapple.");
foodMap.put("kidney stones", "Stay hydrated and consume foods low in oxalates.\nRecommended fruits: lemons, oranges, and watermelon.");
foodMap.put("chronic kidney disease", "Eat low-potassium, low-phosphorus foods.\nRecommended fruits: apples, pears, and berries.");
foodMap.put("bladder infection", "Stay hydrated and consume cranberry juice.\nRecommended fruits: cranberries, blueberries, and pears.");
foodMap.put("overactive bladder", "Avoid bladder irritants and stay hydrated.\nRecommended fruits: pears, bananas, and apples.");
foodMap.put("lupus", "Eat anti-inflammatory foods and avoid trigger foods.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("breast cancer", "Consume antioxidant-rich foods and avoid processed foods.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("colon cancer", "Eat fiber-rich foods and avoid processed meats.\nRecommended fruits: berries, apples, and pears.");
foodMap.put("prostate cancer", "Consume foods rich in antioxidants and omega-3 fatty acids.\nRecommended fruits: tomatoes, berries, and pomegranates.");
foodMap.put("leukemia", "Eat nutrient-dense foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("lymphoma", "Consume antioxidant-rich foods and avoid processed foods.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("hiv", "Eat nutrient-dense foods and stay hydrated.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("rubella", "Stay hydrated and consume immune-boosting foods.\nRecommended fruits: oranges, kiwis, and berries.");
foodMap.put("cholera", "Stay hydrated with oral rehydration solutions and eat bland foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("whooping cough", "Stay hydrated and consume soothing foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("rabies", "Stay hydrated and consume easily digestible foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("ebola", "Stay hydrated and consume nutrient-dense foods.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("zika virus", "Stay hydrated and consume immune-boosting foods.\nRecommended fruits: oranges, kiwis, and berries.");
foodMap.put("sinusitis", "Stay hydrated and consume warm fluids.\nRecommended fruits: oranges, kiwis, and berries.");
foodMap.put("lung cancer", "Consume antioxidant-rich foods and avoid processed foods.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("emphysema", "Eat foods rich in antioxidants and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("tonsils", "Consume soothing foods and stay hydrated.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("sore throat", "Drink warm fluids and consume soothing foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("high blood pressure", "Consume foods rich in potassium, magnesium, and fiber.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("heart attack", "Eat heart-healthy foods and avoid saturated fats.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("pericarditis", "Consume anti-inflammatory foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("endocarditis", "Eat nutrient-dense foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("multiple sclerosis", "Consume foods rich in omega-3 fatty acids and antioxidants.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("dementia", "Eat brain-healthy foods rich in omega-3 fatty acids and antioxidants.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("brain tumor", "Consume antioxidant-rich foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("cerebral palsy", "Eat nutrient-dense foods and stay hydrated.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("brain abscess", "Consume nutrient-dense foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("concussion", "Eat brain-healthy foods and stay hydrated.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("seizure disorders", "Consume foods rich in magnesium and omega-3 fatty acids.\nRecommended fruits: bananas, avocados, and berries.");
foodMap.put("peptic ulcers", "Eat bland foods and avoid spicy, acidic foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("liver cirrhosis", "Consume low-sodium, nutrient-dense foods.\nRecommended fruits: apples, pears, and berries.");
foodMap.put("fatty liver disease", "Eat foods rich in antioxidants and avoid alcohol.\nRecommended fruits: berries, oranges, and apples.");
foodMap.put("appendicitis", "Consume easily digestible foods and stay hydrated.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("pancreatitis", "Eat low-fat, easily digestible foods.\nRecommended fruits: bananas, apples, and pears.");
foodMap.put("obesity", "Consume low-calorie, nutrient-dense foods.\nRecommended fruits: berries, apples, and pears.");
foodMap.put("acromegaly", "Eat balanced meals and avoid excessive sugar.\nRecommended fruits: berries, apples, and pears.");
foodMap.put("arthritis", "Consume anti-inflammatory foods and omega-3-rich foods.\nRecommended fruits: cherries, oranges, and berries.");
foodMap.put("muscular dystrophy", "Eat protein-rich foods and stay hydrated.\nRecommended fruits: bananas, oranges, and berries.");
foodMap.put("rickets", "Consume foods rich in vitamin D and calcium.\nRecommended fruits: oranges, kiwis, and berries.");

        return foodMap.getOrDefault(disease, "Maintain a balanced diet to maintain the healthy body.");
    }
}