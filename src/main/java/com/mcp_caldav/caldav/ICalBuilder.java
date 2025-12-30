package com.mcp_caldav.caldav;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class ICalBuilder {

    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static String createEvent(
        String uid,
        String summary,
        String description,
        String location,
        LocalDateTime dtstart,
        LocalDateTime dtend,
        boolean allDay
    ) {
        if (uid == null || uid.isEmpty()) {
            uid = UUID.randomUUID().toString();
        }

        StringBuilder sb = new StringBuilder();
        sb.append("BEGIN:VCALENDAR\r\n");
        sb.append("VERSION:2.0\r\n");
        sb.append("PRODID:-//MCP CalDAV//EN\r\n");
        sb.append("BEGIN:VEVENT\r\n");
        sb.append("UID:").append(uid).append("\r\n");

        if (allDay) {
            sb.append("DTSTART;VALUE=DATE:").append(DATE_FORMAT.format(dtstart)).append("\r\n");
            if (dtend != null) {
                sb.append("DTEND;VALUE=DATE:").append(DATE_FORMAT.format(dtend)).append("\r\n");
            }
        } else {
            sb.append("DTSTART:").append(DT_FORMAT.format(dtstart)).append("\r\n");
            if (dtend != null) {
                sb.append("DTEND:").append(DT_FORMAT.format(dtend)).append("\r\n");
            }
        }

        if (summary != null && !summary.isEmpty()) {
            sb.append("SUMMARY:").append(foldLine(summary)).append("\r\n");
        }
        if (description != null && !description.isEmpty()) {
            sb.append("DESCRIPTION:").append(foldLine(description)).append("\r\n");
        }
        if (location != null && !location.isEmpty()) {
            sb.append("LOCATION:").append(foldLine(location)).append("\r\n");
        }

        sb.append("DTSTAMP:").append(DT_FORMAT.format(LocalDateTime.now())).append("Z\r\n");
        sb.append("END:VEVENT\r\n");
        sb.append("END:VCALENDAR\r\n");

        return sb.toString();
    }

    private static String foldLine(String text) {
        if (text == null) return "";
        return text.replace("\n", "\\n").replace(",", "\\,").replace(";", "\\;");
    }
}
