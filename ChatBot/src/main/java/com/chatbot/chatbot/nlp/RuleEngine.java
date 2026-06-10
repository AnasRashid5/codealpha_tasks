package com.chatbot.chatbot.nlp;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class RuleEngine {

    private final Map<String, String> rules = new HashMap<>();

    public RuleEngine() {
        // Greetings
        rules.put("hello", "Hello! How can I help you today?");
        rules.put("hi", "Hi there! What can I do for you?");
        rules.put("hey", "Hey! How can I assist you?");
        rules.put("good morning", "Good morning! Hope you have a great day!");
        rules.put("good night", "Good night! Sleep well!");

        // Farewells
        rules.put("bye", "Goodbye! Have a great day!");
        rules.put("goodbye", "Goodbye! Feel free to come back anytime!");
        rules.put("see you", "See you later! Take care!");

        // About
        rules.put("who are you", "I am an AI Chatbot built with Java Spring Boot and Claude AI!");
        rules.put("what are you", "I am an AI-powered chatbot that can answer your questions!");
        rules.put("your name", "My name is ChatBot! Nice to meet you!");

        // Help
        rules.put("help", "I can answer questions, have conversations, and assist you with information!");
        rules.put("what can you do", "I can chat, answer FAQs, and use AI to respond to complex questions!");

        // How are you
        rules.put("how are you", "I am just a bot, but I am doing great! How about you?");
        rules.put("how are you", "I am doing wonderful! Thanks for asking!");

        // Thanks
        rules.put("thank you", "You are welcome! Happy to help!");
        rules.put("thanks", "No problem at all!");

        // Java related FAQs
        rules.put("what is java", "Java is a high-level, object-oriented programming language developed by Sun Microsystems in 1995!");
        rules.put("what is spring boot", "Spring Boot is a Java framework that makes it easy to create web applications with minimal configuration!");
    }

    public String getResponse(String userMessage) {
        // Convert to lowercase for matching
        String message = userMessage.toLowerCase();

        // Check for exact or partial keyword match
        for (Map.Entry<String, String> entry : rules.entrySet()) {
            if (message.contains(entry.getKey())) {
                return entry.getValue();
            }
        }

        // No rule matched
        return null;
    }
}