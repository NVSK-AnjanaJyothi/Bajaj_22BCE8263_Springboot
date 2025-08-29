package com.example.bfhiring;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@SpringBootApplication
public class BfHiringApplication implements CommandLineRunner {

    private static final String NAME = "Nalla Venkata Sai Krishna Anjana Jyothi";          
    private static final String REG_NO = "22BCE8263";     
    private static final String EMAIL = "anjana.22bce8263@vitapstudent.ac.in"; 

    private static final String GENERATE_WEBHOOK_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BfHiringApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        Map<String, String> requestBody = Map.of(
                "name", NAME,
                "regNo", REG_NO,
                "email", EMAIL
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                GENERATE_WEBHOOK_URL,
                HttpMethod.POST,
                requestEntity,
                Map.class
        );

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<String, Object> responseBody = response.getBody();

            String webhookUrl = (String) responseBody.get("webhook");
            String accessToken = (String) responseBody.get("accessToken");

            System.out.println("Webhook URL: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);
            String digitsOnly = REG_NO.replaceAll("\\D+", ""); 
            if (digitsOnly.length() < 2) {
                System.err.println("Invalid regNo format. Must contain at least two digits.");
                return;
            }
            int lastTwo = Integer.parseInt(digitsOnly.substring(digitsOnly.length() - 2));
            if (lastTwo % 2 == 1) {
                // Odd - Question 1
                finalQuery = getQuestion1Solution();
            } else {
                break;
            }

            // Step 4: Submit the solution
            submitSolution(webhookUrl, accessToken, finalQuery);

        } else {
            System.err.println("Failed to generate webhook. Status: " + response.getStatusCode());
        }
    }

    
    private String getQuestion1Solution() {
        return "WITH FilteredPayments AS (\n" +
               "    SELECT p.AMOUNT, p.EMP_ID, p.PAYMENT_TIME\n" +
               "    FROM PAYMENTS p\n" +
               "    WHERE EXTRACT(DAY FROM p.PAYMENT_TIME) <> 1\n" +
               "),\n" +
               "MaxSalary AS (\n" +
               "    SELECT MAX(AMOUNT) AS HighestSalary\n" +
               "    FROM FilteredPayments\n" +
               ")\n" +
               "SELECT \n" +
               "    fp.AMOUNT AS SALARY,\n" +
               "    CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,\n" +
               "    FLOOR(DATEDIFF('2025-01-01', e.DOB) / 365.25) AS AGE,\n" +
               "    d.DEPARTMENT_NAME\n" +
               "FROM FilteredPayments fp\n" +
               "JOIN MaxSalary ms ON fp.AMOUNT = ms.HighestSalary\n" +
               "JOIN EMPLOYEE e ON fp.EMP_ID = e.EMP_ID\n" +
               "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID;";
    }

    private void submitSolution(String webhookUrl, String accessToken, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);  // Set JWT token in Authorization header

        Map<String, String> body = Map.of("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                webhookUrl,
                HttpMethod.POST,
                requestEntity,
                String.class
        );

        if (response.getStatusCode() == HttpStatus.OK) {
            System.out.println("Solution submitted successfully.");
        } else {
            System.err.println("Failed to submit solution. Status: " + response.getStatusCode());
            System.err.println("Response body: " + response.getBody());
        }
    }
}
