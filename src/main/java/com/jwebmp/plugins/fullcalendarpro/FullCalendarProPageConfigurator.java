/*
 * Copyright (C) 2017 GedMarc
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jwebmp.plugins.fullcalendarpro;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.plugins.PluginStatus;
import com.jwebmp.core.services.IPage;
import com.jwebmp.core.services.IPageConfigurator;

/**
 * Page configurator of the FullCalendar Premium (scheduler) extension of the Full Calendar plugin. It contributes the
 * npm dependencies of the premium resource views: {@code @fullcalendar/resource-timegrid},
 * {@code @fullcalendar/resource-timeline}, {@code @fullcalendar/resource-daygrid} and {@code @fullcalendar/adaptive}.
 * <p>
 * These packages are not MIT: FullCalendar Premium is licensed separately (commercial, Creative Commons
 * non-commercial or GPL v3), see {@code NOTICE}. They are not redistributed with this plugin.
 */
@PluginInformation(
        pluginName = "Full Calendar Pro",
        pluginUniqueName = "full-calendar-pro",
        pluginDescription =
                "Full Calendar Pro adds the FullCalendar Premium resource views (timeline, resource day grid and resource time grid) to the Full Calendar plugin. FullCalendar Premium needs a separate licence.",
        pluginVersion = "6.1.22",
        pluginDependancyUniqueIDs = "full-calendar",
        pluginCategories = "calendar, scheduler, resources, timeline, event planner, events, ui, web",
        pluginSubtitle = "Resource scheduling views (timeline, resource day grid and time grid) for Full Calendar. ",
        pluginGitUrl = "https://github.com/GedMarc/JWebMP-FullCalendarPlugin",
        pluginSourceUrl = "https://github.com/fullcalendar",
        pluginWikiUrl = "https://github.com/GedMarc/JWebMP-FullCalendarPlugin/wiki",
        pluginOriginalHomepage = "https://fullcalendar.io/",
        pluginSourceDonateUrl = "https://fullcalendar.io/donate/",
        pluginDownloadUrl = "https://mvnrepository.com/artifact/com.jwebmp.plugins/full-calendar-pro",
        pluginIconUrl = "",
        pluginIconImageUrl = "",
        pluginLastUpdatedDate = "2025/10/29",
        pluginGroupId = "com.jwebmp.plugins",
        pluginArtifactId = "full-calendar-pro",
        pluginModuleName = "com.jwebmp.plugins.fullcalendarpro",
        pluginStatus = PluginStatus.Released)
@TsDependency(value = "@fullcalendar/resource-timegrid", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/resource-timeline", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/adaptive", version = "^6.1.22")
@TsDependency(value = "@fullcalendar/resource-daygrid", version = "^6.1.22")

/*

@NgBootImportReference(value = "!resourceDayGridPlugin", reference = "@fullcalendar/resource-daygrid")
@NgBootImportReference(value = "!resourceTimeGridPlugin", reference = "@fullcalendar/resource-timegrid")
@NgBootImportReference(value = "!resourceTimelinePlugin", reference = "@fullcalendar/resource-timeline")
@NgBootImportReference(value = "!adaptivePlugin", reference = "@fullcalendar/adaptive")
*/

/*@NgBootGlobalField("FullCalendarModule.registerPlugins([\n" +
"  resourceTimeGridPlugin,\n" +
"  resourceTimelinePlugin,\n" +
"  resourceDayGridPlugin,\n" +
"  adaptivePlugin\n" +
"])")*/

public class FullCalendarProPageConfigurator implements IPageConfigurator<FullCalendarProPageConfigurator> {
    @Override
    public IPage<?> configure(IPage<?> page) {
        return page;
    }

    @Override
    public boolean enabled() {
        return true;
    }
}
