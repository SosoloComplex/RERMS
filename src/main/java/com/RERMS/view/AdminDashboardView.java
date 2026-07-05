package com.RERMS.view;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.model.Property;
import com.RERMS.model.Review;
import com.RERMS.model.Role;
import com.RERMS.model.User;
import com.RERMS.service.BookingService;
import com.RERMS.service.PropertyService;
import com.RERMS.service.ReviewService;
import com.RERMS.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.stream.Collectors;

@Route(value = "admin", layout = MainLayout.class)
public class AdminDashboardView extends VerticalLayout {

    private final UserService userService;
    private final PropertyService propertyService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    private Grid<User> userGrid;
    private Grid<Property> propertyGrid;
    private Grid<Booking> bookingGrid;
    private Grid<Review> reviewGrid;
    private TextField userSearch;
    private TextField propertySearch;
    private TextField bookingSearch;
    private VerticalLayout usersContent;
    private VerticalLayout propertiesContent;
    private VerticalLayout bookingsContent;
    private VerticalLayout reviewsContent;
    private HorizontalLayout statsLayout;

    public AdminDashboardView(UserService userService, PropertyService propertyService, BookingService bookingService, ReviewService reviewService) {
        this.userService = userService;
        this.propertyService = propertyService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        H2 title = new H2("Admin Dashboard");
        title.getStyle().set("color", "#333").set("font-size", "28px").set("font-weight", "700").set("margin-bottom", "8px");

        statsLayout = createStatistics();

        Tabs tabs = new Tabs();
        Tab usersTab = new Tab("Users");
        Tab propertiesTab = new Tab("Properties");
        Tab bookingsTab = new Tab("Bookings");
        Tab reviewsTab = new Tab("Reviews");

        usersContent = createUsersView();
        propertiesContent = createPropertiesView();
        bookingsContent = createBookingsView();
        reviewsContent = createReviewsView();

        tabs.add(usersTab, propertiesTab, bookingsTab, reviewsTab);

        tabs.addSelectedChangeListener(e -> {
            removeAll();
            add(title, statsLayout, tabs);
            Tab selected = tabs.getSelectedTab();
            if (selected == usersTab) add(usersContent);
            else if (selected == propertiesTab) add(propertiesContent);
            else if (selected == bookingsTab) add(bookingsContent);
            else if (selected == reviewsTab) add(reviewsContent);
        });

        add(title, statsLayout, tabs, usersContent);
    }

    private HorizontalLayout createStatistics() {
        HorizontalLayout layout = new HorizontalLayout();
        layout.setSpacing(true);
        layout.setWidthFull();
        layout.getStyle().set("flex-wrap", "wrap");

        long totalUsers = userService.getAllUsers().size();
        long totalProperties = propertyService.getAllProperties().size();
        long totalBookings = bookingService.getAllBookings().size();
        long pendingApprovals = bookingService.getAllBookings().stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long totalReviews = reviewService.getAllReviews().size();

        layout.add(createStatCard("Total Users", String.valueOf(totalUsers), VaadinIcon.USERS, "#667eea"));
        layout.add(createStatCard("Total Properties", String.valueOf(totalProperties), VaadinIcon.BUILDING, "#764ba2"));
        layout.add(createStatCard("Total Bookings", String.valueOf(totalBookings), VaadinIcon.CALENDAR, "#f093fb"));
        layout.add(createStatCard("Pending Approvals", String.valueOf(pendingApprovals), VaadinIcon.CLOCK, "#ffecd2"));
        layout.add(createStatCard("Total Reviews", String.valueOf(totalReviews), VaadinIcon.STAR, "#4facfe"));

        return layout;
    }

    private VerticalLayout createStatCard(String label, String value, VaadinIcon icon, String color) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("stat-card");
        card.getStyle().set("background", "linear-gradient(135deg, " + color + " 0%, " + color + "88 100%)");
        card.setSpacing(false);
        card.setPadding(false);
        card.setWidth("200px");

        Icon ic = icon.create();
        ic.setSize("24px");
        ic.getStyle().set("color", "rgba(255,255,255,0.9)").set("margin-bottom", "4px");

        Span valueText = new Span(value);
        valueText.addClassName("stat-value");

        Span labelText = new Span(label);
        labelText.addClassName("stat-label");

        card.add(ic, valueText, labelText);
        card.setAlignItems(Alignment.START);
        return card;
    }

    private VerticalLayout createUsersView() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();

        userSearch = new TextField();
        userSearch.setPlaceholder("Search by name, email, phone or role...");
        userSearch.setWidthFull();
        userSearch.setValueChangeMode(ValueChangeMode.LAZY);
        userSearch.addValueChangeListener(e -> filterUsers(e.getValue()));

        userGrid = new Grid<>(User.class, false);
        userGrid.setWidthFull();
        userGrid.addClassName("admin-grid");
        userGrid.addColumn(User::getFirstName).setHeader("First Name").setAutoWidth(true);
        userGrid.addColumn(User::getLastName).setHeader("Last Name").setAutoWidth(true);
        userGrid.addColumn(User::getEmail).setHeader("Email").setAutoWidth(true);
        userGrid.addColumn(User::getPhoneNumber).setHeader("Phone").setAutoWidth(true);
        userGrid.addColumn(u -> u.getRole() != null ? u.getRole().name() : "").setHeader("Role").setAutoWidth(true);
        userGrid.addColumn(u -> Boolean.TRUE.equals(u.getDisabled()) ? "Disabled" : "Active").setHeader("Status").setAutoWidth(true);

        userGrid.addComponentColumn(user -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "4px");

            Icon editIcon = new Icon(VaadinIcon.EDIT);
            editIcon.setSize("18px");
            editIcon.getStyle().set("cursor", "pointer").set("color", "#1a73e8");
            editIcon.addClickListener(e -> openEditUserDialog(user));

            boolean isDisabled = Boolean.TRUE.equals(user.getDisabled());
            Icon toggleIcon = new Icon(isDisabled ? VaadinIcon.CHECK_CIRCLE : VaadinIcon.BAN);
            toggleIcon.setSize("18px");
            toggleIcon.getStyle().set("cursor", "pointer").set("color", isDisabled ? "#28a745" : "#dc3545");
            toggleIcon.addClickListener(e -> {
                user.setDisabled(!isDisabled);
                userService.updateUser(user);
                userGrid.setItems(userService.getAllUsers());
                refreshStats();
                Notification.show("User " + (Boolean.TRUE.equals(user.getDisabled()) ? "disabled" : "enabled"), 2000, Notification.Position.MIDDLE);
            });

            actions.add(editIcon, toggleIcon);
            return actions;
        }).setHeader("Actions").setAutoWidth(true);

        userGrid.setItems(userService.getAllUsers());
        layout.add(userSearch, userGrid);
        return layout;
    }

    private VerticalLayout createPropertiesView() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();

        propertySearch = new TextField();
        propertySearch.setPlaceholder("Search by type, price, currency...");
        propertySearch.setWidthFull();
        propertySearch.setValueChangeMode(ValueChangeMode.LAZY);
        propertySearch.addValueChangeListener(e -> filterProperties(e.getValue()));

        propertyGrid = new Grid<>(Property.class, false);
        propertyGrid.setWidthFull();
        propertyGrid.addColumn(p -> p.getType() != null ? p.getType().name().replace("_", " ") : "").setHeader("Type").setAutoWidth(true);
        propertyGrid.addColumn(Property::getPrice).setHeader("Price").setAutoWidth(true);
        propertyGrid.addColumn(p -> p.getCurrency() != null ? p.getCurrency().name() : "").setHeader("Currency").setAutoWidth(true);
        propertyGrid.addColumn(p -> {
            if (p.getUser() != null) return p.getUser().getFirstName() + " " + p.getUser().getLastName();
            return "N/A";
        }).setHeader("Owner").setAutoWidth(true);
        propertyGrid.addColumn(p -> Boolean.TRUE.equals(p.getAvailable()) ? "Available" : "Unavailable").setHeader("Status").setAutoWidth(true);

        propertyGrid.addComponentColumn(property -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "4px");

            boolean avail = Boolean.TRUE.equals(property.getAvailable());
            Icon toggleIcon = new Icon(avail ? VaadinIcon.BAN : VaadinIcon.CHECK_CIRCLE);
            toggleIcon.setSize("18px");
            toggleIcon.getStyle().set("cursor", "pointer").set("color", avail ? "#dc3545" : "#28a745");
            toggleIcon.addClickListener(e -> {
                property.setAvailable(!avail);
                propertyService.updateProperty(property);
                propertyGrid.setItems(propertyService.getAllProperties());
                refreshStats();
                Notification.show("Property " + (Boolean.TRUE.equals(property.getAvailable()) ? "available" : "unavailable"), 2000, Notification.Position.MIDDLE);
            });

            Icon deleteIcon = new Icon(VaadinIcon.TRASH);
            deleteIcon.setSize("18px");
            deleteIcon.getStyle().set("cursor", "pointer").set("color", "#dc3545");
            deleteIcon.addClickListener(e -> {
                Dialog confirm = new Dialog();
                confirm.setHeaderTitle("Confirm Deletion");
                Span msg = new Span("Delete " + property.getType().name().replace("_", " ") + " (ID: " + property.getId() + ")?");
                msg.getStyle().set("color", "#333");
                Button yesBtn = new Button("Yes, Delete", ev -> {
                    propertyService.deleteProperty(property.getId());
                    propertyGrid.setItems(propertyService.getAllProperties());
                    refreshStats();
                    confirm.close();
                    Notification.show("Property deleted", 2000, Notification.Position.MIDDLE);
                });
                yesBtn.addClassName("btn-danger");
                Button noBtn = new Button("Cancel", ev -> confirm.close());
                noBtn.addClassName("btn-outline");
                confirm.add(msg, new HorizontalLayout(yesBtn, noBtn));
                confirm.open();
            });

            actions.add(toggleIcon, deleteIcon);
            return actions;
        }).setHeader("Actions").setAutoWidth(true);

        propertyGrid.setItems(propertyService.getAllProperties());
        layout.add(propertySearch, propertyGrid);
        return layout;
    }

    private VerticalLayout createBookingsView() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();

        bookingSearch = new TextField();
        bookingSearch.setPlaceholder("Search by status...");
        bookingSearch.setWidthFull();
        bookingSearch.setValueChangeMode(ValueChangeMode.LAZY);
        bookingSearch.addValueChangeListener(e -> filterBookings(e.getValue()));

        bookingGrid = new Grid<>(Booking.class, false);
        bookingGrid.setWidthFull();
        bookingGrid.addColumn(b -> b.getProperty() != null ? b.getProperty().getType().name().replace("_", " ") : "N/A").setHeader("Property").setAutoWidth(true);
        bookingGrid.addColumn(b -> b.getUser() != null ? b.getUser().getFirstName() + " " + b.getUser().getLastName() : "N/A").setHeader("Tenant").setAutoWidth(true);
        bookingGrid.addColumn(Booking::getStartDate).setHeader("Start Date").setAutoWidth(true);
        bookingGrid.addColumn(Booking::getFinishDate).setHeader("End Date").setAutoWidth(true);
        bookingGrid.addColumn(b -> b.getStatus() != null ? b.getStatus().name() : "").setHeader("Status").setAutoWidth(true);

        bookingGrid.addComponentColumn(booking -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "4px");

            if (booking.getStatus() == BookingStatus.PENDING) {
                Icon approveIcon = new Icon(VaadinIcon.CHECK);
                approveIcon.setSize("18px");
                approveIcon.getStyle().set("cursor", "pointer").set("color", "#28a745");
                approveIcon.addClickListener(e -> {
                    bookingService.approveBooking(booking.getId());
                    bookingGrid.setItems(bookingService.getAllBookings());
                    refreshStats();
                    Notification.show("Booking approved", 2000, Notification.Position.MIDDLE);
                });

                Icon rejectIcon = new Icon(VaadinIcon.CLOSE);
                rejectIcon.setSize("18px");
                rejectIcon.getStyle().set("cursor", "pointer").set("color", "#dc3545");
                rejectIcon.addClickListener(e -> {
                    bookingService.rejectBooking(booking.getId());
                    bookingGrid.setItems(bookingService.getAllBookings());
                    refreshStats();
                    Notification.show("Booking rejected", 2000, Notification.Position.MIDDLE);
                });

                actions.add(approveIcon, rejectIcon);
            } else {
                Icon statusIcon = new Icon(booking.getStatus() == BookingStatus.APPROVED || booking.getStatus() == BookingStatus.ACTIVE || booking.getStatus() == BookingStatus.COMPLETED ? VaadinIcon.CHECK_CIRCLE : VaadinIcon.CLOSE_CIRCLE);
                statusIcon.setSize("18px");
                statusIcon.getStyle().set("color", booking.getStatus() == BookingStatus.REJECTED || booking.getStatus() == BookingStatus.CANCELLED ? "#dc3545" : "#28a745");
                actions.add(statusIcon);
            }
            return actions;
        }).setHeader("Actions").setAutoWidth(true);

        bookingGrid.setItems(bookingService.getAllBookings());
        layout.add(bookingSearch, bookingGrid);
        addChartsSection(layout);
        return layout;
    }

    private VerticalLayout createReviewsView() {
        VerticalLayout layout = new VerticalLayout();
        layout.setWidthFull();

        reviewGrid = new Grid<>(Review.class, false);
        reviewGrid.setWidthFull();
        reviewGrid.addColumn(r -> r.getProperty() != null ? r.getProperty().getType().name().replace("_", " ") : "N/A").setHeader("Property").setAutoWidth(true);
        reviewGrid.addColumn(r -> r.getUser() != null ? r.getUser().getFirstName() + " " + r.getUser().getLastName() : "N/A").setHeader("User").setAutoWidth(true);
        reviewGrid.addComponentColumn(r -> {
            HorizontalLayout stars = new HorizontalLayout();
            stars.getStyle().set("gap", "2px");
            for (int i = 1; i <= 5; i++) {
                Icon star = new Icon(i <= r.getRating() ? VaadinIcon.STAR : VaadinIcon.STAR_O);
                star.setSize("14px");
                star.getStyle().set("color", i <= r.getRating() ? "#ffc107" : "#ddd");
                stars.add(star);
            }
            return stars;
        }).setHeader("Rating").setAutoWidth(true);
        reviewGrid.addColumn(Review::getComment).setHeader("Comment").setAutoWidth(true);
        reviewGrid.addColumn(Review::getCreatedAt).setHeader("Date").setAutoWidth(true);

        reviewGrid.addComponentColumn(review -> {
            Icon deleteIcon = new Icon(VaadinIcon.TRASH);
            deleteIcon.setSize("18px");
            deleteIcon.getStyle().set("cursor", "pointer").set("color", "#dc3545");
            deleteIcon.addClickListener(e -> {
                Dialog confirm = new Dialog();
                confirm.setHeaderTitle("Confirm Deletion");
                Span msg = new Span("Delete this review?");
                Button yesBtn = new Button("Delete", ev -> {
                    reviewService.deleteReview(review.getId());
                    reviewGrid.setItems(reviewService.getAllReviews());
                    refreshStats();
                    confirm.close();
                    Notification.show("Review deleted", 2000, Notification.Position.MIDDLE);
                });
                yesBtn.addClassName("btn-danger");
                Button noBtn = new Button("Cancel", ev -> confirm.close());
                noBtn.addClassName("btn-outline");
                confirm.add(msg, new HorizontalLayout(yesBtn, noBtn));
                confirm.open();
            });
            return deleteIcon;
        }).setHeader("Actions").setAutoWidth(true);

        reviewGrid.setItems(reviewService.getAllReviews());
        layout.add(reviewGrid);
        return layout;
    }

    private void addChartsSection(VerticalLayout layout) {
        H2 chartsTitle = new H2("Analytics");
        chartsTitle.getStyle().set("color", "#333").set("margin-top", "30px").set("font-size", "22px");

        HorizontalLayout chartsLayout = new HorizontalLayout();
        chartsLayout.setWidthFull();
        chartsLayout.setSpacing(true);

        Div bookingsChart = new Div();
        bookingsChart.setId("bookingsChart");
        bookingsChart.setWidth("50%");
        bookingsChart.setHeight("300px");
        bookingsChart.addClassName("modern-card");

        Div usersChart = new Div();
        usersChart.setId("usersChart");
        usersChart.setWidth("50%");
        usersChart.setHeight("300px");
        usersChart.addClassName("modern-card");

        chartsLayout.add(bookingsChart, usersChart);
        layout.add(chartsTitle, chartsLayout);

        renderCharts();
    }

    private void renderCharts() {
        int[] bookingCounts = new int[12];
        int[] userCounts = new int[12];
        for (int i = 0; i < 12; i++) {
            final int month = i;
            bookingCounts[i] = (int) bookingService.getAllBookings().stream()
                .filter(b -> b.getCreatedAt() != null && b.getCreatedAt().getMonthValue() == month + 1)
                .count();
            userCounts[i] = (int) userService.getAllUsers().stream()
                .filter(u -> u.getCreatedAt() != null && u.getCreatedAt().getMonthValue() == month + 1)
                .count();
        }

        String bookingData = java.util.Arrays.toString(bookingCounts);
        String userData = java.util.Arrays.toString(userCounts);

        UI.getCurrent().getPage().executeJs(
            "if (typeof Chart === 'undefined') {" +
            "  var script = document.createElement('script');" +
            "  script.src = 'https://cdn.jsdelivr.net/npm/chart.js';" +
            "  script.onload = function() { drawCharts(" + bookingData + "," + userData + "); };" +
            "  document.head.appendChild(script);" +
            "} else { drawCharts(" + bookingData + "," + userData + "); }" +
            "function drawCharts(bData, uData) {" +
            "  var ctx1 = document.getElementById('bookingsChart');" +
            "  if (ctx1) {" +
            "    ctx1.innerHTML = '<canvas id=\"bookingsCanvas\" style=\"width:100%;height:100%\"></canvas>';" +
            "    new Chart(document.getElementById('bookingsCanvas'), {" +
            "      type: 'line'," +
            "      data: {" +
            "        labels: ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']," +
            "        datasets: [{" +
            "          label: 'Bookings Over Time'," +
            "          data: bData," +
            "          borderColor: '#007bff'," +
            "          backgroundColor: 'rgba(0,123,255,0.1)'," +
            "          tension: 0.4" +
            "        }]" +
            "      }," +
            "      options: { responsive: true, maintainAspectRatio: false }" +
            "    });" +
            "  }" +
            "  var ctx2 = document.getElementById('usersChart');" +
            "  if (ctx2) {" +
            "    ctx2.innerHTML = '<canvas id=\"usersCanvas\" style=\"width:100%;height:100%\"></canvas>';" +
            "    new Chart(document.getElementById('usersCanvas'), {" +
            "      type: 'bar'," +
            "      data: {" +
            "        labels: ['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec']," +
            "        datasets: [{" +
            "          label: 'Users Registered'," +
            "          data: uData," +
            "          backgroundColor: '#28a745'," +
            "          borderColor: '#1e7e34'" +
            "        }]" +
            "      }," +
            "      options: { responsive: true, maintainAspectRatio: false }" +
            "    });" +
            "  }" +
            "}"
        );
    }

    private void filterUsers(String searchText) {
        List<User> allUsers = userService.getAllUsers();
        if (searchText == null || searchText.isEmpty()) {
            userGrid.setItems(allUsers);
            return;
        }
        String lower = searchText.toLowerCase();
        userGrid.setItems(allUsers.stream()
                .filter(u -> (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(lower)) ||
                        (u.getLastName() != null && u.getLastName().toLowerCase().contains(lower)) ||
                        (u.getEmail() != null && u.getEmail().toLowerCase().contains(lower)) ||
                        (u.getPhoneNumber() != null && u.getPhoneNumber().toLowerCase().contains(lower)) ||
                        (u.getRole() != null && u.getRole().name().toLowerCase().contains(lower)))
                .collect(Collectors.toList()));
    }

    private void filterProperties(String searchText) {
        List<Property> allProperties = propertyService.getAllProperties();
        if (searchText == null || searchText.isEmpty()) {
            propertyGrid.setItems(allProperties);
            return;
        }
        String lower = searchText.toLowerCase();
        propertyGrid.setItems(allProperties.stream()
                .filter(p -> (p.getType() != null && p.getType().name().toLowerCase().contains(lower)) ||
                        (p.getCurrency() != null && p.getCurrency().name().toLowerCase().contains(lower)) ||
                        (String.valueOf(p.getPrice()).contains(lower)))
                .collect(Collectors.toList()));
    }

    private void filterBookings(String searchText) {
        List<Booking> allBookings = bookingService.getAllBookings();
        if (searchText == null || searchText.isEmpty()) {
            bookingGrid.setItems(allBookings);
            return;
        }
        String lower = searchText.toLowerCase();
        bookingGrid.setItems(allBookings.stream()
                .filter(b -> (b.getStatus() != null && b.getStatus().name().toLowerCase().contains(lower)))
                .collect(Collectors.toList()));
    }

    private void openEditUserDialog(User user) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit User: " + user.getFirstName() + " " + user.getLastName());

        FormLayout formLayout = new FormLayout();

        TextField firstName = new TextField("First Name");
        firstName.setValue(user.getFirstName());
        firstName.setWidthFull();

        TextField lastName = new TextField("Last Name");
        lastName.setValue(user.getLastName());
        lastName.setWidthFull();

        EmailField email = new EmailField("Email");
        email.setValue(user.getEmail());
        email.setWidthFull();

        TextField phone = new TextField("Phone");
        phone.setValue(user.getPhoneNumber());
        phone.setWidthFull();

        ComboBox<Role> role = new ComboBox<>("Role");
        role.setItems(Role.values());
        role.setValue(user.getRole());
        role.setWidthFull();

        Button saveBtn = new Button("Save", e -> {
            user.setFirstName(firstName.getValue());
            user.setLastName(lastName.getValue());
            user.setEmail(email.getValue());
            user.setPhoneNumber(phone.getValue());
            user.setRole(role.getValue());
            userService.updateUser(user);
            dialog.close();
            userGrid.setItems(userService.getAllUsers());
            refreshStats();
            Notification.show("User updated successfully!", 3000, Notification.Position.MIDDLE);
        });
        saveBtn.addClassName("btn-success");

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addClassName("btn-outline");

        formLayout.add(firstName, lastName, email, phone, role);
        dialog.add(formLayout, new HorizontalLayout(saveBtn, cancelBtn));
        dialog.open();
    }

    private void refreshStats() {
        statsLayout.removeAll();
        long totalUsers = userService.getAllUsers().size();
        long totalProperties = propertyService.getAllProperties().size();
        long totalBookings = bookingService.getAllBookings().size();
        long pendingApprovals = bookingService.getAllBookings().stream().filter(b -> b.getStatus() == BookingStatus.PENDING).count();
        long totalReviews = reviewService.getAllReviews().size();
        statsLayout.add(createStatCard("Total Users", String.valueOf(totalUsers), VaadinIcon.USERS, "#667eea"));
        statsLayout.add(createStatCard("Total Properties", String.valueOf(totalProperties), VaadinIcon.BUILDING, "#764ba2"));
        statsLayout.add(createStatCard("Total Bookings", String.valueOf(totalBookings), VaadinIcon.CALENDAR, "#f093fb"));
        statsLayout.add(createStatCard("Pending Approvals", String.valueOf(pendingApprovals), VaadinIcon.CLOCK, "#ffecd2"));
        statsLayout.add(createStatCard("Total Reviews", String.valueOf(totalReviews), VaadinIcon.STAR, "#4facfe"));
    }
}
