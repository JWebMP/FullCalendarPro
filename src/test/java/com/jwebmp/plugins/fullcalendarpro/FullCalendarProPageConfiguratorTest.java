package com.jwebmp.plugins.fullcalendarpro;

import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependencies;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * What the Pro plugin contributes to an application: the FullCalendar Premium npm packages, and the licence notice
 * that has to accompany them.
 */
class FullCalendarProPageConfiguratorTest {

    private static final Class<?> CONFIGURATOR = FullCalendarProPageConfigurator.class;

    private static Map<String, String> declared() {
        Map<String, String> dependencies = new TreeMap<>();
        TsDependency[] all = CONFIGURATOR.isAnnotationPresent(TsDependencies.class)
                ? CONFIGURATOR.getAnnotation(TsDependencies.class).value()
                : CONFIGURATOR.getAnnotationsByType(TsDependency.class);
        for (TsDependency dependency : all) {
            dependencies.put(dependency.value(), dependency.version());
        }
        return dependencies;
    }

    @Test
    void declaresTheFourPremiumPackagesOnTheLatestSixLine() {
        assertEquals(
                Map.of(
                        "@fullcalendar/adaptive", "^6.1.22",
                        "@fullcalendar/resource-daygrid", "^6.1.22",
                        "@fullcalendar/resource-timegrid", "^6.1.22",
                        "@fullcalendar/resource-timeline", "^6.1.22"),
                declared());
    }

    @Test
    void everyDeclaredPackageIsListedInTheNoticeAsNeedingASeparateLicence() throws Exception {
        String notice = Files.readString(Path.of("NOTICE"));

        assertTrue(notice.contains("Separate licence required"), "the notice must state that a licence is required");
        for (String name : declared().keySet()) {
            String line = Arrays.stream(notice.split("\\R"))
                    .filter(l -> l.contains(name + " "))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(name + " is not listed in NOTICE"));
            assertTrue(line.contains("SEE LICENSE IN LICENSE.md"), name + " must be marked as non-MIT: " + line);
        }
    }

    @Test
    void thePluginInformationNamesTheProPluginAndItsDependency() {
        PluginInformation info = CONFIGURATOR.getAnnotation(PluginInformation.class);

        assertEquals("Full Calendar Pro", info.pluginName());
        assertEquals("full-calendar-pro", info.pluginUniqueName());
        assertEquals("6.1.22", info.pluginVersion());
        assertEquals("full-calendar", info.pluginDependancyUniqueIDs());
        assertEquals("com.jwebmp.plugins.fullcalendarpro", info.pluginModuleName());
    }

    @Test
    void isProvidedToTheModuleSystemAsAPageConfigurator() {
        var provided = CONFIGURATOR.getModule().getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .flatMap(p -> p.providers().stream())
                .toList();

        assertEquals(List.of(CONFIGURATOR.getName()), provided);
        assertTrue(new FullCalendarProPageConfigurator().enabled());
    }

    @Test
    void theDeclaredPackagesAreAllPremiumOnes() {
        Set<String> packages = declared().keySet();

        assertTrue(packages.stream().allMatch(p -> p.startsWith("@fullcalendar/")));
        assertFalse(packages.contains("@fullcalendar/core"), "the MIT core belongs to the Full Calendar plugin");
    }
}
