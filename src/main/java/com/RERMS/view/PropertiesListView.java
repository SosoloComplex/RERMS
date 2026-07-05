package com.RERMS.view;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.model.Payment;
import com.RERMS.model.Property;
import com.RERMS.model.TransactionStatus;
import com.RERMS.model.Type;
import com.RERMS.model.User;
import com.RERMS.service.BookingService;
import com.RERMS.service.FavoriteService;
import com.RERMS.service.PaymentService;
import com.RERMS.service.PropertyService;
import com.RERMS.service.ReviewService;
import com.RERMS.util.LocationData;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import java.time.ZoneId;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Route(value = "properties", layout = MainLayout.class)
public class PropertiesListView extends VerticalLayout {

    private static final Logger LOG = Logger.getLogger(PropertiesListView.class.getName());
    private final PropertyService propertyService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final FavoriteService favoriteService;
    private final ReviewService reviewService;
    private final Div propertiesContainer = new Div();
    private final Span titleCount = new Span();

    private TextField searchField;
    private ComboBox<Type> typeFilter;
    private ComboBox<String> regionFilter;
    private ComboBox<String> districtFilter;
    private NumberField minPrice;
    private NumberField maxPrice;
    private ComboBox<String> sortBy;

    public PropertiesListView(PropertyService propertyService, BookingService bookingService,
                              PaymentService paymentService, FavoriteService favoriteService,
                              ReviewService reviewService) {
        this.propertyService = propertyService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.favoriteService = favoriteService;
        this.reviewService = reviewService;

        setWidthFull();
        setPadding(true);
        setSpacing(true);

        buildHeader();
        buildSearch();
        buildFilters();
        buildResults();
        loadProperties();
    }

    private void buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);

        H2 title = new H2("Browse Properties");
        title.addClassName("section-title");
        title.getStyle().set("margin", "0");

        titleCount.addClassName("badge-secondary");
        titleCount.getStyle().set("font-size", "14px").set("margin-left", "12px");

        header.add(title, titleCount);
        add(header);
    }

    private void buildSearch() {
        searchField = new TextField();
        searchField.setPlaceholder("Search by title or description...");
        searchField.setWidthFull();
        searchField.addValueChangeListener(e -> applyFilters());
        add(searchField);
    }

    private void buildFilters() {
        typeFilter = new ComboBox<>("Type");
        typeFilter.setItems(Type.values());
        typeFilter.setWidth("150px");
        typeFilter.addValueChangeListener(e -> applyFilters());

        regionFilter = new ComboBox<>("Region");
        regionFilter.setItems(LocationData.getAllRegions());
        regionFilter.setWidth("150px");
        regionFilter.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                districtFilter.setItems(LocationData.getDistricts(e.getValue()));
            } else {
                districtFilter.setItems(LocationData.getAllDistricts());
            }
            applyFilters();
        });

        districtFilter = new ComboBox<>("District");
        districtFilter.setItems(LocationData.getAllDistricts());
        districtFilter.setWidth("150px");
        districtFilter.addValueChangeListener(e -> applyFilters());

        minPrice = new NumberField("Min Price");
        minPrice.setPlaceholder("Min");
        minPrice.setWidth("120px");
        minPrice.addValueChangeListener(e -> applyFilters());

        maxPrice = new NumberField("Max Price");
        maxPrice.setPlaceholder("Max");
        maxPrice.setWidth("120px");
        maxPrice.addValueChangeListener(e -> applyFilters());

        sortBy = new ComboBox<>("Sort By");
        sortBy.setItems("Price: Low to High", "Price: High to Low", "Newest First");
        sortBy.setValue("Newest First");
        sortBy.setWidth("160px");
        sortBy.addValueChangeListener(e -> applyFilters());

        Button resetBtn = new Button("Reset", e -> {
            searchField.clear();
            typeFilter.clear();
            regionFilter.clear();
            districtFilter.clear();
            minPrice.clear();
            maxPrice.clear();
            sortBy.setValue("Newest First");
            loadProperties();
        });
        resetBtn.addClassName("btn-outline");

        HorizontalLayout filterLayout = new HorizontalLayout(
                typeFilter, regionFilter, districtFilter, minPrice, maxPrice, sortBy, resetBtn);
        filterLayout.setSpacing(true);
        filterLayout.setAlignItems(FlexComponent.Alignment.END);
        filterLayout.setWidthFull();
        filterLayout.addClassName("modern-card");

        add(filterLayout);
    }

    private void buildResults() {
        propertiesContainer.setWidthFull();
        propertiesContainer.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fill, minmax(320px, 1fr))")
                .set("gap", "24px")
                .set("padding", "16px 0");
        add(propertiesContainer);
    }

    private void applyFilters() {
        String keyword = searchField.getValue();
        Type type = typeFilter.getValue();
        String region = regionFilter.getValue();
        String district = districtFilter.getValue();
        Double min = minPrice.getValue();
        Double max = maxPrice.getValue();
        String sort = sortBy.getValue();

        Stream<Property> stream = propertyService.findAvailableProperties().stream();

        if (type != null) {
            stream = stream.filter(p -> p.getType() == type);
        }
        if (region != null) {
            stream = stream.filter(p -> p.getLocation() != null && region.equals(p.getLocation().getRegion()));
        }
        if (district != null) {
            stream = stream.filter(p -> p.getLocation() != null && district.equals(p.getLocation().getDistrict()));
        }
        if (min != null) {
            stream = stream.filter(p -> p.getPrice() >= min);
        }
        if (max != null) {
            stream = stream.filter(p -> p.getPrice() <= max);
        }
        if (keyword != null && !keyword.isBlank()) {
            String kw = keyword.toLowerCase();
            stream = stream.filter(p -> (p.getDescription() != null && p.getDescription().toLowerCase().contains(kw))
                    || (p.getType() != null && p.getType().name().toLowerCase().contains(kw)));
        }

        if ("Price: Low to High".equals(sort)) {
            stream = stream.sorted(Comparator.comparingDouble(Property::getPrice));
        } else if ("Price: High to Low".equals(sort)) {
            stream = stream.sorted(Comparator.comparingDouble(Property::getPrice).reversed());
        } else {
            stream = stream.sorted(Comparator.comparing(Property::getCreatedAt).reversed());
        }

        displayProperties(stream.collect(Collectors.toList()));
    }

    private void loadProperties() {
        List<Property> properties = propertyService.findAvailableProperties();
        properties.sort(Comparator.comparing(Property::getCreatedAt).reversed());
        displayProperties(properties);
    }

    private void displayProperties(List<Property> properties) {
        propertiesContainer.removeAll();
        titleCount.setText("(" + properties.size() + " available)");

        if (properties.isEmpty()) {
            Div emptyMsg = new Div("No properties match your criteria");
            emptyMsg.getStyle().set("color", "#888").set("font-size", "16px").set("padding", "20px")
                    .set("grid-column", "1 / -1");
            propertiesContainer.add(emptyMsg);
        }

        for (Property property : properties) {
            propertiesContainer.add(createPropertyCard(property));
        }

        List<Booking> finishingSoon = bookingService.getActiveBookingsFinishingSoon(14);
        if (!finishingSoon.isEmpty()) {
            Div sectionDivider = new Div();
            sectionDivider.addClassName("section-title");
            sectionDivider.getStyle()
                    .set("margin-top", "30px")
                    .set("padding", "10px 0")
                    .set("grid-column", "1 / -1");
            sectionDivider.setText("Becoming Available Soon");
            propertiesContainer.add(sectionDivider);

            for (Booking booking : finishingSoon) {
                Property p = booking.getProperty();
                if (p != null) {
                    Div card = createComingSoonCard(p, booking.getFinishDate());
                    propertiesContainer.add(card);
                }
            }
        }
    }

    private Div createComingSoonCard(Property property, Date availableFrom) {
        Div card = createPropertyCard(property);
        Div badge = new Div();
        badge.addClassName("badge-warning");
        badge.getStyle().set("margin-bottom", "8px").set("text-align", "center");
        badge.setText("Available from " + availableFrom);
        card.getElement().insertChild(0, badge.getElement());
        return card;
    }

    private Div createPropertyCard(Property property) {
        Div card = new Div();
        card.addClassName("modern-card");
        card.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column");

        String imageUrl = property.getPropertyImage() != null && !property.getPropertyImage().isEmpty()
                ? property.getPropertyImage().get(0).getImageUrl()
                : "/house.jpg";

        Image image = new Image(imageUrl, "Property Image");
        image.setWidth("100%");
        image.setHeight("200px");
        image.getStyle().set("object-fit", "cover")
                .set("border-radius", "8px 8px 0 0");
        image.getElement().addEventListener("error", e ->
                image.setSrc("/house.jpg")
        );

        Div body = new Div();
        body.getStyle().set("padding", "16px");

        Span typeLabel = new Span(property.getType().name().replace("_", " "));
        typeLabel.addClassName("badge-primary");
        typeLabel.getStyle().set("font-size", "11px");

        Span priceSpan = new Span(property.getPrice() + " " + property.getCurrency() + "/month");
        priceSpan.getStyle().set("display", "block")
                .set("font-size", "20px")
                .set("font-weight", "bold")
                .set("color", "#28a745")
                .set("margin", "8px 0");

        body.add(typeLabel, priceSpan);

        if (property.getLocation() != null) {
            String locText = (property.getLocation().getDistrict() != null ? property.getLocation().getDistrict() : "")
                    + (property.getLocation().getRegion() != null ? ", " + property.getLocation().getRegion() : "");
            Span locSpan = new Span(locText);
            locSpan.getStyle().set("color", "#666").set("font-size", "13px").set("display", "block");
            body.add(locSpan);
        }

        if (property.getAmenity() != null && !property.getAmenity().isEmpty()) {
            body.add(createAmenityIcons(property.getAmenity()));
        }

        HorizontalLayout metaRow = new HorizontalLayout();
        metaRow.setWidthFull();
        metaRow.setAlignItems(FlexComponent.Alignment.CENTER);
        metaRow.getStyle().set("margin-top", "8px");

        double avgRating = reviewService.getAverageRating(property);
        Span ratingSpan = new Span("\u2605 " + String.format("%.1f", avgRating));
        ratingSpan.getStyle()
                .set("color", avgRating > 0 ? "#ffc107" : "#ccc")
                .set("font-size", "13px")
                .set("font-weight", "bold");

        User currentUser = SessionManager.getCurrentUser();
        boolean isFav = currentUser != null && favoriteService.isFavorite(currentUser, property);
        Span favIcon = new Span(isFav ? "\u2764" : "\u2661");
        favIcon.getStyle()
                .set("cursor", "pointer")
                .set("font-size", "20px")
                .set("color", isFav ? "#dc3545" : "#999")
                .set("margin-left", "auto")
                .set("transition", "color 0.2s");
        favIcon.addClickListener(e -> {
            if (currentUser == null) {
                Notification.show("Please login to save favorites", 3000, Notification.Position.MIDDLE);
                return;
            }
            boolean nowFav = favoriteService.toggleFavorite(currentUser, property);
            favIcon.setText(nowFav ? "\u2764" : "\u2661");
            favIcon.getStyle().set("color", nowFav ? "#dc3545" : "#999");
        });

        metaRow.add(ratingSpan, favIcon);
        body.add(metaRow);

        Div actions = new Div();
        actions.getStyle()
                .set("display", "flex")
                .set("gap", "8px")
                .set("padding", "12px 16px")
                .set("border-top", "1px solid #eee");

        Button viewBtn = new Button("View Details");
        viewBtn.addClassName("btn-primary");
        viewBtn.getStyle().set("flex", "1");
        viewBtn.addClickListener(e ->
                UI.getCurrent().navigate("property/" + property.getId())
        );

        Button bookBtn = new Button("Book Now");
        bookBtn.addClassName("btn-success");
        bookBtn.getStyle().set("flex", "1");
        bookBtn.addClickListener(e -> openBookingDialog(property));

        actions.add(viewBtn, bookBtn);
        card.add(image, body, actions);
        return card;
    }

    private Div createAmenityIcons(List<String> amenities) {
        Div container = new Div();
        container.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "4px")
                .set("margin-top", "8px");

        for (String amenity : amenities) {
            String icon = switch (amenity) {
                case "WiFi" -> "\uD83D\uDCF6";
                case "Parking" -> "\uD83D\uDD7F\uFE0F";
                case "Pool" -> "\uD83C\uDFCA";
                case "Gym" -> "\uD83D\uDCAA";
                case "Security" -> "\uD83D\uDD12";
                case "AC" -> "\u2744\uFE0F";
                case "Furnished" -> "\uD83D\uDECB\uFE0F";
                case "Balcony" -> "\uD83E\uDE9F";
                case "Elevator" -> "\uD83D\uDED7";
                default -> "\u2705";
            };
            Span tag = new Span(icon);
            tag.getStyle()
                    .set("background", "#f0f0f0")
                    .set("color", "#555")
                    .set("padding", "2px 6px")
                    .set("border-radius", "4px")
                    .set("font-size", "13px")
                    .set("display", "inline-flex")
                    .set("align-items", "center");
            container.add(tag);
        }
        return container;
    }

    private void openBookingDialog(Property property) {
        Optional<Booking> activeBooking = bookingService.findActiveBookingForProperty(property.getId());

        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Book " + property.getType().name().replace("_", " "));
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        if (activeBooking.isPresent()) {
            Booking ab = activeBooking.get();
            Div alertBanner = new Div();
            alertBanner.getStyle()
                    .set("background", "#fff3cd")
                    .set("color", "#856404")
                    .set("border", "1px solid #ffeeba")
                    .set("border-radius", "8px")
                    .set("padding", "12px")
                    .set("font-size", "14px")
                    .set("margin-bottom", "10px");
            alertBanner.setText("This property is currently occupied until " + ab.getFinishDate() +
                    ". It will be available for booking after that date.");
            content.add(alertBanner);
        }

        DatePicker startDate = new DatePicker("Start Date");
        startDate.setWidthFull();

        DatePicker endDate = new DatePicker("End Date");
        endDate.setWidthFull();

        ComboBox<String> paymentMethod = new ComboBox<>("Payment Method");
        paymentMethod.setItems("Phone (M-Pesa / Airtel Money)", "Bank Transfer");
        paymentMethod.setWidthFull();

        TextField phoneField = new TextField("Phone Number");
        phoneField.setWidthFull();
        phoneField.setPlaceholder("e.g. 0712345678");
        phoneField.setVisible(false);

        TextField bankNameField = new TextField("Bank Name");
        bankNameField.setWidthFull();
        bankNameField.setPlaceholder("e.g. CRDB Bank");
        bankNameField.setVisible(false);

        TextField bankAccountField = new TextField("Bank Account Number");
        bankAccountField.setWidthFull();
        bankAccountField.setPlaceholder("e.g. 1234567890");
        bankAccountField.setVisible(false);

        paymentMethod.addValueChangeListener(e -> {
            boolean isPhone = "Phone (M-Pesa / Airtel Money)".equals(e.getValue());
            phoneField.setVisible(isPhone);
            bankNameField.setVisible(!isPhone);
            bankAccountField.setVisible(!isPhone);
        });

        Button confirmBtn = new Button("Confirm Booking");
        confirmBtn.addClassName("btn-success");
        confirmBtn.addClickListener(ev -> {
            try {
                if (startDate.isEmpty() || endDate.isEmpty()) {
                    Notification.show("Please select dates", 3000, Notification.Position.MIDDLE);
                    return;
                }
                if (SessionManager.getCurrentUser() == null) {
                    Notification.show("Please login first", 3000, Notification.Position.MIDDLE);
                    return;
                }

                String method = paymentMethod.getValue();
                String phone = phoneField.getValue();
                String bankName = bankNameField.getValue();
                String bankAccount = bankAccountField.getValue();

                if (method != null && method.startsWith("Phone") && (phone == null || phone.isBlank())) {
                    Notification.show("Please enter phone number", 3000, Notification.Position.MIDDLE);
                    return;
                }
                if (method != null && method.startsWith("Bank") && (bankName == null || bankName.isBlank() || bankAccount == null || bankAccount.isBlank())) {
                    Notification.show("Please fill bank details", 3000, Notification.Position.MIDDLE);
                    return;
                }

                Booking booking = new Booking();
                booking.setStartDate(Date.from(startDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                booking.setFinishDate(Date.from(endDate.getValue().atStartOfDay(ZoneId.systemDefault()).toInstant()));
                booking.setStatus(BookingStatus.PENDING);
                booking.setProperty(property);
                booking.setUser(SessionManager.getCurrentUser());
                booking = bookingService.createBooking(booking);

                if (method != null) {
                    Payment payment = new Payment();
                    payment.setAmount(property.getPrice());
                    payment.setCurrency(property.getCurrency() != null ? property.getCurrency().name() : "TZS");
                    payment.setPaymentMethod(method.startsWith("Phone") ? "PHONE" : "BANK_TRANSFER");
                    payment.setPhoneNumber(method.startsWith("Phone") ? phone : null);
                    payment.setBankName(method.startsWith("Bank") ? bankName : null);
                    payment.setBankAccountNumber(method.startsWith("Bank") ? bankAccount : null);
                    payment.setStatus(TransactionStatus.PENDING);
                    payment.setBooking(booking);
                    payment.setUser(SessionManager.getCurrentUser());
                    paymentService.createPayment(payment);
                }

                dialog.close();
                Notification.show("Booking submitted! Waiting for approval.", 3000, Notification.Position.MIDDLE);
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, "Error creating booking", ex);
                Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.addClassName("btn-outline");
        cancelBtn.addClickListener(e -> dialog.close());

        content.add(startDate, endDate, paymentMethod, phoneField, bankNameField, bankAccountField,
                new HorizontalLayout(confirmBtn, cancelBtn));
        dialog.add(content);
        dialog.open();
    }
}