package com.RERMS.view;

import com.RERMS.model.*;
import com.RERMS.service.*;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Route(value = "dashboard", layout = MainLayout.class)
public class DefaultView extends VerticalLayout {

    private static final Logger LOG = Logger.getLogger(DefaultView.class.getName());
    private final PropertyService propertyService;
    private final BookingService bookingService;
    private final UserService userService;
    private final PaymentService paymentService;
    private final FavoriteService favoriteService;
    private final ReviewService reviewService;
    private final User currentUser;

    public DefaultView(PropertyService propertyService, BookingService bookingService,
                       UserService userService, PaymentService paymentService,
                       FavoriteService favoriteService, ReviewService reviewService) {
        this.propertyService = propertyService;
        this.bookingService = bookingService;
        this.userService = userService;
        this.paymentService = paymentService;
        this.favoriteService = favoriteService;
        this.reviewService = reviewService;
        this.currentUser = SessionManager.getCurrentUser();

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        if (currentUser == null) {
            add(new H2("Welcome to RERMS"));
            return;
        }

        switch (currentUser.getRole()) {
            case TENANT:
                buildTenantDashboard();
                break;
            case LANDLORD:
                buildLandlordDashboard();
                break;
            case ADMIN:
                buildAdminDashboard();
                break;
        }
    }

    private void buildTenantDashboard() {
        H2 welcome = new H2("Welcome back, " + (currentUser.getFirstName() != null ? currentUser.getFirstName() : "User") + "!");
        welcome.getStyle().set("margin-bottom", "8px");
        add(welcome);

        List<Booking> userBookings = bookingService.findByUser(currentUser);
        List<Booking> activeBookings = userBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACTIVE || b.getStatus() == BookingStatus.APPROVED)
                .collect(Collectors.toList());
        List<Booking> pendingBookings = userBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .collect(Collectors.toList());
        List<Payment> userPayments = paymentService.findByUser(currentUser);
        List<Property> favoriteProperties = favoriteService.getFavoriteProperties(currentUser);

        HorizontalLayout statsRow = new HorizontalLayout();
        statsRow.setWidthFull();
        statsRow.setSpacing(true);

        statsRow.add(createStatCard(String.valueOf(activeBookings.size()), "My Active Bookings", "#667eea"));
        statsRow.add(createStatCard(String.valueOf(pendingBookings.size()), "Pending Requests", "#f093fb"));
        statsRow.add(createStatCard(String.valueOf(userPayments.size()), "Total Payments", "#4facfe"));
        statsRow.add(createStatCard(String.valueOf(favoriteProperties.size()), "Favorite Properties", "#f093fb"));

        add(statsRow);

        H3 activeTitle = new H3("My Active Bookings");
        activeTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(activeTitle);

        if (activeBookings.isEmpty()) {
            Div emptyCard = new Div();
            emptyCard.addClassName("modern-card");
            emptyCard.add(new Span("No active bookings at the moment."));
            emptyCard.getStyle().set("color", "#888");
            add(emptyCard);
        } else {
            Grid<Booking> activeGrid = new Grid<>(Booking.class);
            activeGrid.setWidthFull();
            activeGrid.removeAllColumns();
            activeGrid.addColumn(b -> b.getProperty() != null ? b.getProperty().getType().name().replace("_", " ") : "N/A")
                    .setHeader("Property");
            activeGrid.addColumn(b -> b.getStartDate() != null ? b.getStartDate().toString() : "N/A")
                    .setHeader("Start Date");
            activeGrid.addColumn(b -> b.getFinishDate() != null ? b.getFinishDate().toString() : "N/A")
                    .setHeader("End Date");
            activeGrid.addColumn(b -> {
                Span badge = new Span(b.getStatus().name());
                badge.addClassName(getBadgeClass(b.getStatus()));
                return badge;
            }).setHeader("Status");
            activeGrid.setItems(activeBookings);
            activeGrid.setMinHeight("200px");
            add(activeGrid);
        }

        H3 availableTitle = new H3("Available Properties");
        availableTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(availableTitle);

        List<Property> availableProperties = propertyService.findAvailableProperties();
        List<Property> recentAvailable = availableProperties.stream()
                .limit(6)
                .collect(Collectors.toList());

        Div scrollContainer = new Div();
        scrollContainer.getStyle()
                .set("display", "flex")
                .set("overflow-x", "auto")
                .set("gap", "16px")
                .set("padding-bottom", "8px")
                .set("scroll-behavior", "smooth");
        scrollContainer.setWidthFull();

        for (Property property : recentAvailable) {
            scrollContainer.add(createCompactPropertyCard(property));
        }
        add(scrollContainer);

        H3 paymentsTitle = new H3("Recent Payments");
        paymentsTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(paymentsTitle);

        List<Payment> recentPayments = userPayments.stream()
                .sorted(Comparator.comparing(Payment::getCreatedAt).reversed())
                .limit(5)
                .collect(Collectors.toList());

        if (recentPayments.isEmpty()) {
            Div emptyCard = new Div();
            emptyCard.addClassName("modern-card");
            emptyCard.add(new Span("No payments yet."));
            emptyCard.getStyle().set("color", "#888");
            add(emptyCard);
        } else {
            Grid<Payment> paymentGrid = new Grid<>(Payment.class);
            paymentGrid.setWidthFull();
            paymentGrid.removeAllColumns();
            paymentGrid.addColumn(p -> p.getBooking() != null && p.getBooking().getProperty() != null
                            ? p.getBooking().getProperty().getType().name().replace("_", " ") : "N/A")
                    .setHeader("Property");
            paymentGrid.addColumn(Payment::getAmount).setHeader("Amount");
            paymentGrid.addColumn(p -> p.getCurrency() != null ? p.getCurrency() : "TZS").setHeader("Currency");
            paymentGrid.addColumn(p -> p.getStatus() != null ? p.getStatus().name() : "N/A").setHeader("Status");
            paymentGrid.addColumn(p -> p.getCreatedAt() != null ? p.getCreatedAt().toLocalDate().toString() : "N/A")
                    .setHeader("Date");
            paymentGrid.setItems(recentPayments);
            paymentGrid.setMinHeight("200px");
            add(paymentGrid);
        }

        H4 quickTitle = new H4("Quick Actions");
        quickTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(quickTitle);

        HorizontalLayout quickActions = new HorizontalLayout();
        quickActions.setSpacing(true);
        quickActions.setWidthFull();

        Button browseBtn = new Button("Browse Properties", VaadinIcon.BUILDING.create());
        browseBtn.addClassName("btn-primary");
        browseBtn.addClickListener(e -> UI.getCurrent().navigate(PropertiesListView.class));

        Button viewBookingsBtn = new Button("View My Bookings", VaadinIcon.CLIPBOARD.create());
        viewBookingsBtn.addClassName("btn-success");
        viewBookingsBtn.addClickListener(e -> UI.getCurrent().navigate(BookingListView.class));

        Button makePaymentBtn = new Button("Make Payment", VaadinIcon.DOLLAR.create());
        makePaymentBtn.addClassName("btn-primary");
        makePaymentBtn.addClickListener(e -> UI.getCurrent().navigate(PaymentListView.class));

        quickActions.add(browseBtn, viewBookingsBtn, makePaymentBtn);
        add(quickActions);
    }

    private void buildLandlordDashboard() {
        H2 welcome = new H2("Welcome back, " + (currentUser.getFirstName() != null ? currentUser.getFirstName() : "User") + "!");
        welcome.getStyle().set("margin-bottom", "8px");
        add(welcome);

        List<Property> myProperties = propertyService.findByUser(currentUser);
        List<Booking> propertyBookings = bookingService.findBookingsByPropertyOwner(currentUser);
        long activeCount = propertyBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.ACTIVE).count();
        long pendingCount = propertyBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        double totalEarnings = propertyBookings.stream()
                .filter(b -> b.getPayment() != null && b.getPayment().getStatus() == TransactionStatus.COMPLETED)
                .mapToDouble(b -> b.getPayment().getAmount() != null ? b.getPayment().getAmount() : 0.0)
                .sum();

        HorizontalLayout statsRow = new HorizontalLayout();
        statsRow.setWidthFull();
        statsRow.setSpacing(true);

        statsRow.add(createStatCard(String.valueOf(myProperties.size()), "Total Properties", "#667eea"));
        statsRow.add(createStatCard(String.valueOf(activeCount), "Active Bookings", "#4facfe"));
        statsRow.add(createStatCard(String.valueOf(pendingCount), "Pending Requests", "#f093fb"));
        statsRow.add(createStatCard(String.format("%.0f", totalEarnings), "Total Earnings", "#43e97b"));

        add(statsRow);

        H3 pendingTitle = new H3("Recent Booking Requests");
        pendingTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(pendingTitle);

        List<Booking> pendingRequests = propertyBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.PENDING)
                .sorted(Comparator.comparing(Booking::getCreatedAt).reversed())
                .limit(10)
                .collect(Collectors.toList());

        if (pendingRequests.isEmpty()) {
            Div emptyCard = new Div();
            emptyCard.addClassName("modern-card");
            emptyCard.add(new Span("No pending booking requests."));
            emptyCard.getStyle().set("color", "#888");
            add(emptyCard);
        } else {
            for (Booking booking : pendingRequests) {
                Div requestCard = new Div();
                requestCard.addClassName("modern-card");
                requestCard.setWidthFull();
                requestCard.getStyle()
                        .set("display", "flex")
                        .set("justify-content", "space-between")
                        .set("align-items", "center")
                        .set("margin-bottom", "8px");

                Div info = new Div();
                String propName = booking.getProperty() != null ? booking.getProperty().getType().name().replace("_", " ") : "N/A";
                String tenantName = booking.getUser() != null ? booking.getUser().getFirstName() + " " + (booking.getUser().getLastName() != null ? booking.getUser().getLastName() : "") : "N/A";
                info.add(new Span(propName + " - Requested by " + tenantName));
                info.getStyle().set("font-size", "14px");

                HorizontalLayout actions = new HorizontalLayout();
                actions.setSpacing(true);

                Button approveBtn = new Button("Approve", VaadinIcon.CHECK.create());
                approveBtn.addClassName("btn-success");
                approveBtn.getStyle().set("padding", "6px 16px !important").set("font-size", "13px !important");
                approveBtn.addClickListener(e -> {
                    try {
                        bookingService.approveBooking(booking.getId());
                        Notification.show("Booking approved!", 3000, Notification.Position.MIDDLE);
                        refresh();
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, "Error approving booking", ex);
                        Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
                    }
                });

                Button rejectBtn = new Button("Reject", VaadinIcon.CLOSE.create());
                rejectBtn.addClassName("btn-danger");
                rejectBtn.getStyle().set("padding", "6px 16px !important").set("font-size", "13px !important");
                rejectBtn.addClickListener(e -> {
                    try {
                        bookingService.rejectBooking(booking.getId());
                        Notification.show("Booking rejected.", 3000, Notification.Position.MIDDLE);
                        refresh();
                    } catch (Exception ex) {
                        LOG.log(Level.SEVERE, "Error rejecting booking", ex);
                        Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
                    }
                });

                actions.add(approveBtn, rejectBtn);
                requestCard.add(info, actions);
                add(requestCard);
            }
        }

        H3 myPropsTitle = new H3("My Properties Summary");
        myPropsTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(myPropsTitle);

        if (myProperties.isEmpty()) {
            Div emptyCard = new Div();
            emptyCard.addClassName("modern-card");
            emptyCard.add(new Span("You haven't listed any properties yet."));
            emptyCard.getStyle().set("color", "#888");
            add(emptyCard);
        } else {
            Grid<Property> propertyGrid = new Grid<>(Property.class);
            propertyGrid.setWidthFull();
            propertyGrid.removeAllColumns();
            propertyGrid.addColumn(p -> p.getType().name().replace("_", " ")).setHeader("Type");
            propertyGrid.addColumn(p -> p.getPrice() + " " + (p.getCurrency() != null ? p.getCurrency().name() : "TZS")).setHeader("Price");
            propertyGrid.addColumn(p -> Boolean.TRUE.equals(p.getAvailable()) ? "Available" : "Rented").setHeader("Status");
            propertyGrid.setItems(myProperties);
            propertyGrid.setMinHeight("200px");
            add(propertyGrid);
        }

        H4 quickTitle = new H4("Quick Actions");
        quickTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "8px");
        add(quickTitle);

        HorizontalLayout quickActions = new HorizontalLayout();
        quickActions.setSpacing(true);

        Button addPropertyBtn = new Button("Add Property", VaadinIcon.PLUS.create());
        addPropertyBtn.addClassName("btn-primary");
        addPropertyBtn.addClickListener(e -> UI.getCurrent().navigate(LandlordPropertyListView.class));

        Button viewBookingsBtn = new Button("View Bookings", VaadinIcon.CALENDAR.create());
        viewBookingsBtn.addClassName("btn-success");
        viewBookingsBtn.addClickListener(e -> UI.getCurrent().navigate(LandlordBookingView.class));

        quickActions.add(addPropertyBtn, viewBookingsBtn);
        add(quickActions);
    }

    private void buildAdminDashboard() {
        H2 welcome = new H2("Admin Dashboard");
        welcome.getStyle().set("margin-bottom", "8px");
        add(welcome);

        long totalUsers = userService.getAllUsers().size();
        long totalProperties = propertyService.getAllProperties().size();
        long totalBookings = bookingService.getAllBookings().size();
        long pendingApprovals = bookingService.findByStatus(BookingStatus.PENDING).size();

        HorizontalLayout statsRow = new HorizontalLayout();
        statsRow.setWidthFull();
        statsRow.setSpacing(true);

        statsRow.add(createStatCard(String.valueOf(totalUsers), "Total Users", "#667eea"));
        statsRow.add(createStatCard(String.valueOf(totalProperties), "Total Properties", "#4facfe"));
        statsRow.add(createStatCard(String.valueOf(totalBookings), "Total Bookings", "#f093fb"));
        statsRow.add(createStatCard(String.valueOf(pendingApprovals), "Pending Approvals", "#ffecd2"));

        add(statsRow);

        H4 quickTitle = new H4("Quick Links");
        quickTitle.getStyle().set("margin-top", "24px").set("margin-bottom", "16px");
        add(quickTitle);

        Div linksGrid = new Div();
        linksGrid.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fill, minmax(240px, 1fr))")
                .set("gap", "16px");
        linksGrid.setWidthFull();

        linksGrid.add(createAdminLink("Manage Users", VaadinIcon.USERS, "admin"));
        linksGrid.add(createAdminLink("Manage Properties", VaadinIcon.BUILDING, "admin"));
        linksGrid.add(createAdminLink("Manage Bookings", VaadinIcon.CALENDAR, "admin"));
        linksGrid.add(createAdminLink("All Properties", VaadinIcon.LIST, "properties"));
        linksGrid.add(createAdminLink("All Bookings", VaadinIcon.CLIPBOARD, "bookings"));
        linksGrid.add(createAdminLink("Notifications", VaadinIcon.BELL, "notifications"));

        add(linksGrid);
    }

    private Div createAdminLink(String label, VaadinIcon icon, String route) {
        Div card = new Div();
        card.addClassName("modern-card");
        card.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("padding", "32px 24px")
                .set("cursor", "pointer")
                .set("text-align", "center");
        card.addClickListener(e -> UI.getCurrent().navigate(route));

        Span iconSpan = new Span(icon.create());
        iconSpan.getStyle().set("font-size", "32px").set("color", "#667eea").set("margin-bottom", "12px");

        Span labelSpan = new Span(label);
        labelSpan.getStyle().set("font-weight", "600").set("font-size", "14px");

        card.add(iconSpan, labelSpan);
        return card;
    }

    private Div createStatCard(String value, String label, String gradient) {
        Div card = new Div();
        card.addClassName("stat-card");
        card.getStyle()
                .set("background", "linear-gradient(135deg, " + gradient + " 0%, " + gradient + "88 100%)")
                .set("flex", "1");
        card.setWidthFull();

        Span valueSpan = new Span(value);
        valueSpan.addClassName("stat-value");

        Span labelSpan = new Span(label);
        labelSpan.addClassName("stat-label");

        card.add(valueSpan, labelSpan);
        return card;
    }

    private Div createCompactPropertyCard(Property property) {
        Div card = new Div();
        card.addClassName("modern-card");
        card.setWidth("280px");
        card.setMinWidth("280px");
        card.getStyle()
                .set("flex-shrink", "0")
                .set("cursor", "pointer")
                .set("padding", "0")
                .set("overflow", "hidden");

        String imageUrl = property.getPropertyImage() != null && !property.getPropertyImage().isEmpty()
                ? property.getPropertyImage().get(0).getImageUrl()
                : "/house.jpg";

        Image image = new Image(imageUrl, "Property");
        image.setWidth("100%");
        image.setHeight("160px");
        image.getStyle().set("object-fit", "cover").set("display", "block");
        image.getElement().addEventListener("error", e -> image.setSrc("/house.jpg"));

        Div info = new Div();
        info.getStyle().set("padding", "12px");

        H3 title = new H3(property.getType().name().replace("_", " "));
        title.getStyle().set("margin", "0 0 4px 0").set("font-size", "16px").set("color", "#333");

        Span price = new Span(property.getPrice() + " " + (property.getCurrency() != null ? property.getCurrency().name() : "TZS") + "/month");
        price.getStyle().set("color", "#28a745").set("font-weight", "bold").set("font-size", "14px");

        info.add(title, price);

        if (property.getLocation() != null) {
            String locText = (property.getLocation().getStreet() != null ? property.getLocation().getStreet() + ", " : "")
                    + (property.getLocation().getDistrict() != null ? property.getLocation().getDistrict() + ", " : "")
                    + (property.getLocation().getRegion() != null ? property.getLocation().getRegion() : "");
            Span locSpan = new Span(locText);
            locSpan.getStyle().set("color", "#888").set("font-size", "12px").set("display", "block").set("margin-top", "4px");
            info.add(locSpan);
        }

        card.add(image, info);
        card.addClickListener(e -> UI.getCurrent().navigate("property/" + property.getId()));
        return card;
    }

    private String getBadgeClass(BookingStatus status) {
        switch (status) {
            case ACTIVE:
            case APPROVED:
                return "badge-success";
            case PENDING:
                return "badge-warning";
            case REJECTED:
            case CANCELLED:
                return "badge-danger";
            default:
                return "badge-info";
        }
    }

    private void refresh() {
        removeAll();
        switch (currentUser.getRole()) {
            case TENANT:
                buildTenantDashboard();
                break;
            case LANDLORD:
                buildLandlordDashboard();
                break;
            case ADMIN:
                buildAdminDashboard();
                break;
        }
    }
}
