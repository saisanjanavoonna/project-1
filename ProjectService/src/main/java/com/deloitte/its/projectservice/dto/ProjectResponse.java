
package com.deloitte.its.projectservice.dto;

import com.deloitte.its.projectservice.model.Project;
import java.time.LocalDate;

/** JSON we send back. */
public record ProjectResponse(Integer id, String projectName, LocalDate startDate,
                              LocalDate endDate, Integer projectOwner) {

    public static ProjectResponse from(Project p) {
        return new ProjectResponse(p.getId(), p.getProjectName(), p.getStartDate(),
                                   p.getEndDate(), p.getProjectOwner());
    }
}
