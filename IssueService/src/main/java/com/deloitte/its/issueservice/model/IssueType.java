package com.deloitte.its.issueservice.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(implementation = Integer.class, description = "1, 2, or 3 for Bug, Task, or Story",
        allowableValues = {"1", "2", "3"})
public enum IssueType {
    BUG(1), STORY(3), TASK(2), EPIC(0);

    private final int code;

    IssueType(int code) {
        this.code = code;
    }

    @JsonValue
    public Integer code() {
        return code == 0 ? null : code;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static IssueType fromCode(String value) {
        for (IssueType option : values()) {
            if (option.code != 0 && (Integer.toString(option.code).equals(value)
                    || option.name().equals(value))) {
                return option;
            }
        }
        throw new IllegalArgumentException("Invalid IssueType");
    }
}
