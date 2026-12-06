
package com.deloitte.its.projectservice.dto;

import java.util.Map;

public record ProjectInsights(Integer projectId, String projectName, int totalIssues,
                              int totalStoryPoints, Map<String, Long> byStatus,
                              Map<String, Long> byPriority, Map<String, Long> byType) { }
