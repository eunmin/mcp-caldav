package com.mcp_caldav.mcp;

import com.mcp_caldav.caldav.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalDavTools {

    private static final Logger log = LoggerFactory.getLogger(CalDavTools.class);
    private static final DateTimeFormatter DT_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final CalDavService calDavService;

    public CalDavTools(CalDavService calDavService) {
        this.calDavService = calDavService;
    }

    @Tool(description = "List all calendars for the authenticated user")
    public String listCalendars() {
        log.info("Executing list_calendars");
        List<CalendarInfo> calendars = calDavService.listCalendars();
        if (calendars == null || calendars.isEmpty()) {
            return "No calendars found.";
        }
        return calendars.stream()
            .map(c -> String.format("- %s (%s)%s",
                c.displayName(),
                extractCalendarId(c.href()),
                c.description() != null ? ": " + c.description() : ""))
            .collect(Collectors.joining("\n"));
    }

    @Tool(description = "Get details of a specific calendar")
    public String getCalendar(
        @ToolParam(description = "The calendar ID") String calendarId
    ) {
        log.info("Executing get_calendar with calendarId: {}", calendarId);
        CalendarInfo calendar = calDavService.getCalendar(calendarId);
        return String.format("""
            Calendar: %s
            ID: %s
            Description: %s
            Color: %s
            """,
            calendar.displayName(),
            extractCalendarId(calendar.href()),
            calendar.description(),
            calendar.color());
    }

    @Tool(description = "Create a new calendar")
    public String createCalendar(
        @ToolParam(description = "The calendar ID (URL-safe string)") String calendarId,
        @ToolParam(description = "Display name for the calendar") String displayName,
        @ToolParam(description = "Optional description", required = false) String description,
        @ToolParam(description = "Optional color in hex format (e.g., #FF0000)", required = false) String color
    ) {
        log.info("Executing create_calendar with calendarId: {}", calendarId);
        return calDavService.createCalendar(calendarId, displayName, description, color);
    }

    @Tool(description = "Update calendar properties")
    public String updateCalendar(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "New display name", required = false) String displayName,
        @ToolParam(description = "New description", required = false) String description,
        @ToolParam(description = "New color in hex format", required = false) String color
    ) {
        log.info("Executing update_calendar with calendarId: {}", calendarId);
        return calDavService.updateCalendar(calendarId, displayName, description, color);
    }

    @Tool(description = "Delete a calendar")
    public String deleteCalendar(
        @ToolParam(description = "The calendar ID to delete") String calendarId
    ) {
        log.info("Executing delete_calendar with calendarId: {}", calendarId);
        return calDavService.deleteCalendar(calendarId);
    }

    @Tool(description = "List all events in a calendar")
    public String listEvents(
        @ToolParam(description = "The calendar ID") String calendarId
    ) {
        log.info("Executing list_events with calendarId: {}", calendarId);
        List<EventInfo> events = calDavService.listEvents(calendarId);
        return formatEventList(events);
    }

    @Tool(description = "Get details of a specific event")
    public String getEvent(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "The event UID") String eventUid
    ) {
        log.info("Executing get_event with calendarId: {}, eventUid: {}", calendarId, eventUid);
        EventInfo event = calDavService.getEvent(calendarId, eventUid);
        return formatEvent(event);
    }

    @Tool(description = "Create a new event")
    public String createEvent(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "Event title/summary") String summary,
        @ToolParam(description = "Start date/time in ISO format (e.g., 2025-01-15T10:00:00)") String dtstart,
        @ToolParam(description = "End date/time in ISO format", required = false) String dtend,
        @ToolParam(description = "Event description", required = false) String description,
        @ToolParam(description = "Event location", required = false) String location,
        @ToolParam(description = "Whether this is an all-day event", required = false) Boolean allDay
    ) {
        log.info("Executing create_event with calendarId: {}, summary: {}", calendarId, summary);
        LocalDateTime start = parseDateTime(dtstart);
        LocalDateTime end = parseDateTime(dtend);
        boolean isAllDay = Boolean.TRUE.equals(allDay);
        return calDavService.createEvent(calendarId, summary, description, location, start, end, isAllDay);
    }

    @Tool(description = "Update an existing event")
    public String updateEvent(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "The event UID to update") String eventUid,
        @ToolParam(description = "Event title/summary") String summary,
        @ToolParam(description = "Start date/time in ISO format") String dtstart,
        @ToolParam(description = "End date/time in ISO format", required = false) String dtend,
        @ToolParam(description = "Event description", required = false) String description,
        @ToolParam(description = "Event location", required = false) String location,
        @ToolParam(description = "Whether this is an all-day event", required = false) Boolean allDay,
        @ToolParam(description = "ETag for conditional update", required = false) String etag
    ) {
        log.info("Executing update_event with calendarId: {}, eventUid: {}", calendarId, eventUid);
        LocalDateTime start = parseDateTime(dtstart);
        LocalDateTime end = parseDateTime(dtend);
        boolean isAllDay = Boolean.TRUE.equals(allDay);
        return calDavService.updateEvent(calendarId, eventUid, summary, description, location, start, end, isAllDay, etag);
    }

    @Tool(description = "Delete an event")
    public String deleteEvent(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "The event UID to delete") String eventUid
    ) {
        log.info("Executing delete_event with calendarId: {}, eventUid: {}", calendarId, eventUid);
        return calDavService.deleteEvent(calendarId, eventUid);
    }

    @Tool(description = "Search events within a time range")
    public String searchEvents(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "Start of time range in ISO format") String start,
        @ToolParam(description = "End of time range in ISO format") String end
    ) {
        log.info("Executing search_events with calendarId: {}, start: {}, end: {}", calendarId, start, end);
        LocalDateTime startDt = parseDateTime(start);
        LocalDateTime endDt = parseDateTime(end);
        List<EventInfo> events = calDavService.searchEvents(calendarId, startDt, endDt);
        return formatEventList(events);
    }

    @Tool(description = "Query free/busy information for a time range")
    public String freeBusy(
        @ToolParam(description = "The calendar ID") String calendarId,
        @ToolParam(description = "Start of time range in ISO format") String start,
        @ToolParam(description = "End of time range in ISO format") String end
    ) {
        log.info("Executing free_busy with calendarId: {}, start: {}, end: {}", calendarId, start, end);
        LocalDateTime startDt = parseDateTime(start);
        LocalDateTime endDt = parseDateTime(end);
        FreeBusyInfo freeBusy = calDavService.getFreeBusy(calendarId, startDt, endDt);

        StringBuilder result = new StringBuilder();
        result.append("Free/Busy Query\n");
        result.append("Range: ").append(freeBusy.start()).append(" to ").append(freeBusy.end()).append("\n\n");

        if (freeBusy.busyPeriods().isEmpty()) {
            result.append("No busy periods found. Time range is free.");
        } else {
            result.append("Busy periods:\n");
            for (FreeBusyInfo.BusyPeriod period : freeBusy.busyPeriods()) {
                result.append(String.format("- %s to %s (%s)\n",
                    period.start(), period.end(), period.type()));
            }
        }
        return result.toString();
    }

    private String extractCalendarId(String href) {
        if (href == null) return "";
        String[] parts = href.split("/");
        for (int i = parts.length - 1; i >= 0; i--) {
            if (!parts[i].isEmpty()) {
                return parts[i];
            }
        }
        return href;
    }

    private String formatEventList(List<EventInfo> events) {
        if (events == null || events.isEmpty()) {
            return "No events found.";
        }
        return events.stream()
            .map(e -> String.format("- [%s] %s (%s - %s)%s",
                e.uid(),
                e.summary(),
                e.dtstart(),
                e.dtend(),
                e.location() != null ? " @ " + e.location() : ""))
            .collect(Collectors.joining("\n"));
    }

    private String formatEvent(EventInfo event) {
        return String.format("""
            Event: %s
            UID: %s
            Start: %s
            End: %s
            Location: %s
            Description: %s
            All Day: %s
            ETag: %s
            """,
            event.summary(),
            event.uid(),
            event.dtstart(),
            event.dtend(),
            event.location(),
            event.description(),
            event.allDay(),
            event.etag());
    }

    private LocalDateTime parseDateTime(String dt) {
        if (dt == null || dt.isEmpty()) {
            return null;
        }
        return LocalDateTime.parse(dt, DT_FORMAT);
    }
}
