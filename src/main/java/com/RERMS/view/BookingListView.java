package com.RERMS.view;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.service.BookingService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "bookings", layout = MainLayout.class)
public class BookingListView extends VerticalLayout {

    private final BookingService bookingService;
    private Grid<Booking> grid;
    private Div statsRow;
    private ComboBox<String> statusFilter;

    public BookingListView(BookingService bookingService) {
        this.bookingService = bookingService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("modern-card");

        H2 title = new H2("My Rental Applications");
        title.addClassName("section-title");

        statsRow = createStatsRow();
        statusFilter = createStatusFilter();
        grid = createGrid();

        Div filterRow = new Div(statusFilter);
        filterRow.getStyle().set("margin-bottom", "16px");

        add(title, statsRow, filterRow, grid);
    }

    private Div createStatsRow() {
        List<Booking> all = loadBookings();
        long total = all.size();
        long active = all.stream().filter(b -> b.getStatus() == BookingStatus.ACTIVE).count();
        long pending = all.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long rejected = all.stream().filter(b -> b.getStatus() == BookingStatus.REJECTED).count();

        Div row = new Div();
        row.getStyle().set("display", "flex").set("gap", "16px").set("flex-wrap", "wrap").set("margin-bottom", "20px");

        row.add(createStatCard("Total Bookings", String.valueOf(total), "#667eea"),
                createStatCard("Active", String.valueOf(active), "#28a745"),
                createStatCard("Pending", String.valueOf(pending), "#ffc107"),
                createStatCard("Rejected", String.valueOf(rejected), "#dc3545"));
        return row;
    }

    private Div createStatCard(String label, String value, String color) {
        Div card = new Div();
        card.addClassName("stat-card");
        card.getStyle().set("background", "linear-gradient(135deg, " + color + " 0%, " + color + "dd 100%)");
        Span valSpan = new Span(value);
        valSpan.addClassName("stat-value");
        Span labelSpan = new Span(label);
        labelSpan.addClassName("stat-label");
        card.add(valSpan, labelSpan);
        return card;
    }

    private ComboBox<String> createStatusFilter() {
        ComboBox<String> filter = new ComboBox<>("Filter by Status");
        filter.setItems(java.util.stream.Stream.concat(java.util.stream.Stream.of("All"), java.util.Arrays.stream(BookingStatus.values()).map(Enum::name)).toList());
        filter.setValue("All");
        filter.setWidth("250px");
        filter.addValueChangeListener(e -> refreshGrid());
        return filter;
    }

    private Grid<Booking> createGrid() {
        Grid<Booking> g = new Grid<>(Booking.class);
        g.setWidthFull();
        g.addClassName("striped-grid");
        g.removeAllColumns();

        g.addComponentColumn(b -> {
            Span s = new Span(b.getProperty().getType().name().replace("_", " "));
            s.getStyle().set("font-weight", "500");
            return s;
        }).setHeader("Property Type").setSortable(true);

        g.addColumn(Booking::getStartDate).setHeader("Start Date").setSortable(true);
        g.addColumn(Booking::getFinishDate).setHeader("End Date").setSortable(true);

        g.addComponentColumn(b -> createStatusBadge(b.getStatus())).setHeader("Status").setSortable(true);

        g.addComponentColumn(this::createActions).setHeader("Actions").setWidth("200px");

        g.setItems(loadBookings());
        return g;
    }

    private Span createStatusBadge(BookingStatus status) {
        Span badge = new Span(status.name());
        badge.getStyle().set("font-size", "12px").set("font-weight", "600")
                .set("padding", "4px 12px").set("border-radius", "12px");
        switch (status) {
            case ACTIVE -> badge.getStyle().set("background", "#d4edda").set("color", "#155724");
            case PENDING -> badge.getStyle().set("background", "#fff3cd").set("color", "#856404");
            case APPROVED -> badge.getStyle().set("background", "#d1ecf1").set("color", "#0c5460");
            case REJECTED -> badge.getStyle().set("background", "#f8d7da").set("color", "#721c24");
            case CANCELLED -> badge.getStyle().set("background", "#e2e3e5").set("color", "#383d41");
            case RELEASED, COMPLETED -> badge.getStyle().set("background", "#cce5ff").set("color", "#004085");
        }
        return badge;
    }

    private HorizontalLayout createActions(Booking booking) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        if (booking.getStatus() == BookingStatus.ACTIVE) {
            Button extendBtn = new Button("Extend", VaadinIcon.CLOCK.create());
            extendBtn.addClassName("btn-primary");
            extendBtn.getStyle().set("padding", "6px 14px").set("font-size", "12px");
            extendBtn.addClickListener(e -> openExtendDialog(booking));

            Button releaseBtn = new Button("Release", VaadinIcon.EXIT.create());
            releaseBtn.addClassName("btn-danger");
            releaseBtn.getStyle().set("padding", "6px 14px").set("font-size", "12px");
            releaseBtn.addClickListener(e -> openReleaseDialog(booking));

            actions.add(extendBtn, releaseBtn);
        } else if (booking.getStatus() == BookingStatus.PENDING) {
            Button cancelBtn = new Button("Cancel", VaadinIcon.CLOSE_CIRCLE.create());
            cancelBtn.addClassName("btn-danger");
            cancelBtn.getStyle().set("padding", "6px 14px").set("font-size", "12px");
            cancelBtn.addClickListener(e -> {
                bookingService.cancelBooking(booking.getId());
                Notification.show("Booking cancelled", 3000, Notification.Position.MIDDLE);
                refreshGrid();
            });
            actions.add(cancelBtn);
        } else {
            Span statusOnly = new Span("—");
            statusOnly.getStyle().set("color", "#999").set("font-size", "13px");
            actions.add(statusOnly);
        }

        return actions;
    }

    private void openExtendDialog(Booking booking) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Extend Rental – " + booking.getProperty().getType().name().replace("_", " "));
        dialog.setWidth("450px");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        Span info = new Span("Current end date: " + booking.getFinishDate());
        info.getStyle().set("color", "#666").set("font-size", "14px");

        DatePicker newEndDate = new DatePicker("New End Date");
        newEndDate.setWidthFull();

        HorizontalLayout buttons = new HorizontalLayout();
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttons.setSpacing(true);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addClassName("btn-outline");
        cancelBtn.getStyle().set("padding", "8px 20px");

        Button confirmBtn = new Button("Extend & Pay", e -> {
            if (newEndDate.isEmpty()) {
                Notification.show("Please select a new end date", 3000, Notification.Position.MIDDLE);
                return;
            }
            Date newDate = Date.from(newEndDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant());
            bookingService.extendBooking(booking.getId(), newDate);
            dialog.close();
            Notification.show("Rental extended successfully!", 3000, Notification.Position.MIDDLE);
            refreshGrid();
        });
        confirmBtn.addClassName("btn-success");
        confirmBtn.getStyle().set("padding", "8px 20px");

        buttons.add(cancelBtn, confirmBtn);
        content.add(info, newEndDate, buttons);
        dialog.add(content);
        dialog.open();
    }

    private void openReleaseDialog(Booking booking) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Release Property");
        dialog.setWidth("420px");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        Span confirmMsg = new Span("Are you sure you want to release this property? " +
                "The property will become available for new tenants.");
        confirmMsg.getStyle().set("color", "#555").set("font-size", "14px");

        HorizontalLayout buttons = new HorizontalLayout();
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        buttons.setSpacing(true);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addClassName("btn-outline");
        cancelBtn.getStyle().set("padding", "8px 20px");

        Button confirmBtn = new Button("Yes, Release", e -> {
            bookingService.releaseProperty(booking.getId());
            dialog.close();
            Notification.show("Property released successfully!", 3000, Notification.Position.MIDDLE);
            refreshGrid();
        });
        confirmBtn.addClassName("btn-danger");
        confirmBtn.getStyle().set("padding", "8px 20px");

        buttons.add(cancelBtn, confirmBtn);
        content.add(confirmMsg, buttons);
        dialog.add(content);
        dialog.open();
    }

    private void refreshGrid() {
        List<Booking> all = loadBookings();
        String filter = statusFilter.getValue();
        if (!"All".equals(filter)) {
            BookingStatus status = BookingStatus.valueOf(filter);
            all = all.stream().filter(b -> b.getStatus() == status).collect(Collectors.toList());
        }
        grid.setItems(all);
        updateStats(all);
    }

    private void updateStats(List<Booking> bookings) {
        long total = bookings.size();
        long active = bookings.stream().filter(b -> b.getStatus() == BookingStatus.ACTIVE).count();
        long pending = bookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long rejected = bookings.stream().filter(b -> b.getStatus() == BookingStatus.REJECTED).count();
        statsRow.removeAll();
        statsRow.add(createStatCard("Total Bookings", String.valueOf(total), "#667eea"),
                createStatCard("Active", String.valueOf(active), "#28a745"),
                createStatCard("Pending", String.valueOf(pending), "#ffc107"),
                createStatCard("Rejected", String.valueOf(rejected), "#dc3545"));
    }

    private List<Booking> loadBookings() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            return bookingService.findByUser(user);
        }
        return bookingService.getAllBookings();
    }
}
