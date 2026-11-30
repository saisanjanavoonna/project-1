package com.deloitte.its.projectservice.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** One ROW of the "project" table (matches the ERD). */
@Entity
@Table(name = "project")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String projectName;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;               // optional

    /**
     * A user id from User Service. It is NOT a real foreign key, because the
     * user table is in a different database (user_db). The service layer
     * checks that this user exists.
     */
    @Column(nullable = false)
    private Integer projectOwner;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public Integer getProjectOwner() { return projectOwner; }
    public void setProjectOwner(Integer projectOwner) { this.projectOwner = projectOwner; }
}
