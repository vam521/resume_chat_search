package com.resumechat.model.enums;

public enum ExperienceLevel {
    ENTRY("初级/应届"),
    JUNIOR("初级"),
    MID("中级"),
    SENIOR("高级"),
    LEAD("资深/主管"),
    MANAGER("经理"),
    DIRECTOR("总监"),
    EXECUTIVE("高管");

    private final String description;

    ExperienceLevel(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}