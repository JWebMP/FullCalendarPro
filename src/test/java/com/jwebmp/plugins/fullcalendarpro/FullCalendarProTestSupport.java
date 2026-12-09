package com.jwebmp.plugins.fullcalendarpro;

import com.jwebmp.core.base.angular.client.AppUtils;
import com.jwebmp.core.base.angular.client.annotations.angular.NgApp;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.services.interfaces.IComponent;
import com.jwebmp.core.base.angular.services.NGApplication;
import com.jwebmp.core.base.angular.services.compiler.setup.AngularAppSetup;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItem;
import com.jwebmp.plugins.fullcalendar.options.resources.FullCalendarResourceItemsList;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

/**
 * Renders the generated Angular client the way the application does, for the Pro calendar test fixtures.
 */
final class FullCalendarProTestSupport {
    static final UUID ROOM = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static JsonNode packageJson;

    private FullCalendarProTestSupport() {}

    /** A concrete Pro calendar that provides one resource. */
    @NgComponent("pro-test-calendar")
    public static class Calendar extends FullCalendarPro<Calendar> {
        public Calendar() {
            super("proCal");
        }

        @Override
        public FullCalendarResourceItemsList getInitialResources() {
            FullCalendarResourceItemsList list = new FullCalendarResourceItemsList();
            list.getResources().add(new FullCalendarResourceItem().setId(ROOM).setTitle("Room 1"));
            return list;
        }
    }

    /** A Pro calendar that has no initial resources. */
    @NgComponent("pro-test-empty-calendar")
    public static class EmptyCalendar extends FullCalendarPro<EmptyCalendar> {
        public EmptyCalendar() {
            super("proEmptyCal");
        }

        @Override
        public FullCalendarResourceItemsList getInitialResources() {
            return null;
        }
    }

    @NgApp(value = "pro-test-app", bootComponent = Calendar.class)
    public static class TestApp extends NGApplication<TestApp> {}

    /** Points the thread at the test application, which the component rendering needs. */
    static void prepare() {
        IComponent.getCurrentAppFile().set(AppUtils.getAppPath(TestApp.class));
        IComponent.app.set(new TestApp());
    }

    static String renderHtml(Object component) {
        prepare();
        return ((com.jwebmp.core.base.ComponentHierarchyBase<?, ?, ?, ?, ?>) component).toString(true);
    }

    /** The package.json that the application generates, parsed. */
    static synchronized JsonNode packageJson() throws IOException {
        if (packageJson == null) {
            new AngularAppSetup(new TestApp()).processPackageJsonFile(TestApp.class);
            var file = AppUtils.getAppPackageJsonPath(TestApp.class, false);
            packageJson = JsonMapper.builder().build().readTree(Files.readString(file.toPath()));
        }
        return packageJson;
    }
}
