package com.jwebmp.plugins.fullcalendarpro;

import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEvent;
import com.jwebmp.plugins.fullcalendar.events.FullCalendarSelectEventInfo;

/** The select handler of the example calendars. */
public class ExampleSelectEvent extends FullCalendarSelectEvent {
    @Override
    public void onSelect(AjaxCall<?> call, AjaxResponse<?> response, FullCalendarSelectEventInfo selectEvent) {
        // the example does nothing with the selection
    }
}
