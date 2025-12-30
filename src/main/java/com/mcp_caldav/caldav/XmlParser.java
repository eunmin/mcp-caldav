package com.mcp_caldav.caldav;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class XmlParser {

    private static final String DAV_NS = "DAV:";
    private static final String CALDAV_NS = "urn:ietf:params:xml:ns:caldav";
    private static final String APPLE_NS = "http://apple.com/ns/ical/";

    public static List<CalendarInfo> parseCalendarList(String xml) throws Exception {
        Document doc = parseDocument(xml);
        List<CalendarInfo> calendars = new ArrayList<>();

        NodeList responses = doc.getElementsByTagNameNS(DAV_NS, "response");
        for (int i = 0; i < responses.getLength(); i++) {
            Element response = (Element) responses.item(i);

            NodeList resourceTypes = response.getElementsByTagNameNS(CALDAV_NS, "calendar");
            if (resourceTypes.getLength() == 0) {
                continue;
            }

            String href = getTextContent(response, DAV_NS, "href");
            String displayName = getTextContent(response, DAV_NS, "displayname");
            String description = getTextContent(response, CALDAV_NS, "calendar-description");
            String color = getTextContent(response, APPLE_NS, "calendar-color");
            String ctag = getTextContent(response, "http://calendarserver.org/ns/", "getctag");

            calendars.add(new CalendarInfo(href, displayName, description, color, ctag));
        }

        return calendars;
    }

    public static List<EventInfo> parseEventList(String xml) throws Exception {
        Document doc = parseDocument(xml);
        List<EventInfo> events = new ArrayList<>();

        NodeList responses = doc.getElementsByTagNameNS(DAV_NS, "response");
        for (int i = 0; i < responses.getLength(); i++) {
            Element response = (Element) responses.item(i);

            String href = getTextContent(response, DAV_NS, "href");
            String etag = getTextContent(response, DAV_NS, "getetag");
            String calendarData = getTextContent(response, CALDAV_NS, "calendar-data");

            if (calendarData != null && !calendarData.isEmpty()) {
                EventInfo event = parseICalEvent(href, etag, calendarData);
                if (event != null) {
                    events.add(event);
                }
            }
        }

        return events;
    }

    public static EventInfo parseICalEvent(String href, String etag, String icalData) {
        try {
            String uid = extractICalProperty(icalData, "UID");
            String summary = extractICalProperty(icalData, "SUMMARY");
            String description = extractICalProperty(icalData, "DESCRIPTION");
            String location = extractICalProperty(icalData, "LOCATION");
            String dtstart = extractICalProperty(icalData, "DTSTART");
            String dtend = extractICalProperty(icalData, "DTEND");

            boolean allDay = dtstart != null && dtstart.length() == 8;
            LocalDateTime startDt = parseDateTime(dtstart);
            LocalDateTime endDt = parseDateTime(dtend);

            return new EventInfo(href, uid, etag, summary, description, location, startDt, endDt, allDay, icalData);
        } catch (Exception e) {
            return null;
        }
    }

    public static List<FreeBusyInfo.BusyPeriod> parseFreeBusy(String xml) throws Exception {
        Document doc = parseDocument(xml);
        List<FreeBusyInfo.BusyPeriod> periods = new ArrayList<>();

        String calendarData = getTextContent(doc.getDocumentElement(), CALDAV_NS, "calendar-data");
        if (calendarData == null || calendarData.isEmpty()) {
            NodeList responses = doc.getElementsByTagNameNS(DAV_NS, "response");
            if (responses.getLength() > 0) {
                calendarData = getTextContent((Element) responses.item(0), CALDAV_NS, "calendar-data");
            }
        }

        if (calendarData != null && !calendarData.isEmpty()) {
            String[] lines = calendarData.split("\r?\n");
            for (String line : lines) {
                if (line.startsWith("FREEBUSY")) {
                    String value = line.substring(line.indexOf(':') + 1);
                    String[] parts = value.split("/");
                    if (parts.length == 2) {
                        LocalDateTime start = parseDateTime(parts[0]);
                        LocalDateTime end = parseDateTime(parts[1]);
                        String type = line.contains("FBTYPE=") ?
                            line.substring(line.indexOf("FBTYPE=") + 7, line.indexOf(':')) : "BUSY";
                        periods.add(new FreeBusyInfo.BusyPeriod(start, end, type));
                    }
                }
            }
        }

        return periods;
    }

    private static String extractICalProperty(String icalData, String property) {
        String[] lines = icalData.split("\r?\n");
        StringBuilder value = new StringBuilder();
        boolean found = false;

        for (String line : lines) {
            if (found && line.startsWith(" ")) {
                value.append(line.substring(1));
            } else if (found) {
                break;
            } else if (line.startsWith(property + ":") || line.startsWith(property + ";")) {
                int colonIndex = line.indexOf(':');
                if (colonIndex > 0) {
                    value.append(line.substring(colonIndex + 1));
                    found = true;
                }
            }
        }

        return value.length() > 0 ? value.toString() : null;
    }

    private static LocalDateTime parseDateTime(String dt) {
        if (dt == null || dt.isEmpty()) {
            return null;
        }

        try {
            dt = dt.replace("Z", "");
            if (dt.length() == 8) {
                return LocalDateTime.parse(dt + "T000000", DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));
            } else if (dt.length() >= 15) {
                return LocalDateTime.parse(dt.substring(0, 15), DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"));
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private static Document parseDocument(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        return builder.parse(new InputSource(new StringReader(xml)));
    }

    private static String getTextContent(Element parent, String namespace, String localName) {
        NodeList nodes = parent.getElementsByTagNameNS(namespace, localName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }
}
