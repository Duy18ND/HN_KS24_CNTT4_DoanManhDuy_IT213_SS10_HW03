package com.example.demo.service;

import io.langfuse.client.LangfuseClient;
import io.langfuse.client.resources.prompts.types.Prompt;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TransactionPromptService {

    private final LangfuseClient langfuseClient;
    private final ChatClient chatClient;

    public TransactionPromptService(LangfuseClient langfuseClient, ChatClient.Builder chatClientBuilder) {
        this.langfuseClient = langfuseClient;
        this.chatClient = chatClientBuilder.build();
    }

    public String processTransactionRequest(String userInput, String senderName, double currentBalance) {
        try {
            // Lấy prompt từ Registry theo tên và phiên bản (v1)
            Prompt prompt = langfuseClient.getPrompt("rikkeipay-transfer-prompt", "v1");

            // Tạo map chứa các biến động
            Map<String, Object> variables = new HashMap<>();
            variables.put("user_input", userInput);
            variables.put("sender_name", senderName);
            variables.put("current_balance", currentBalance);

            // Bind (compile) các giá trị vào prompt
            String compiledPrompt = prompt.compile(variables);

            // Gọi Spring AI chatClient với prompt đã biên dịch
            return chatClient.prompt()
                    .system(compiledPrompt)
                    .call()
                    .content();

        } catch (Exception e) {
            // Xử lý lỗi khi Langfuse server không phản hồi
            System.err.println("Lỗi khi kết nối Langfuse Prompt Registry: " + e.getMessage());
            // Trả về JSON lỗi theo format quy định
            return "{\"status\": \"ERROR\", \"to_account\": \"\", \"amount\": 0, \"bank\": \"\", \"error_message\": \"Hệ thống gián đoạn, vui lòng thử lại sau.\"}";
        }
    }
}
