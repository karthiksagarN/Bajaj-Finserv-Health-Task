package com.bajaj.qualifier;

import com.bajaj.qualifier.dto.GenerateWebhookRequest;
import com.bajaj.qualifier.dto.GenerateWebhookResponse;
import com.bajaj.qualifier.model.AssignmentResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class QualifierService {

    private static final Logger log = LoggerFactory.getLogger(QualifierService.class);

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private final RestTemplate restTemplate;

    public QualifierService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void executeAssignmentFlow() {
        try {
            GenerateWebhookResponse response = generateWebhookAndToken();

            if (response == null || response.getWebhookUrl() == null || response.getAccessToken() == null) {
                log.error("Invalid response from generateWebhook API: {}", response);
                return;
            }

            String webhookUrl = response.getWebhookUrl();
            String accessToken = response.getAccessToken();
            log.info("Received webhookUrl={} and accessToken={}", webhookUrl, accessToken);

            AssignmentResult result = new AssignmentResult(buildFinalSqlQuery());
            log.info("Prepared assignment result: {}", result);

            submitFinalQuery(webhookUrl, accessToken, result.getSqlQuery());

        } catch (Exception e) {
            log.error("Error while executing assignment flow", e);
        }
    }

    private GenerateWebhookResponse generateWebhookAndToken() {
        GenerateWebhookRequest body = new GenerateWebhookRequest(
                "Karthik Sagar Nallagula",
                "22BCE8811", 
                "sagar.22bce8811@vitapstudent.ac.in"
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<GenerateWebhookRequest> entity = new HttpEntity<>(body, headers);

        ResponseEntity<GenerateWebhookResponse> responseEntity =
                restTemplate.postForEntity(GENERATE_WEBHOOK_URL, entity, GenerateWebhookResponse.class);

        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            return responseEntity.getBody();
        } else {
            log.error("generateWebhook API failed with status {} and body {}",
                    responseEntity.getStatusCode(), responseEntity.getBody());
            return null;
        }
    }

    private void submitFinalQuery(String webhookUrl, String accessToken, String finalQuery) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // As per problem statement: Authorization: <accessToken>
        headers.set("Authorization", accessToken);

        Map<String, String> body = new HashMap<>();
        body.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

        log.info("Submitting finalQuery to webhook: {}", webhookUrl);

        ResponseEntity<String> responseEntity =
                restTemplate.exchange(webhookUrl, HttpMethod.POST, request, String.class);

        log.info("Webhook response status: {}", responseEntity.getStatusCode());
        log.info("Webhook response body: {}", responseEntity.getBody());
    }

    private String buildFinalSqlQuery() {
        return """
                WITH emp_salary AS (
                    SELECT
                        e.emp_id,
                        e.first_name,
                        e.last_name,
                        e.dob,
                        e.department,
                        SUM(p.amount) AS total_salary
                    FROM employee e
                    JOIN payments p
                        ON e.emp_id = p.emp_id
                    WHERE EXTRACT(DAY FROM p.payment_time) <> 1
                    GROUP BY
                        e.emp_id,
                        e.first_name,
                        e.last_name,
                        e.dob,
                        e.department
                ),
                ranked AS (
                    SELECT
                        d.department_name,
                        es.total_salary AS salary,
                        es.first_name || ' ' || es.last_name AS employee_name,
                        EXTRACT(YEAR FROM age(current_date, es.dob)) AS age,
                        ROW_NUMBER() OVER (
                            PARTITION BY es.department
                            ORDER BY es.total_salary DESC
                        ) AS rn
                    FROM emp_salary es
                    JOIN department d
                        ON d.department_id = es.department
                )
                SELECT
                    department_name,
                    salary,
                    employee_name,
                    age
                FROM ranked
                WHERE rn = 1
                ORDER BY department_name;
                """;
    }
}
