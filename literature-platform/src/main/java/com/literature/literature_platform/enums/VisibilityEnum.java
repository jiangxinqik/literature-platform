package com.literature.literature_platform.enums;

public enum VisibilityEnum {
    PUBLIC("PUBLIC", "公开"),
    PRIVATE("PRIVATE", "私密"),
    PAID("PAID", "付费");

    private final String code;
    private final String desc;

    VisibilityEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() { return code; }
    public String getDesc() { return desc; }

    public static String getDescByCode(String code) {
        for (VisibilityEnum e : values()) {
            if (e.code.equals(code)) return e.desc;
        }
        return null;
    }
}