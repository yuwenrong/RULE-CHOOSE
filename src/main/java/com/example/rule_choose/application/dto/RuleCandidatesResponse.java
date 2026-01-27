package com.example.rule_choose.application.dto;

import java.util.List;

/**
 * 规则候选列表响应DTO
 */
public class RuleCandidatesResponse {
    private List<CandidateRule> candidates;
    private String bestRuleName;

    public RuleCandidatesResponse() {
    }

    public RuleCandidatesResponse(List<CandidateRule> candidates, String bestRuleName) {
        this.candidates = candidates;
        this.bestRuleName = bestRuleName;
    }

    public List<CandidateRule> getCandidates() {
        return candidates;
    }

    public void setCandidates(List<CandidateRule> candidates) {
        this.candidates = candidates;
    }

    public String getBestRuleName() {
        return bestRuleName;
    }

    public void setBestRuleName(String bestRuleName) {
        this.bestRuleName = bestRuleName;
    }

    /**
     * 候选规则信息
     */
    public static class CandidateRule {
        private String name;
        private String description;
        private int priority;
        private double matchScore;
        private double businessWeight;

        public CandidateRule() {
        }

        public CandidateRule(String name, String description, int priority,
                            double matchScore, double businessWeight) {
            this.name = name;
            this.description = description;
            this.priority = priority;
            this.matchScore = matchScore;
            this.businessWeight = businessWeight;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public int getPriority() {
            return priority;
        }

        public void setPriority(int priority) {
            this.priority = priority;
        }

        public double getMatchScore() {
            return matchScore;
        }

        public void setMatchScore(double matchScore) {
            this.matchScore = matchScore;
        }

        public double getBusinessWeight() {
            return businessWeight;
        }

        public void setBusinessWeight(double businessWeight) {
            this.businessWeight = businessWeight;
        }
    }
}
