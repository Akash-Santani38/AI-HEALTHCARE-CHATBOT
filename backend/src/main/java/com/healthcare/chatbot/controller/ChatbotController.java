// package com.healthcare.chatbot.controller;

// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.web.bind.annotation.CrossOrigin;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.RequestBody;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;

// import com.healthcare.chatbot.model.ChatRequest;
// import com.healthcare.chatbot.model.ChatResponse;
// import com.healthcare.chatbot.service.ChatbotService;

// @RestController
// @RequestMapping("/api/chatbot")  // Base URL
// @CrossOrigin(origins = "*")  // Allow cross-origin requests
// public class ChatbotController {

//     @Autowired
//     private ChatbotService chatbotService;

//     @PostMapping("/getResponse")
//     public ChatResponse getResponse(@RequestBody ChatRequest request) {
//         return chatbotService.getAdvice(request.toMap());  // Converts ChatRequest to a Map
//     }
// }
package com.healthcare.chatbot.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.healthcare.chatbot.model.ChatRequest;
import com.healthcare.chatbot.model.ChatResponse;
import com.healthcare.chatbot.service.ChatbotService;

//import java.util.Map;

@RestController
@RequestMapping("/api/chatbot") // Base URL
@CrossOrigin(origins = "*") // Allow cross-origin requests
public class ChatbotController {

    @Autowired
    private ChatbotService chatbotService;

    @PostMapping("/getResponse")
    public ChatResponse getResponse(@RequestBody ChatRequest request) {
        return chatbotService.getAdvice(request.toMap()); // Convert ChatRequest to a Map and pass to service
    }

    @GetMapping("/start")
    public String startChatbot() {
        return "👋 Welcome to AI Healthcare Chatbot! To begin, send a POST request to '/api/chatbot/getResponse' with your details.";
    }
}
