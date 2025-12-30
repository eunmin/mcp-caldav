package com.mcp_caldav.caldav;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class CalDavService {

    private static final Logger log = LoggerFactory.getLogger(CalDavService.class);
    private static final String CALENDARS_PREFIX = "/calendars/";

    private final CalDavClient client;

    public CalDavService(CalDavClient client) {
        this.client = client;
    }

    private String getUserPath() {
        return CALENDARS_PREFIX + client.getUsername() + "/";
    }

    public List<CalendarInfo> listCalendars() {
        String path = getUserPath();
        String body = XmlBuilder.propfindCalendars();
        String xml = client.propfind(path, body, 1);
        try {
            return XmlParser.parseCalendarList(xml);
        } catch (Exception e) {
            log.error("Failed to parse calendar list: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse calendar list", e);
        }
    }

    public CalendarInfo getCalendar(String calendarId) {
        return listCalendars().stream()
            .filter(c -> c.href().contains("/" + calendarId + "/"))
            .findFirst()
            .orElseThrow(() -> {
                log.error("Calendar not found: {}", calendarId);
                return new RuntimeException("Calendar not found: " + calendarId);
            });
    }

    public String createCalendar(String calendarId, String displayName, String description, String color) {
        String path = getUserPath() + calendarId + "/";
        String body = XmlBuilder.mkcalendar(displayName, description, color, null);
        client.mkcalendar(path, body);
        return "Calendar created: " + calendarId;
    }

    public String updateCalendar(String calendarId, String displayName, String description, String color) {
        String path = getUserPath() + calendarId + "/";
        String body = XmlBuilder.proppatch(displayName, description, color);
        client.proppatch(path, body);
        return "Calendar updated: " + calendarId;
    }

    public String deleteCalendar(String calendarId) {
        String path = getUserPath() + calendarId + "/";
        client.delete(path);
        return "Calendar deleted: " + calendarId;
    }

    public List<EventInfo> listEvents(String calendarId) {
        String path = getUserPath() + calendarId + "/";
        LocalDateTime start = LocalDateTime.now().minusYears(1);
        LocalDateTime end = LocalDateTime.now().plusYears(1);
        String body = XmlBuilder.calendarQuery(start, end);
        String xml = client.report(path, body, 1);
        try {
            return XmlParser.parseEventList(xml);
        } catch (Exception e) {
            log.error("Failed to parse event list: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse event list", e);
        }
    }

    public List<EventInfo> searchEvents(String calendarId, LocalDateTime start, LocalDateTime end) {
        String path = getUserPath() + calendarId + "/";
        String body = XmlBuilder.calendarQuery(start, end);
        String xml = client.report(path, body, 1);
        try {
            return XmlParser.parseEventList(xml);
        } catch (Exception e) {
            log.error("Failed to parse event list: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse event list", e);
        }
    }

    public EventInfo getEvent(String calendarId, String eventUid) {
        String path = getUserPath() + calendarId + "/" + eventUid + ".ics";
        String icalData = client.get(path);
        if (icalData == null || icalData.isEmpty()) {
            log.error("Event not found: {}", eventUid);
            throw new RuntimeException("Event not found: " + eventUid);
        }
        return XmlParser.parseICalEvent(path, null, icalData);
    }

    public String createEvent(
        String calendarId,
        String summary,
        String description,
        String location,
        LocalDateTime dtstart,
        LocalDateTime dtend,
        boolean allDay
    ) {
        String uid = UUID.randomUUID().toString();
        String path = getUserPath() + calendarId + "/" + uid + ".ics";
        String icalData = ICalBuilder.createEvent(uid, summary, description, location, dtstart, dtend, allDay);
        client.put(path, icalData, null);
        return "Event created: " + uid;
    }

    public String updateEvent(
        String calendarId,
        String eventUid,
        String summary,
        String description,
        String location,
        LocalDateTime dtstart,
        LocalDateTime dtend,
        boolean allDay,
        String etag
    ) {
        String path = getUserPath() + calendarId + "/" + eventUid + ".ics";
        String icalData = ICalBuilder.createEvent(eventUid, summary, description, location, dtstart, dtend, allDay);
        client.put(path, icalData, etag);
        return "Event updated: " + eventUid;
    }

    public String deleteEvent(String calendarId, String eventUid) {
        String path = getUserPath() + calendarId + "/" + eventUid + ".ics";
        client.delete(path);
        return "Event deleted: " + eventUid;
    }

    public FreeBusyInfo getFreeBusy(String calendarId, LocalDateTime start, LocalDateTime end) {
        String path = getUserPath() + calendarId + "/";
        String body = XmlBuilder.freeBusyQuery(start, end);
        String xml = client.report(path, body, 0);
        try {
            List<FreeBusyInfo.BusyPeriod> periods = XmlParser.parseFreeBusy(xml);
            return new FreeBusyInfo(start, end, periods);
        } catch (Exception e) {
            log.error("Failed to parse free/busy info: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to parse free/busy info", e);
        }
    }
}
