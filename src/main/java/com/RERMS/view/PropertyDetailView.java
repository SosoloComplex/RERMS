package com.RERMS.view;

import com.RERMS.model.*;
import com.RERMS.service.*;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Route(value = "property", layout = MainLayout.class)
public class PropertyDetailView extends VerticalLayout implements HasUrlParameter<String> {

    private static final Logger LOG = Logger.getLogger(PropertyDetailView.class.getName());
    private final PropertyService propertyService;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final ReviewService reviewService;
    private final FavoriteService favoriteService;
    private Property property;

    public PropertyDetailView(PropertyService propertyService, BookingService bookingService,
                              PaymentService paymentService, ReviewService reviewService,
                              FavoriteService favoriteService) {
        this.propertyService = propertyService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.reviewService = reviewService;
        this.favoriteService = favoriteService;

        setWidthFull();
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void setParameter(BeforeEvent event, @OptionalParameter String parameter) {
        if (parameter == null || parameter.isBlank()) {
            add(new H2("Property not found"));
            return;
        }
        try {
            Long propertyId = Long.parseLong(parameter);
            Optional<Property> opt = propertyService.findById(propertyId);
            if (opt.isPresent()) {
                this.property = opt.get();
                buildView();
            } else {
                add(new H2("Property not found"));
            }
        } catch (NumberFormatException e) {
            add(new H2("Invalid property ID"));
        }
    }

    private void buildView() {
        removeAll();

        RouterLink backLink = new RouterLink("← Back to Properties", PropertiesListView.class);
        backLink.getStyle()
                .set("color", "#1a73e8")
                .set("font-weight", "500")
                .set("margin-bottom", "16px")
                .set("display", "inline-block");
        add(backLink);

        H2 title = new H2(property.getType().name().replace("_", " "));
        title.getStyle().set("margin-bottom", "16px");
        add(title);

        Div contentRow = new Div();
        contentRow.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "1fr 1fr")
                .set("gap", "24px");
        contentRow.setWidthFull();

        Div leftColumn = new Div();
        leftColumn.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "16px");

        Div rightColumn = new Div();
        rightColumn.getStyle().set("display", "flex").set("flex-direction", "column").set("gap", "16px");

        leftColumn.add(buildImageCarousel());
        leftColumn.add(buildQuickInfoCard());

        rightColumn.add(buildDescriptionCard());
        rightColumn.add(buildLocationCard());

        contentRow.add(leftColumn, rightColumn);
        add(contentRow);

        Div fullWidthAmenities = buildAmenitiesCard();
        add(fullWidthAmenities);

        Div fullWidthReviews = buildReviewsSection();
        add(fullWidthReviews);

        User currentUser = SessionManager.getCurrentUser();
        boolean isFav = currentUser != null && favoriteService.isFavorite(currentUser, property);
        double avgRating = reviewService.getAverageRating(property);

        HorizontalLayout actionsBar = new HorizontalLayout();
        actionsBar.setWidthFull();
        actionsBar.setSpacing(true);
        actionsBar.getStyle().set("margin-top", "16px").set("flex-wrap", "wrap");

        Button bookNowBtn = new Button("Book Now");
        bookNowBtn.addClassName("btn-success");
        bookNowBtn.addClickListener(e -> openBookingDialog());

        Button favBtn = new Button(isFav ? "♥ Favorited" : "♡ Add to Favorites");
        favBtn.addClassName(isFav ? "btn-danger" : "btn-outline");
        favBtn.addClickListener(e -> {
            if (currentUser == null) {
                Notification.show("Please login first", 3000, Notification.Position.MIDDLE);
                return;
            }
            boolean nowFav = favoriteService.toggleFavorite(currentUser, property);
            favBtn.setText(nowFav ? "♥ Favorited" : "♡ Add to Favorites");
            favBtn.removeClassName(nowFav ? "btn-outline" : "btn-danger");
            favBtn.addClassName(nowFav ? "btn-danger" : "btn-outline");
            Notification.show(nowFav ? "Added to favorites" : "Removed from favorites", 2000, Notification.Position.MIDDLE);
        });

        Span avgRatingSpan = new Span();
        avgRatingSpan.setText("★ " + String.format("%.1f", avgRating) + " (" + reviewService.findByProperty(property).size() + " reviews)");
        avgRatingSpan.getStyle()
                .set("font-size", "16px")
                .set("font-weight", "600")
                .set("color", "#f39c12")
                .set("align-self", "center");

        actionsBar.add(bookNowBtn, favBtn, avgRatingSpan);
        add(actionsBar);
    }

    private Div buildImageCarousel() {
        Div container = new Div();
        container.addClassName("modern-card");
        container.getStyle().set("padding", "0").set("overflow", "hidden");

        List<PropertyImage> images = property.getPropertyImage();
        if (images != null && !images.isEmpty()) {
            String carouselId = "propCarousel_" + property.getId();
            Div carouselDiv = new Div();
            carouselDiv.setId(carouselId);
            carouselDiv.setWidthFull();
            carouselDiv.setHeight("400px");
            carouselDiv.getStyle()
                    .set("position", "relative")
                    .set("overflow", "hidden");
            container.add(carouselDiv);

            StringBuilder imageArray = new StringBuilder("[");
            for (int i = 0; i < images.size(); i++) {
                if (i > 0) imageArray.append(",");
                imageArray.append("'").append(images.get(i).getImageUrl().replace("'", "\\'")).append("'");
            }
            imageArray.append("]");

            UI.getCurrent().getPage().executeJs(
                "(function() {" +
                "  var container = document.getElementById('" + carouselId + "');" +
                "  if (!container) return;" +
                "  var images = " + imageArray.toString() + ";" +
                "  var currentIdx = 0;" +
                "  container.innerHTML = '';" +
                "  container.style.position = 'relative';" +
                "  var img = document.createElement('img');" +
                "  img.style.width = '100%';" +
                "  img.style.height = '100%';" +
                "  img.style.objectFit = 'cover';" +
                "  img.src = images[0];" +
                "  img.onerror = function() { this.src = '/house.jpg'; };" +
                "  container.appendChild(img);" +
                "  var prevBtn = document.createElement('button');" +
                "  prevBtn.innerHTML = '❮';" +
                "  prevBtn.style.cssText = 'position:absolute;top:50%;left:10px;transform:translateY(-50%);background:rgba(0,0,0,0.6);color:white;border:none;border-radius:50%;width:40px;height:40px;font-size:20px;cursor:pointer;z-index:10;display:flex;align-items:center;justify-content:center;';" +
                "  container.appendChild(prevBtn);" +
                "  var nextBtn = document.createElement('button');" +
                "  nextBtn.innerHTML = '❯';" +
                "  nextBtn.style.cssText = 'position:absolute;top:50%;right:10px;transform:translateY(-50%);background:rgba(0,0,0,0.6);color:white;border:none;border-radius:50%;width:40px;height:40px;font-size:20px;cursor:pointer;z-index:10;display:flex;align-items:center;justify-content:center;';" +
                "  container.appendChild(nextBtn);" +
                "  var dotsDiv = document.createElement('div');" +
                "  dotsDiv.style.cssText = 'position:absolute;bottom:10px;left:50%;transform:translateX(-50%);display:flex;gap:8px;z-index:10;';" +
                "  for (var i = 0; i < images.length; i++) {" +
                "    var dot = document.createElement('span');" +
                "    dot.style.cssText = 'width:12px;height:12px;border-radius:50%;background:' + (i === 0 ? '#28a745' : 'rgba(255,255,255,0.6)') + ';cursor:pointer;transition:all 0.3s;';" +
                "    dot.setAttribute('data-idx', i);" +
                "    dot.onclick = function() { currentIdx = parseInt(this.getAttribute('data-idx')); updateCarousel(); };" +
                "    dotsDiv.appendChild(dot);" +
                "  }" +
                "  container.appendChild(dotsDiv);" +
                "  function updateCarousel() {" +
                "    img.style.opacity = '0';" +
                "    setTimeout(function() {" +
                "      img.src = images[currentIdx];" +
                "      img.style.opacity = '1';" +
                "      var dots = dotsDiv.querySelectorAll('span');" +
                "      for (var i = 0; i < dots.length; i++) {" +
                "        dots[i].style.background = (i === currentIdx) ? '#28a745' : 'rgba(255,255,255,0.6)';" +
                "      }" +
                "    }, 200);" +
                "  }" +
                "  prevBtn.onclick = function() { currentIdx = (currentIdx - 1 + images.length) % images.length; updateCarousel(); };" +
                "  nextBtn.onclick = function() { currentIdx = (currentIdx + 1) % images.length; updateCarousel(); };" +
                "  img.style.transition = 'opacity 0.3s';" +
                "})();"
            );
        } else {
            Image img = new Image("/house.jpg", "Property");
            img.setWidth("100%");
            img.setHeight("400px");
            img.getStyle().set("object-fit", "cover").set("display", "block");
            container.add(img);
        }
        return container;
    }

    private Div buildQuickInfoCard() {
        Div card = new Div();
        card.addClassName("modern-card");

        Span priceSpan = new Span(property.getPrice() + " " + (property.getCurrency() != null ? property.getCurrency().name() : "TZS") + "/month");
        priceSpan.getStyle().set("font-size", "24px").set("font-weight", "bold").set("color", "#28a745");

        Span typeSpan = new Span("Type: " + property.getType().name().replace("_", " "));
        typeSpan.getStyle().set("display", "block").set("margin-top", "8px").set("font-size", "14px").set("color", "#666");

        Span availSpan = new Span(Boolean.TRUE.equals(property.getAvailable()) ? "Available" : "Currently Rented");
        availSpan.addClassName(Boolean.TRUE.equals(property.getAvailable()) ? "badge-success" : "badge-danger");
        availSpan.getStyle().set("margin-top", "8px").set("display", "inline-block");

        card.add(priceSpan, typeSpan, availSpan);
        return card;
    }

    private Div buildDescriptionCard() {
        Div card = new Div();
        card.addClassName("modern-card");

        H4 descTitle = new H4("Description");
        descTitle.getStyle().set("margin", "0 0 8px 0");

        Paragraph descText = new Paragraph(property.getDescription() != null && !property.getDescription().isBlank()
                ? property.getDescription() : "No description available.");
        descText.getStyle().set("color", "#555").set("line-height", "1.6").set("margin", "0");

        card.add(descTitle, descText);
        return card;
    }

    private Div buildLocationCard() {
        Div card = new Div();
        card.addClassName("modern-card");

        H4 locTitle = new H4("Location");
        locTitle.getStyle().set("margin", "0 0 8px 0");
        card.add(locTitle);

        Location loc = property.getLocation();
        if (loc != null) {
            String locText = (loc.getStreet() != null ? loc.getStreet() + ", " : "")
                    + (loc.getDistrict() != null ? loc.getDistrict() + ", " : "")
                    + (loc.getRegion() != null ? loc.getRegion() : "");
            Span locSpan = new Span(locText);
            locSpan.getStyle().set("display", "block").set("margin-bottom", "12px").set("color", "#555");
            card.add(locSpan);

            if (loc.getLatitude() != null && loc.getLongitude() != null) {
                String mapId = "propMap_" + property.getId();
                Div mapDiv = new Div();
                mapDiv.setId(mapId);
                mapDiv.setWidthFull();
                mapDiv.setHeight("250px");
                mapDiv.getStyle().set("border-radius", "8px").set("overflow", "hidden");
                card.add(mapDiv);

                String lat = loc.getLatitude();
                String lng = loc.getLongitude();
                UI.getCurrent().getPage().executeJs(
                    "if (typeof L === 'undefined') {" +
                    "  var link = document.createElement('link');" +
                    "  link.rel = 'stylesheet';" +
                    "  link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css';" +
                    "  document.head.appendChild(link);" +
                    "  var script = document.createElement('script');" +
                    "  script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';" +
                    "  script.onload = function() { showMap(); };" +
                    "  document.head.appendChild(script);" +
                    "} else { setTimeout(showMap, 100); }" +
                    "function showMap() {" +
                    "  var existing = L.DomUtil.get('" + mapId + "');" +
                    "  if (existing && existing._leaflet_id) { existing._leaflet_id = null; }" +
                    "  var map = L.map('" + mapId + "').setView([" + lat + ", " + lng + "], 15);" +
                    "  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {" +
                    "    attribution: '© OpenStreetMap'" +
                    "  }).addTo(map);" +
                    "  L.marker([" + lat + ", " + lng + "]).addTo(map);" +
                    "}"
                );
            } else {
                card.add(new Span("Map not available for this location."));
            }
        } else {
            card.add(new Span("Location not specified."));
        }
        return card;
    }

    private Div buildAmenitiesCard() {
        Div card = new Div();
        card.addClassName("modern-card");
        card.setWidthFull();

        H4 amTitle = new H4("Amenities");
        amTitle.getStyle().set("margin", "0 0 12px 0");
        card.add(amTitle);

        if (property.getAmenity() != null && !property.getAmenity().isEmpty()) {
            Div tagsContainer = new Div();
            tagsContainer.getStyle()
                    .set("display", "flex")
                    .set("flex-wrap", "wrap")
                    .set("gap", "8px");

            for (String amenity : property.getAmenity()) {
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

                Span tag = new Span(icon + " " + amenity);
                tag.getStyle()
                        .set("background", "#e8f4fd")
                        .set("color", "#0056b3")
                        .set("padding", "6px 14px")
                        .set("border-radius", "20px")
                        .set("font-size", "13px")
                        .set("display", "inline-flex")
                        .set("align-items", "center")
                        .set("gap", "6px")
                        .set("border", "1px solid #cce5ff");
                tagsContainer.add(tag);
            }
            card.add(tagsContainer);
        } else {
            card.add(new Span("No amenities listed."));
        }
        return card;
    }

    private Div buildReviewsSection() {
        Div container = new Div();
        container.addClassName("modern-card");
        container.setWidthFull();

        H4 revTitle = new H4("Reviews");
        revTitle.getStyle().set("margin", "0 0 16px 0");
        container.add(revTitle);

        List<Review> reviews = reviewService.findByProperty(property);

        if (reviews.isEmpty()) {
            container.add(new Span("No reviews yet. Be the first to review!"));
        } else {
            for (Review review : reviews) {
                Div reviewCard = new Div();
                reviewCard.getStyle()
                        .set("padding", "12px 0")
                        .set("border-bottom", "1px solid #eee");

                String reviewerName = review.getUser() != null
                        ? review.getUser().getFirstName() + " " + (review.getUser().getLastName() != null ? review.getUser().getLastName() : "")
                        : "Anonymous";

                Span nameSpan = new Span(reviewerName);
                nameSpan.getStyle().set("font-weight", "600").set("font-size", "14px");

                Span starsSpan = new Span(getStarString(review.getRating()));
                starsSpan.getStyle().set("color", "#f39c12").set("margin-left", "8px").set("font-size", "14px");

                Span dateSpan = new Span(review.getCreatedAt() != null ? review.getCreatedAt().toLocalDate().toString() : "");
                dateSpan.getStyle().set("color", "#999").set("font-size", "12px").set("margin-left", "12px");

                HorizontalLayout header = new HorizontalLayout(nameSpan, starsSpan, dateSpan);
                header.setAlignItems(FlexComponent.Alignment.CENTER);
                header.setSpacing(false);

                Paragraph comment = new Paragraph(review.getComment() != null && !review.getComment().isBlank()
                        ? review.getComment() : "No comment.");
                comment.getStyle().set("margin", "4px 0 0 0").set("color", "#555").set("font-size", "14px");

                reviewCard.add(header, comment);
                container.add(reviewCard);
            }
        }

        User currentUser = SessionManager.getCurrentUser();
        if (currentUser != null && canAddReview(currentUser)) {
            Div divider = new Div();
            divider.getStyle().set("border-top", "2px solid #eee").set("margin", "16px 0");
            container.add(divider);

            H4 addRevTitle = new H4("Write a Review");
            addRevTitle.getStyle().set("margin", "0 0 12px 0");
            container.add(addRevTitle);

            ComboBox<Integer> ratingCombo = new ComboBox<>("Rating");
            ratingCombo.setItems(1, 2, 3, 4, 5);
            ratingCombo.setValue(5);
            ratingCombo.setWidth("120px");

            TextArea commentField = new TextArea("Comment");
            commentField.setWidthFull();
            commentField.setPlaceholder("Share your experience...");
            commentField.setMinHeight("80px");

            Button submitReviewBtn = new Button("Submit Review");
            submitReviewBtn.addClassName("btn-primary");
            submitReviewBtn.addClickListener(e -> {
                if (commentField.getValue() == null || commentField.getValue().isBlank()) {
                    Notification.show("Please enter a comment", 3000, Notification.Position.MIDDLE);
                    return;
                }
                try {
                    Review review = new Review();
                    review.setRating(ratingCombo.getValue() != null ? ratingCombo.getValue() : 5);
                    review.setComment(commentField.getValue());
                    review.setProperty(property);
                    review.setUser(currentUser);
                    reviewService.createReview(review);
                    Notification.show("Review submitted!", 3000, Notification.Position.MIDDLE);
                    refreshView();
                } catch (Exception ex) {
                    LOG.log(Level.SEVERE, "Error submitting review", ex);
                    Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
                }
            });

            container.add(ratingCombo, commentField, submitReviewBtn);
        }

        return container;
    }

    private boolean canAddReview(User user) {
        List<Booking> userBookings = bookingService.findByUser(user);
        return userBookings.stream().anyMatch(b ->
                b.getProperty() != null && b.getProperty().getId().equals(property.getId()) &&
                (b.getStatus() == BookingStatus.ACTIVE || b.getStatus() == BookingStatus.APPROVED));
    }

    private void refreshView() {
        UI.getCurrent().navigate("property/" + property.getId());
    }

    private String getStarString(int rating) {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            stars.append(i < rating ? "★" : "☆");
        }
        return stars.toString();
    }

    private void openBookingDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Book " + property.getType().name().replace("_", " "));
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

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

        Button confirmBtn = new Button("Confirm Booking", ev -> {
            try {
                if (startDate.isEmpty() || endDate.isEmpty()) {
                    Notification.show("Please select dates", 3000, Notification.Position.MIDDLE);
                    return;
                }
                User currentUser = SessionManager.getCurrentUser();
                if (currentUser == null) {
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
                booking.setUser(currentUser);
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
                    payment.setUser(currentUser);
                    paymentService.createPayment(payment);
                }

                dialog.close();
                Notification.show("Booking submitted! Waiting for approval.", 3000, Notification.Position.MIDDLE);
            } catch (Exception ex) {
                LOG.log(Level.SEVERE, "Error creating booking", ex);
                Notification.show("Error: " + ex.getMessage(), 5000, Notification.Position.MIDDLE);
            }
        });
        confirmBtn.addClassName("btn-success");

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.getStyle()
                .set("background", "#6c757d")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px 20px")
                .set("cursor", "pointer");

        content.add(startDate, endDate, paymentMethod, phoneField, bankNameField, bankAccountField, new HorizontalLayout(confirmBtn, cancelBtn));
        dialog.add(content);
        dialog.open();
    }
}
