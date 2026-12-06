package com.deloitte.its.issueservice.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(implementation = Integer.class, description = "1, 2, or 3 for Low, Medium, or High",
        allowableValues = {"1", "2", "3"})
public enum Priority {
    LOW(1), MEDIUM(2), HIGH(3), CRITICAL(0);

    private final int code;

    Priority(int code) {
        this.code = code;
    }

    @JsonValue
    public Integer code() {
        return code == 0 ? null : code;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Priority fromCode(String value) {
        for (Priority option : values()) {
            if (option.code != 0 && (Integer.toString(option.code).equals(value)
                    || option.name().equals(value))) {
                return option;
            }
        }
        throw new IllegalArgumentException("Invalid Priority");
    }
}
