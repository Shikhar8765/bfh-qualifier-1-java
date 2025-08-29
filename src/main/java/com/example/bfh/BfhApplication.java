package com.example.bfh;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import java.util.*;

@SpringBootApplication
public class BfhApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BfhApplication.class, args);
    }

    @Override
    public void run(String... args) {
        try {
            // Step 1: Call generateWebhook API
            String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", "Your Name");
            requestBody.put("regNo", "22BCE10172"); // 🔹 put your roll number here
            requestBody.put("email", "your.email@example.com"); // 🔹 put your email here

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String webhook = (String) response.getBody().get("webhook");
                String accessToken = (String) response.getBody().get("accessToken");

                System.out.println("Webhook: " + webhook);
                System.out.println("AccessToken: " + accessToken);

                // Step 2: Write your SQL query (depends on your regNo last two digits)
                String finalQuery = "SELECT department, COUNT(*) FROM employees GROUP BY department;";

                // Step 3: Submit the final query
                HttpHeaders authHeaders = new HttpHeaders();
                authHeaders.setContentType(MediaType.APPLICATION_JSON);
                authHeaders.setBearerAuth(accessToken);

                Map<String, String> submitBody = new HashMap<>();
                submitBody.put("finalQuery", finalQuery);

                HttpEntity<Map<String, String>> submitEntity = new HttpEntity<>(submitBody, authHeaders);

                ResponseEntity<String> submitResponse = restTemplate.postForEntity(webhook, submitEntity, String.class);

                System.out.println("Submission Status: " + submitResponse.getStatusCode());
                System.out.println("Response: " + submitResponse.getBody());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
