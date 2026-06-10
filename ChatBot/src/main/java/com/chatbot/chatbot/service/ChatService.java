package com.chatbot.chatbot.service;

import com.chatbot.chatbot.nlp.RuleEngine;
import com.chatbot.chatbot.nlp.AIEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    @Autowired
    private RuleEngine ruleEngine;

    @Autowired
    private AIEngine aiEngine;

    public String getResponse(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            return "Please type a message!";
        }

        // Step 1: Try rule-based answer first
        String ruleResponse = ruleEngine.getResponse(userMessage);

        // Step 2: If no rule matched, use AI
        if (ruleResponse != null) {
            return ruleResponse;
        } else {
            return aiEngine.getResponse(userMessage);
        }
    }
}