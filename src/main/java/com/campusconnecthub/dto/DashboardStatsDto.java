package com.campusconnecthub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStatsDto {
    private long totalEvents;
    private long totalClubs;
    private long totalAnnouncements;
    private long totalOpportunities;
    private long totalUsers;
    private long registeredEventsCount;
    private long joinedClubsCount;
    private long totalEventRegistrations;
    private long totalClubMembers;
}
