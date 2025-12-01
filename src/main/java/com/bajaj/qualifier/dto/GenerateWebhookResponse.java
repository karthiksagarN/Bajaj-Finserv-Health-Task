package com.bajaj.qualifier.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GenerateWebhookResponse {

    @JsonProperty("webhook")
    private String webhookUrl;

    @JsonProperty("accessToken")
    private String accessToken;

    public GenerateWebhookResponse() {
    }

    public String getWebhookUrl() {
        return webhookUrl;
    }

    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    @Override
    public String toString() {
        return "GenerateWebhookResponse{" +
                "webhookUrl='" + webhookUrl + '\'' +
                ", accessToken='" + accessToken + '\'' +
                '}';
    }
}
