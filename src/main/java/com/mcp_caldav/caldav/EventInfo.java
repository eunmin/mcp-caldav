package com.mcp_caldav.caldav;

import java.time.LocalDateTime;

public record EventInfo(
    String href,
    String uid,
    String etag,
    String summary,
    String description,
    String location,
    LocalDateTime dtstart,
    LocalDateTime dtend,
    boolean allDay,
    String icalData
) {
}
