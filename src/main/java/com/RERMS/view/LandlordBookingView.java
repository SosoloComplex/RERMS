package com.RERMS.view;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.service.BookingService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;

import java.util.List;

@Route(value = "landlord-bookings", layout = MainLayout.class)
public class LandlordBookingView extends VerticalLayout {

    private final BookingService bookingService;
    private Grid<Booking> grid;
    private ComboBox<String> statusFilter;
    private Span pendingCount;
    private Span activeCount;
    private Span rejectedCount;

    public LandlordBookingView(BookingService bookingService) {
        this.bookingService = bookingService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);

        buildHeader();
        buildSummaryCards();
        buildFilter();
        buildGrid();

        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.textContent = `" +
            "  .striped-grid vaadin-grid vaadin-grid-row:nth-child(even) { background-color: #f2f2f2; }" +
            "  .striped-grid vaadin-grid vaadin-grid-row:nth-child(odd) { background-color: #ffffff; }" +
            "  .striped-grid vaadin-grid vaadin-grid-row:hover { background-color: #e6f7ff !important; }" +
            "  [theme='dark'] .striped-grid vaadin-grid vaadin-grid-row:nth-child(even) {" +
            "    background-color: #1a1a3e !important;" +
            "  }" +
            "  [theme='dark'] .striped-grid vaadin-grid vaadin-grid-row:nth-child(odd) {" +
            "    background-color: #16213e !important;" +
            "  }" +
            "  [theme='dark'] .striped-grid vaadin-grid vaadin-grid-row:hover {" +
            "    background-color: #0d3461 !important;" +
            "  }" +
            "`; document.head.appendChild(s);"
        );
        grid.addClassName("striped-grid");
    }

    private void buildHeader() {
        H2 title = new H2("Booking Requests");
        title.addClassName("section-title");
        add(title);
    }

    private void buildSummaryCards() {
        HorizontalLayout cards = new HorizontalLayout();
        cards.setWidthFull();
        cards.getStyle().set("gap", "16px");

        pendingCount = new Span("0");
        activeCount = new Span("0");
        rejectedCount = new Span("0");

        cards.add(createStatCard("Pending", pendingCount, "badge-warning"));
        cards.add(createStatCard("Active", activeCount, "badge-success"));
        cards.add(createStatCard("Rejected", rejectedCount, "badge-danger"));

        add(cards);
    }

    private Div createStatCard(String label, Span count, String badgeClass) {
        Div card = new Div();
        card.addClassName("stat-card");
        card.getStyle()
                .set("flex", "1")
                .set("padding", "20px")
                .set("text-align", "center");

        count.addClassName(badgeClass);
        count.getStyle()
                .set("font-size", "32px")
                .set("font-weight", "bold")
                .set("display", "block");

        Span labelSpan = new Span(label);
        labelSpan.getStyle()
                .set("font-size", "14px")
                .set("color", "#666")
                .set("margin-top", "4px")
                .set("display", "block");

        card.add(count, labelSpan);
        return card;
    }

    private void buildFilter() {
        statusFilter = new ComboBox<>("Filter by Status");
        statusFilter.setItems("All", "PENDING", "ACTIVE", "APPROVED", "REJECTED", "CANCELLED");
        statusFilter.setValue("All");
        statusFilter.setWidth("200px");
        statusFilter.addValueChangeListener(e -> refreshGrid());

        HorizontalLayout filterRow = new HorizontalLayout(statusFilter);
        filterRow.setWidthFull();
        filterRow.setAlignItems(FlexComponent.Alignment.END);
        add(filterRow);
    }

    private void buildGrid() {
        Div wrapper = new Div();
        wrapper.addClassName("modern-card");
        wrapper.setWidthFull();
        wrapper.getStyle().set("padding", "16px");

        grid = new Grid<>(Booking.class);
        grid.setWidthFull();
        grid.removeAllColumns();
        grid.addColumn(b -> b.getProperty().getType().name().replace("_", " ")).setHeader("Property");
        grid.addColumn(b -> b.getUser().getFirstName() + " " + b.getUser().getLastName()).setHeader("Tenant");
        grid.addColumn(b -> b.getUser().getEmail()).setHeader("Email");
        grid.addColumn(b -> b.getUser().getPhoneNumber()).setHeader("Phone");
        grid.addColumn(Booking::getStartDate).setHeader("Start Date");
        grid.addColumn(Booking::getFinishDate).setHeader("End Date");
        grid.addColumn(Booking::getStatus).setHeader("Status");

        grid.addComponentColumn(booking -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "8px");

            if (booking.getStatus() == BookingStatus.PENDING) {
                Button approveBtn = new Button("Approve");
                approveBtn.addClassName("btn-success");
                approveBtn.getStyle().set("font-size", "12px");
                approveBtn.addClickListener(e -> {
                    bookingService.approveBooking(booking.getId());
                    Notification.show("Booking approved! Tenant has been notified.", 3000, Notification.Position.MIDDLE);
                    refreshGrid();
                });

                Button rejectBtn = new Button("Reject");
                rejectBtn.addClassName("btn-danger");
                rejectBtn.getStyle().set("font-size", "12px");
                rejectBtn.addClickListener(e -> {
                    bookingService.rejectBooking(booking.getId());
                    Notification.show("Booking rejected. Tenant has been notified.", 3000, Notification.Position.MIDDLE);
                    refreshGrid();
                });

                actions.add(approveBtn, rejectBtn);
            } else {
                String badgeClass = switch (booking.getStatus()) {
                    case ACTIVE, APPROVED -> "badge-success";
                    case REJECTED, CANCELLED -> "badge-danger";
                    default -> "badge-secondary";
                };
                Span statusSpan = new Span(booking.getStatus().name());
                statusSpan.addClassName(badgeClass);
                actions.add(statusSpan);
            }

            return actions;
        }).setHeader("Actions");

        wrapper.add(grid);
        add(wrapper);
        refreshGrid();
    }

    private void refreshGrid() {
        List<Booking> allBookings = loadBookings();
        String filter = statusFilter.getValue();

        List<Booking> filtered;
        if (filter == null || "All".equals(filter)) {
            filtered = allBookings;
        } else {
            BookingStatus status = BookingStatus.valueOf(filter);
            filtered = allBookings.stream()
                    .filter(b -> b.getStatus() == status)
                    .toList();
        }

        grid.setItems(filtered);

        long pend = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long act = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.ACTIVE).count();
        long rej = allBookings.stream().filter(b -> b.getStatus() == BookingStatus.REJECTED).count();

        pendingCount.setText(String.valueOf(pend));
        activeCount.setText(String.valueOf(act));
        rejectedCount.setText(String.valueOf(rej));
    }

    private List<Booking> loadBookings() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            return bookingService.findBookingsByPropertyOwner(user);
        }
        return List.of();
    }
}