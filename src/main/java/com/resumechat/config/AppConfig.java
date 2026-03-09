package com.resumechat.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    @ConfigurationProperties(prefix = "resume-chat.agent")
    public AgentProperties agentProperties() {
        return new AgentProperties();
    }

    public static class AgentProperties {
        private Integer maxResults = 10;
        private Double similarityThreshold = 0.7;
        private Integer cacheTtl = 300;
        private Boolean enableSemanticSearch = true;

        // Getters and Setters
        public Integer getMaxResults() {
            return maxResults;
        }

        public void setMaxResults(Integer maxResults) {
            this.maxResults = maxResults;
        }

        public Double getSimilarityThreshold() {
            return similarityThreshold;
        }

        public void setSimilarityThreshold(Double similarityThreshold) {
            this.similarityThreshold = similarityThreshold;
        }

        public Integer getCacheTtl() {
            return cacheTtl;
        }

        public void setCacheTtl(Integer cacheTtl) {
            this.cacheTtl = cacheTtl;
        }

        public Boolean getEnableSemanticSearch() {
            return enableSemanticSearch;
        }

        public void setEnableSemanticSearch(Boolean enableSemanticSearch) {
            this.enableSemanticSearch = enableSemanticSearch;
        }
    }
}