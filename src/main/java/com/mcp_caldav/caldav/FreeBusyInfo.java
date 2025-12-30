package com.mcp_caldav.caldav;

import java.time.LocalDateTime;
import java.util.List;

public record FreeBusyInfo(
    LocalDateTime start,
    LocalDateTime end,
    List<BusyPeriod> busyPeriods
) {
    public record BusyPeriod(
        LocalDateTime start,
        LocalDateTime end,
        String type
    ) {
    }
}
