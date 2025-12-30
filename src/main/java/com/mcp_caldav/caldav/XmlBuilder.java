package com.mcp_caldav.caldav;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class XmlBuilder {

    private static final String DAV_NS = "DAV:";
    private static final String CALDAV_NS = "urn:ietf:params:xml:ns:caldav";
    private static final String APPLE_NS = "http://apple.com/ns/ical/";
    private static final String CS_NS = "http://calendarserver.org/ns/";

    public static String propfindCalendars() {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <D:propfind xmlns:D="%s" xmlns:C="%s" xmlns:A="%s" xmlns:CS="%s">
              <D:prop>
                <D:resourcetype/>
                <D:displayname/>
                <C:calendar-description/>
                <A:calendar-color/>
                <CS:getctag/>
              </D:prop>
            </D:propfind>
            """.formatted(DAV_NS, CALDAV_NS, APPLE_NS, CS_NS);
    }

    public static String propfindCalendarHome() {
        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <D:propfind xmlns:D="%s" xmlns:C="%s">
              <D:prop>
                <C:calendar-home-set/>
              </D:prop>
            </D:propfind>
            """.formatted(DAV_NS, CALDAV_NS);
    }

    public static String mkcalendar(String displayName, String description, String color, String timezone) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<C:mkcalendar xmlns:D=\"").append(DAV_NS).append("\" ");
        sb.append("xmlns:C=\"").append(CALDAV_NS).append("\" ");
        sb.append("xmlns:A=\"").append(APPLE_NS).append("\">\n");
        sb.append("  <D:set>\n");
        sb.append("    <D:prop>\n");

        if (displayName != null) {
            sb.append("      <D:displayname>").append(escapeXml(displayName)).append("</D:displayname>\n");
        }
        if (description != null) {
            sb.append("      <C:calendar-description>").append(escapeXml(description)).append("</C:calendar-description>\n");
        }
        if (color != null) {
            sb.append("      <A:calendar-color>").append(escapeXml(color)).append("</A:calendar-color>\n");
        }
        if (timezone != null) {
            sb.append("      <C:calendar-timezone>").append(escapeXml(timezone)).append("</C:calendar-timezone>\n");
        }

        sb.append("    </D:prop>\n");
        sb.append("  </D:set>\n");
        sb.append("</C:mkcalendar>");

        return sb.toString();
    }

    public static String proppatch(String displayName, String description, String color) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<D:propertyupdate xmlns:D=\"").append(DAV_NS).append("\" ");
        sb.append("xmlns:C=\"").append(CALDAV_NS).append("\" ");
        sb.append("xmlns:A=\"").append(APPLE_NS).append("\">\n");
        sb.append("  <D:set>\n");
        sb.append("    <D:prop>\n");

        if (displayName != null) {
            sb.append("      <D:displayname>").append(escapeXml(displayName)).append("</D:displayname>\n");
        }
        if (description != null) {
            sb.append("      <C:calendar-description>").append(escapeXml(description)).append("</C:calendar-description>\n");
        }
        if (color != null) {
            sb.append("      <A:calendar-color>").append(escapeXml(color)).append("</A:calendar-color>\n");
        }

        sb.append("    </D:prop>\n");
        sb.append("  </D:set>\n");
        sb.append("</D:propertyupdate>");

        return sb.toString();
    }

    public static String calendarQuery(LocalDateTime start, LocalDateTime end) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <C:calendar-query xmlns:D="%s" xmlns:C="%s">
              <D:prop>
                <D:getetag/>
                <C:calendar-data/>
              </D:prop>
              <C:filter>
                <C:comp-filter name="VCALENDAR">
                  <C:comp-filter name="VEVENT">
                    <C:time-range start="%s" end="%s"/>
                  </C:comp-filter>
                </C:comp-filter>
              </C:filter>
            </C:calendar-query>
            """.formatted(DAV_NS, CALDAV_NS, fmt.format(start), fmt.format(end));
    }

    public static String calendarMultiget(String... hrefs) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<C:calendar-multiget xmlns:D=\"").append(DAV_NS).append("\" xmlns:C=\"").append(CALDAV_NS).append("\">\n");
        sb.append("  <D:prop>\n");
        sb.append("    <D:getetag/>\n");
        sb.append("    <C:calendar-data/>\n");
        sb.append("  </D:prop>\n");

        for (String href : hrefs) {
            sb.append("  <D:href>").append(escapeXml(href)).append("</D:href>\n");
        }

        sb.append("</C:calendar-multiget>");
        return sb.toString();
    }

    public static String freeBusyQuery(LocalDateTime start, LocalDateTime end) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");

        return """
            <?xml version="1.0" encoding="UTF-8"?>
            <C:free-busy-query xmlns:C="%s">
              <C:time-range start="%s" end="%s"/>
            </C:free-busy-query>
            """.formatted(CALDAV_NS, fmt.format(start), fmt.format(end));
    }

    private static String escapeXml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;");
    }
}
