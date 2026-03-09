package com.resumechat.model.enums;

public enum SkillLevel {
    BEGINNER("初级"),
    INTERMEDIATE("中级"),
    ADVANCED("高级"),
    EXPERT("专家级");

    private final String description;

    SkillLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}