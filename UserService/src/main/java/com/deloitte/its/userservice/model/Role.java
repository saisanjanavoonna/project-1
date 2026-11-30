package com.deloitte.its.userservice.model;

/**
 * The two kinds of user. The ERD stores role as TINYINT, so the database saves the
 * POSITION of the value: PROJECT_OWNER = 0, ASSIGNEE = 1.
 * Never reorder these. Only add new values at the END.
 */
public enum Role {
    PROJECT_OWNER,
    ASSIGNEE
}
