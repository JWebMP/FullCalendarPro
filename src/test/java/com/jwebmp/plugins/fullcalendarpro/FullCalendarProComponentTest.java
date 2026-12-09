package com.jwebmp.plugins.fullcalendarpro;

import com.guicedee.client.services.websocket.IGuicedWebSocket;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.plugins.fullcalendarpro.FullCalendarProTestSupport.Calendar;
import com.jwebmp.plugins.fullcalendarpro.FullCalendarProTestSupport.EmptyCalendar;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The {@link FullCalendarPro} component through its public API: the markup, the Angular members it declares, the
 * opt-in resource templates and the server side resource listener.
 */
class FullCalendarProComponentTest {

    private static int count(String text, String part) {
        return text.split(Pattern.quote(part), -1).length - 1;
    }

    @Test
    void rendersAFullCalendarElementBoundToItsOptions() {
        String html = FullCalendarProTestSupport.renderHtml(new Calendar());

        assertTrue(html.startsWith("<full-calendar"), html);
        assertTrue(html.contains("[options]='calendarOptions'"), html);
        assertTrue(html.contains("id='proCal'"), html);
        assertTrue(html.contains("#calendar"), html);
    }

    @Test
    void emitsNoResourceTemplatesUnlessTheyAreEnabled() {
        String html = FullCalendarProTestSupport.renderHtml(new Calendar());

        assertFalse(html.contains("ng-template"), html);
    }

    @Test
    void enablingAllProTemplatesEmitsTheFourResourceSlots() {
        Calendar calendar = new Calendar();

        assertSame(calendar, calendar.enableAllProTemplates());
        String html = FullCalendarProTestSupport.renderHtml(calendar);

        for (String slot : List.of(
                "#resourceLabelContent", "#resourceAreaHeaderContent", "#resourceAreaColumnHeader", "#resourceAreaColumnCell")) {
            assertEquals(1, count(html, "<ng-template " + slot + " "), slot + " in " + html);
        }
        assertTrue(calendar.isEnableResourceLabelTemplate());
        assertTrue(calendar.isEnableResourceAreaHeaderTemplate());
        assertTrue(calendar.isEnableResourceAreaColumnTemplates());
    }

    @Test
    void eachTemplateFlagEnablesOnlyItsOwnSlot() {
        Calendar calendar = new Calendar().setEnableResourceAreaHeaderTemplate(true);

        String html = FullCalendarProTestSupport.renderHtml(calendar);

        assertTrue(html.contains("#resourceAreaHeaderContent"), html);
        assertFalse(html.contains("#resourceLabelContent"), html);
        assertFalse(html.contains("#resourceAreaColumnHeader"), html);
        assertFalse(calendar.isEnableResourceLabelTemplate());
    }

    @Test
    void theTemplateSettersReturnTheSameInstance() {
        Calendar calendar = new Calendar();

        assertSame(calendar, calendar.setEnableResourceLabelTemplate(true));
        assertSame(calendar, calendar.setEnableResourceAreaHeaderTemplate(true));
        assertSame(calendar, calendar.setEnableResourceAreaColumnTemplates(true));
        assertSame(calendar, calendar.setEnableResourceLabelTemplate(false));
        assertFalse(calendar.isEnableResourceLabelTemplate());
    }

    @Test
    void renderingTwiceDoesNotDuplicateTheTemplates() {
        Calendar calendar = new Calendar().enableAllProTemplates();

        FullCalendarProTestSupport.renderHtml(calendar);
        String second = FullCalendarProTestSupport.renderHtml(calendar);

        assertEquals(1, count(second, "<ng-template #resourceLabelContent "), second);
    }

    @Test
    void theClientAsksForTheResourcesTheOptionsAndTheEvents() {
        String fetch = String.join("\n", new Calendar().methods());

        assertTrue(fetch.contains("fetchData()"), fetch);
        assertTrue(fetch.contains("this.listenerName + 'Resources'"), fetch);
        assertTrue(fetch.contains("this.listenerName + 'Options'"), fetch);
        assertTrue(fetch.contains("className: this.clazzName"), fetch);
    }

    @Test
    void declaresTheResourcesSubscriptionNextToTheBaseFields() {
        List<String> fields = new Calendar().fields();

        assertTrue(fields.stream().anyMatch(f -> f.contains("subscriptionResources? : Subscription")), fields.toString());
        assertTrue(fields.stream().anyMatch(f -> f.contains("private listenerName = 'proCal';")), fields.toString());
        assertTrue(fields.stream().anyMatch(f -> f.contains("calendarOptionsOriginal: CalendarOptions")), fields.toString());
    }

    @Test
    void registersAServerListenerForTheResourcesOfTheCalendar() {
        FullCalendarProTestSupport.renderHtml(new Calendar());

        assertTrue(IGuicedWebSocket.isWebSocketReceiverRegistered("proCalResources"));
        assertTrue(IGuicedWebSocket.isWebSocketReceiverRegistered("proCal"), "the base calendar events listener");
    }

    @Test
    void theResourcesListenerRespondsWithTheInitialResourcesOfTheCalendar() {
        FullCalendarProTestSupport.renderHtml(new Calendar());
        var receiver = IGuicedWebSocket.getMessagesListeners().get("proCalResources");
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(Calendar.class.getName());
        call.getUnknownFields().put("listenerName", "proCalResources");
        AjaxResponse<?> response = new AjaxResponse<>();

        @SuppressWarnings({"unchecked", "rawtypes"})
        AjaxResponse<?> result = (AjaxResponse<?>) ((com.jwebmp.core.base.angular.implementations.WebSocketAbstractCallReceiver) receiver)
                .action(call, response)
                .await()
                .indefinitely();

        assertNotNull(result);
        String data = String.valueOf(result.getDataReturns());
        assertTrue(data.contains("Room 1"), data);
        assertTrue(data.contains(FullCalendarProTestSupport.ROOM.toString()), data);
    }

    @Test
    void aCalendarWithoutInitialResourcesAnswersNothing() {
        FullCalendarProTestSupport.renderHtml(new EmptyCalendar());
        var receiver = IGuicedWebSocket.getMessagesListeners().get("proEmptyCalResources");
        AjaxCall<?> call = new AjaxCall<>();
        call.setClassName(EmptyCalendar.class.getName());
        call.getUnknownFields().put("listenerName", "proEmptyCalResources");

        @SuppressWarnings({"unchecked", "rawtypes"})
        Object result = ((com.jwebmp.core.base.angular.implementations.WebSocketAbstractCallReceiver) receiver)
                .action(call, new AjaxResponse<>())
                .await()
                .indefinitely();

        assertNull(result);
    }
}
