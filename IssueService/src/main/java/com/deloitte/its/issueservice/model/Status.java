package com.deloitte.its.issueservice.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(implementation = Integer.class, description = "1, 2, 3, or 4 for To-Do, Development, Testing, or Completed",
        allowableValues = {"1", "2", "3", "4"})
public enum Status {
    TO_DO(1), IN_PROGRESS(2), IN_REVIEW(3), DONE(4);

    private final int code;

    Status(int code) {
        this.code = code;
    }

    @JsonValue
    public Integer code() {
        return code == 0 ? null : code;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static Status fromCode(String value) {
        for (Status option : values()) {
            if (option.code != 0 && (Integer.toString(option.code).equals(value)
                    || option.name().equals(value))) {
                return option;
            }
        }
        throw new IllegalArgumentException("Invalid Status");
    }
}
