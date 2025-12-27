let step = 0; // Track chatbot conversation flow
let chatData = {}; // Store user responses

function sendMessage() {
    let inputField = document.getElementById("userInput");
    let userInput = inputField.value.trim();
    if (!userInput) return;

    // Display user message on the right with avatar
    appendMessage(userInput, true);
    inputField.value = "";

    processChat(userInput);
}

function handleKeyPress(event) {
    if (event.key === "Enter") {
        sendMessage();
    }
}

function appendMessage(message, isUser) {
    let chatBox = document.getElementById("chatbox");
    let messageDiv = document.createElement("div");
    messageDiv.classList.add("chat-message", isUser ? "user-message" : "bot-message");

    let avatar = document.createElement("img");
    avatar.src = isUser ? "user-icon.png" : "bot-icon.png"; // Use actual avatar images
    avatar.alt = isUser ? "User" : "Bot";
    avatar.classList.add("avatar");

    let textDiv = document.createElement("div");
    textDiv.classList.add("message");
    textDiv.innerText = message;

    if (isUser) {
        messageDiv.appendChild(textDiv);
        messageDiv.appendChild(avatar);
    } else {
        messageDiv.appendChild(avatar);
        messageDiv.appendChild(textDiv);
    }

    chatBox.appendChild(messageDiv);
    chatBox.scrollTop = chatBox.scrollHeight;
}

function processChat(userInput) {
    userInput = userInput.toLowerCase();

    switch (step) {
        case 0:
            if (userInput === "yes") {
                step++;
                appendMessage("What is your gender? (Male/Female)", false);
            } else if (userInput === "no") {
                appendMessage("Thank you for using AI Healthcare Chatbot! Stay healthy! 😊", false);
                disableInput();
            } else {
                appendMessage("Please type Yes or No.", false);
            }
            break;

        case 1:
            if (["male", "female"].includes(userInput)) {
                chatData.gender = userInput;
                step++;
                appendMessage("What is your age group? (Kid/Minor/Adult)", false);
            } else {
                appendMessage("Invalid input. Please enter Male or Female.", false);
            }
            break;

        case 2:
            if (["kid", "minor", "adult"].includes(userInput)) {
                chatData.age = userInput;
                step++;
                appendMessage("What disease are you experiencing? (Fever, Cold, Headache, Cough, Muscle Pain, Stomach Pain, etc.)", false);
            } else {
                appendMessage("Invalid input. Please enter Kid, Minor, or Adult.", false);
            }
            break;

        case 3:
            if (["fever", "cold", "headache", 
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
"obesity", "acromegaly","arthritis", "muscular dystrophy", "rickets"].includes(userInput)) {
                chatData.disease = userInput;
                step++;
                appendMessage("How many days have you been suffering?", false);
            } else {
                appendMessage("Invalid input. Please enter a valid disease.", false);
            }
            break;

        case 4:
            if (/^\d+$/.test(userInput) && parseInt(userInput) > 0) {
                chatData.since = userInput;
                step++;
                appendMessage("What is the severity? (Mild/Moderate/Severe)", false);
            } else {
                appendMessage("Please enter a valid & positive number.", false);
            }
            break;

        case 5:
            if (["mild", "moderate", "severe"].includes(userInput)) {
                chatData.severity = userInput;
                submitChat();
            } else {
                appendMessage("Invalid input. Please enter Mild, Moderate, or Severe.", false);
            }
            break;

        case 6:
            if (userInput === "yes") {
                resetChat();
            } else if (userInput === "no") {
                appendMessage("Thank you for using AI Healthcare Chatbot! Stay healthy! 😊", false);
                disableInput();
            } else {
                appendMessage("Please type Yes or No.", false);
            }
            break;
    }
}

function submitChat() {
    fetch("http://localhost:8080/api/chatbot/getAdvice", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(chatData)
    })
    .then(response => response.json())
    .then(data => {
        let advice = data.advice || "Sorry, no advice available.";
        let precautions = data.precautions || "No specific precautions provided.";
        let foods = data.foods || "No specific diet recommendations.";

        appendMessage("🩺 Advice: " + advice, false);
        appendMessage("⚠️ Precautions: " + precautions, false);
        appendMessage("🥗 Recommended Foods: " + foods, false);

        step = 6;
        appendMessage("Do you need any more help? (Yes/No)", false);
    })
    .catch(error => {
        console.error("Error:", error);
        appendMessage("⚠️ Error fetching advice. Please try again later.", false);
    });
}

function resetChat() {
    step = 0;
    chatData = {};
    document.getElementById("chatbox").innerHTML = "";
    appendMessage("Do you need help with a health issue? (Yes/No)", false);
}

function disableInput() {
    document.querySelector(".input-container").style.display = "none";
}