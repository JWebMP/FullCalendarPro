package com.jwebmp.plugins.fullcalendarpro;

import com.jwebmp.plugins.fullcalendarpro.FullCalendarProTestSupport.Calendar;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The Angular files that the Pro calendar generates: the imports of the component against the dependencies of the
 * generated package.json.
 */
class FullCalendarProAngularOutputTest {

    private static final Pattern IMPORT_SOURCE =
            Pattern.compile("^import\\s+(?:[^'\\n]*?\\s+from\\s+)?'([^']*)'", Pattern.MULTILINE);

    private static String packageOf(String specifier) {
        String[] parts = specifier.split("/");
        return specifier.startsWith("@") ? parts[0] + "/" + parts[1] : parts[0];
    }

    private static String renderTs() {
        FullCalendarProTestSupport.prepare();
        Calendar calendar = new Calendar();
        calendar.toString(0);
        return calendar.renderClassTs().toString();
    }

    @Test
    void theComponentImportsEachPremiumPlugin() {
        String ts = renderTs();

        assertTrue(ts.contains("import resourceDayGridPlugin from '@fullcalendar/resource-daygrid'"), ts);
        assertTrue(ts.contains("import resourceTimeGridPlugin from '@fullcalendar/resource-timegrid'"), ts);
        assertTrue(ts.contains("import resourceTimelinePlugin from '@fullcalendar/resource-timeline'"), ts);
        assertTrue(ts.contains("import adaptivePlugin from '@fullcalendar/adaptive'"), ts);
    }

    @Test
    void everyFullCalendarPackageTheComponentImportsIsInThePackageJson() throws Exception {
        JsonNode dependencies = FullCalendarProTestSupport.packageJson().get("dependencies");
        Set<String> undeclared = new TreeSet<>();
        Matcher matcher = IMPORT_SOURCE.matcher(renderTs());
        int checked = 0;
        while (matcher.find()) {
            String name = packageOf(matcher.group(1));
            if (name.startsWith("@fullcalendar/")) {
                checked++;
                if (!dependencies.has(name)) {
                    undeclared.add(name);
                }
            }
        }

        assertTrue(checked >= 8, "the component should import the base and the premium plugins, found " + checked);
        assertEquals(Set.of(), undeclared, "imported by the generated component but not in package.json");
    }

    @Test
    void thePackageJsonPinsThePremiumPackagesToTheSixLine() throws Exception {
        JsonNode dependencies = FullCalendarProTestSupport.packageJson().get("dependencies");

        for (String name : Set.of("resource-daygrid", "resource-timegrid", "resource-timeline", "adaptive")) {
            assertEquals("^6.1.22", dependencies.get("@fullcalendar/" + name).asString(), name);
        }
        assertEquals("^6.1.22", dependencies.get("@fullcalendar/core").asString());
        assertEquals("^6.1.22", dependencies.get("@fullcalendar/angular").asString());
    }
}
