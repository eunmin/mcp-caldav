package com.mcp_caldav.caldav;

public record CalendarInfo(
    String href,
    String displayName,
    String description,
    String color,
    String ctag
) {
}
