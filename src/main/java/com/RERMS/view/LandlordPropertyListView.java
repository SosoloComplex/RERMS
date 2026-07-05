package com.RERMS.view;

import com.RERMS.model.Booking;
import com.RERMS.model.BookingStatus;
import com.RERMS.model.Currency;
import com.RERMS.model.Location;
import com.RERMS.model.Property;
import com.RERMS.model.PropertyImage;
import com.RERMS.model.Type;
import com.RERMS.repository.LocationRepository;
import com.RERMS.service.BookingService;
import com.RERMS.service.PropertyService;
import com.RERMS.util.LocationData;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MultiFileBuffer;
import com.vaadin.flow.router.Route;

import java.util.ArrayList;
import java.util.List;

import static com.RERMS.util.FileUploadUtil.saveFile;

@Route(value = "landlord-properties", layout = MainLayout.class)
public class LandlordPropertyListView extends VerticalLayout {

    private final PropertyService propertyService;
    private final LocationRepository locationRepository;
    private final BookingService bookingService;
    private Grid<Property> grid;
    private Grid<Booking> bookingGrid;
    private final Span titleCount = new Span();

    public LandlordPropertyListView(PropertyService propertyService, LocationRepository locationRepository, BookingService bookingService) {
        this.propertyService = propertyService;
        this.locationRepository = locationRepository;
        this.bookingService = bookingService;
        setWidthFull();
        setPadding(true);
        setSpacing(true);

        buildHeader();
        buildPropertyGrid();
        buildBookingSection();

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
    }

    private void buildHeader() {
        HorizontalLayout header = new HorizontalLayout();
        header.setWidthFull();
        header.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);

        H2 title = new H2("My Properties");
        title.addClassName("section-title");
        title.getStyle().set("margin", "0");

        titleCount.addClassName("badge-secondary");
        titleCount.getStyle().set("font-size", "14px").set("margin-left", "12px");

        Button addPropertyBtn = new Button("Add New Property", e -> openAddPropertyDialog());
        addPropertyBtn.addClassName("btn-success");

        header.add(title, titleCount, addPropertyBtn);
        header.expand(title);
        add(header);
    }

    private void buildPropertyGrid() {
        Div wrapper = new Div();
        wrapper.addClassName("modern-card");
        wrapper.setWidthFull();
        wrapper.getStyle().set("padding", "16px");

        grid = new Grid<>(Property.class);
        grid.setWidthFull();
        grid.removeAllColumns();

        grid.addComponentColumn(property -> {
            String imageUrl = property.getPropertyImage() != null && !property.getPropertyImage().isEmpty()
                    ? property.getPropertyImage().get(0).getImageUrl()
                    : "/house.jpg";
            Image thumb = new Image(imageUrl, "thumb");
            thumb.setWidth("60px");
            thumb.setHeight("60px");
            thumb.getStyle().set("object-fit", "cover").set("border-radius", "4px");
            thumb.getElement().addEventListener("error", e ->
                    thumb.setSrc("/house.jpg")
            );
            return thumb;
        }).setHeader("Image");

        grid.addColumn(Property::getType).setHeader("Type");
        grid.addColumn(Property::getPrice).setHeader("Price");
        grid.addColumn(Property::getCurrency).setHeader("Currency");
        grid.addColumn(p -> Boolean.TRUE.equals(p.getAvailable()) ? "Available" : "Unavailable")
                .setHeader("Status");

        grid.addColumn(property -> {
            List<Booking> bookings = property.getBooking();
            return bookings != null ? bookings.size() : 0;
        }).setHeader("Bookings");

        grid.addComponentColumn(property -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "8px");

            Icon editIcon = new Icon(VaadinIcon.EDIT);
            editIcon.setSize("20px");
            editIcon.getStyle().set("cursor", "pointer").set("color", "#007bff");
            editIcon.addClickListener(e -> editProperty(property));

            Icon toggleIcon = new Icon(Boolean.TRUE.equals(property.getAvailable()) ? VaadinIcon.CHECK_CIRCLE : VaadinIcon.BAN);
            toggleIcon.setSize("20px");
            toggleIcon.getStyle()
                    .set("cursor", "pointer")
                    .set("color", Boolean.TRUE.equals(property.getAvailable()) ? "#28a745" : "#ff6b6b");
            toggleIcon.addClickListener(e -> {
                property.setAvailable(!Boolean.TRUE.equals(property.getAvailable()));
                propertyService.updateProperty(property);
                refreshGrid();
                Notification.show("Property " + (Boolean.TRUE.equals(property.getAvailable()) ? "available" : "unavailable"), 2000, Notification.Position.MIDDLE);
            });

            Icon deleteIcon = new Icon(VaadinIcon.TRASH);
            deleteIcon.setSize("20px");
            deleteIcon.getStyle().set("cursor", "pointer").set("color", "#dc3545");
            deleteIcon.addClickListener(e -> {
                Dialog confirm = new Dialog();
                confirm.setHeaderTitle("Confirm Deletion");
                Span msg = new Span("Are you sure you want to delete " + property.getType().name().replace("_", " ") + " (Price: " + property.getPrice() + ")?");
                Button yesBtn = new Button("Yes, Delete");
                yesBtn.addClassName("btn-danger");
                yesBtn.addClickListener(ev -> {
                    propertyService.deleteProperty(property.getId());
                    refreshGrid();
                    confirm.close();
                    Notification.show("Property deleted", 2000, Notification.Position.MIDDLE);
                });
                Button noBtn = new Button("Cancel");
                noBtn.addClassName("btn-outline");
                noBtn.addClickListener(ev -> confirm.close());
                confirm.add(msg, new HorizontalLayout(yesBtn, noBtn));
                confirm.open();
            });

            actions.add(editIcon, toggleIcon, deleteIcon);
            return actions;
        }).setHeader("Actions");

        wrapper.add(grid);
        add(wrapper);
        refreshGrid();
    }

    private void buildBookingSection() {
        H2 bookingTitle = new H2("Booking Requests");
        bookingTitle.addClassName("section-title");
        bookingTitle.getStyle().set("margin-top", "30px");

        Div wrapper = new Div();
        wrapper.addClassName("modern-card");
        wrapper.setWidthFull();
        wrapper.getStyle().set("padding", "16px");

        bookingGrid = new Grid<>(Booking.class);
        bookingGrid.setWidthFull();
        bookingGrid.addClassName("striped-grid");
        bookingGrid.removeAllColumns();
        bookingGrid.addColumn(b -> b.getProperty().getType().name().replace("_", " ")).setHeader("Property");
        bookingGrid.addColumn(b -> b.getUser().getFirstName() + " " + b.getUser().getLastName()).setHeader("Tenant");
        bookingGrid.addColumn(b -> b.getUser().getEmail()).setHeader("Email");
        bookingGrid.addColumn(b -> b.getUser().getPhoneNumber()).setHeader("Phone");
        bookingGrid.addColumn(Booking::getStartDate).setHeader("Start Date");
        bookingGrid.addColumn(Booking::getFinishDate).setHeader("End Date");
        bookingGrid.addColumn(Booking::getStatus).setHeader("Status");

        bookingGrid.addComponentColumn(booking -> {
            HorizontalLayout actions = new HorizontalLayout();
            actions.getStyle().set("gap", "8px");

            if (booking.getStatus() == BookingStatus.PENDING) {
                Button approveBtn = new Button("Approve");
                approveBtn.addClassName("btn-success");
                approveBtn.getStyle().set("font-size", "12px");
                approveBtn.addClickListener(e -> {
                    bookingService.approveBooking(booking.getId());
                    Notification.show("Booking approved!", 3000, Notification.Position.MIDDLE);
                    refreshBookingGrid();
                });

                Button rejectBtn = new Button("Reject");
                rejectBtn.addClassName("btn-danger");
                rejectBtn.getStyle().set("font-size", "12px");
                rejectBtn.addClickListener(e -> {
                    bookingService.rejectBooking(booking.getId());
                    Notification.show("Booking rejected", 3000, Notification.Position.MIDDLE);
                    refreshBookingGrid();
                });

                actions.add(approveBtn, rejectBtn);
            } else {
                String statusClass = switch (booking.getStatus()) {
                    case ACTIVE -> "badge-success";
                    case REJECTED, CANCELLED -> "badge-danger";
                    default -> "badge-secondary";
                };
                Span statusSpan = new Span(booking.getStatus().name());
                statusSpan.addClassName(statusClass);
                actions.add(statusSpan);
            }

            return actions;
        }).setHeader("Actions");

        wrapper.add(bookingGrid);
        add(bookingTitle, wrapper);
        refreshBookingGrid();
    }

    private void refreshGrid() {
        grid.setItems(loadProperties());
        titleCount.setText("(" + loadProperties().size() + ")");
    }

    private List<Property> loadProperties() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            return propertyService.findByUser(user);
        }
        return propertyService.getAllProperties();
    }

    private void refreshBookingGrid() {
        bookingGrid.setItems(loadBookings());
    }

    private List<Booking> loadBookings() {
        var user = SessionManager.getCurrentUser();
        if (user != null) {
            return bookingService.findBookingsByPropertyOwner(user);
        }
        return List.of();
    }

    private void openAddPropertyDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add New Property");
        dialog.setWidth("700px");

        FormLayout formLayout = new FormLayout();

        ComboBox<Type> type = new ComboBox<>("Type");
        type.setItems(Type.values());
        type.setWidthFull();

        NumberField priceField = new NumberField("Price");
        priceField.setWidthFull();

        ComboBox<Currency> currency = new ComboBox<>("Currency");
        currency.setItems(Currency.values());
        currency.setWidthFull();

        TextArea descriptionField = new TextArea("Description");
        descriptionField.setWidthFull();

        CheckboxGroup<String> amenities = new CheckboxGroup<>();
        amenities.setLabel("Amenities");
        amenities.setItems("WiFi", "Parking", "Pool", "Gym", "Security", "AC", "Furnished", "Balcony", "Elevator");
        amenities.setWidthFull();

        MultiFileBuffer buffer = new MultiFileBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/gif", "image/webp");
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setMaxFiles(5);
        upload.getElement().setAttribute("multiple", true);
        upload.setUploadButton(new Button("Upload Images"));

        Div imagePreviewContainer = new Div();
        imagePreviewContainer.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "10px")
                .set("margin-top", "10px");

        List<String> uploadedImageUrls = new ArrayList<>();
        List<Div> imagePreviewItems = new ArrayList<>();

        upload.addSucceededListener(e -> {
            try {
                String imageUrl = saveFile(buffer.getInputStream(e.getFileName()), e.getFileName());
                uploadedImageUrls.add(imageUrl);

                Div wrapper = new Div();
                wrapper.getStyle()
                        .set("position", "relative")
                        .set("display", "inline-block");

                Image preview = new Image(imageUrl, "Property Image");
                preview.setWidth("100px");
                preview.setHeight("100px");
                preview.getStyle().set("object-fit", "cover")
                        .set("border-radius", "4px")
                        .set("border", "1px solid #ddd");

                Button removeBtn = new Button("X");
                removeBtn.getStyle()
                        .set("position", "absolute")
                        .set("top", "-8px")
                        .set("right", "-8px")
                        .set("background", "#ff4444")
                        .set("color", "white")
                        .set("border", "none")
                        .set("border-radius", "50%")
                        .set("width", "22px")
                        .set("height", "22px")
                        .set("font-size", "12px")
                        .set("font-weight", "bold")
                        .set("cursor", "pointer")
                        .set("display", "flex")
                        .set("align-items", "center")
                        .set("justify-content", "center")
                        .set("padding", "0")
                        .set("line-height", "1");
                removeBtn.addClickListener(ev -> {
                    imagePreviewContainer.remove(wrapper);
                    imagePreviewItems.remove(wrapper);
                    uploadedImageUrls.remove(imageUrl);
                });

                wrapper.add(preview, removeBtn);
                imagePreviewContainer.add(wrapper);
                imagePreviewItems.add(wrapper);
            } catch (Exception ex) {
                Notification.show("Failed to upload: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        upload.addFailedListener(e ->
                Notification.show("Upload failed: " + e.getReason().getMessage(), 3000, Notification.Position.MIDDLE)
        );

        Div mapContainer = new Div();
        mapContainer.setId("propertyMap");
        mapContainer.setWidthFull();
        mapContainer.setHeight("300px");
        mapContainer.getStyle()
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("margin-top", "10px");

        TextField latitudeField = new TextField("Latitude");
        latitudeField.setReadOnly(true);
        latitudeField.setWidth("50%");

        TextField longitudeField = new TextField("Longitude");
        longitudeField.setReadOnly(true);
        longitudeField.setWidth("50%");

        HorizontalLayout latLngLayout = new HorizontalLayout(latitudeField, longitudeField);
        latLngLayout.setWidthFull();

        ComboBox<String> regionField = new ComboBox<>("Region");
        regionField.setItems(LocationData.getAllRegions());
        regionField.setWidthFull();

        ComboBox<String> districtField = new ComboBox<>("District");
        districtField.setWidthFull();

        regionField.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                districtField.setItems(LocationData.getDistricts(e.getValue()));
            } else {
                districtField.setItems(LocationData.getAllDistricts());
            }
        });

        TextField streetField = new TextField("Street");
        streetField.setWidthFull();

        Button saveBtn = new Button("Save");
        saveBtn.addClassName("btn-success");
        saveBtn.addClickListener(e -> {
            if (priceField.isEmpty() || descriptionField.isEmpty() || type.isEmpty() || currency.isEmpty()) {
                Notification.show("Please fill all fields", 3000, Notification.Position.MIDDLE);
                return;
            }

            Property property = new Property();
            property.setType(type.getValue());
            property.setPrice(priceField.getValue());
            property.setCurrency(currency.getValue());
            property.setDescription(descriptionField.getValue());
            property.setAvailable(true);
            property.setUser(SessionManager.getCurrentUser());

            if (!amenities.isEmpty()) {
                property.setAmenity(new java.util.ArrayList<>(amenities.getValue()));
            }

            if (!uploadedImageUrls.isEmpty()) {
                List<PropertyImage> images = new ArrayList<>();
                for (String url : uploadedImageUrls) {
                    PropertyImage pi = new PropertyImage();
                    pi.setImageUrl(url);
                    pi.setProperty(property);
                    images.add(pi);
                }
                property.setPropertyImage(images);
            }

            boolean hasLocationData = regionField.getValue() != null
                    || districtField.getValue() != null
                    || streetField.getValue() != null
                    || (!latitudeField.isEmpty() && !longitudeField.isEmpty());

            if (hasLocationData) {
                Location location = new Location();
                if (!latitudeField.isEmpty() && !longitudeField.isEmpty()) {
                    location.setLatitude(latitudeField.getValue());
                    location.setLongitude(longitudeField.getValue());
                }
                location.setRegion(regionField.getValue());
                location.setDistrict(districtField.getValue());
                location.setStreet(streetField.getValue());
                location.setProperty(property);
                property.setLocation(location);
            }

            propertyService.createProperty(property);
            dialog.close();
            refreshGrid();
            Notification.show("Property added successfully!", 3000, Notification.Position.MIDDLE);
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.addClassName("btn-outline");
        cancelBtn.addClickListener(e -> dialog.close());

        formLayout.add(type, priceField, currency, descriptionField, amenities, regionField, districtField, streetField, upload, imagePreviewContainer);
        dialog.add(formLayout, mapContainer, latLngLayout, new HorizontalLayout(saveBtn, cancelBtn));
        dialog.addOpenedChangeListener(e -> {
            if (e.isOpened()) {
                initMap(latitudeField, longitudeField);
            }
        });
        dialog.open();
    }

    private void initMap(TextField latField, TextField lngField) {
        UI.getCurrent().getPage().executeJs(
            "if (typeof L === 'undefined') {" +
            "  var link = document.createElement('link');" +
            "  link.rel = 'stylesheet';" +
            "  link.href = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.css';" +
            "  document.head.appendChild(link);" +
            "  var script = document.createElement('script');" +
            "  script.src = 'https://unpkg.com/leaflet@1.9.4/dist/leaflet.js';" +
            "  script.onload = function() { initMapFn(); };" +
            "  document.head.appendChild(script);" +
            "} else { initMapFn(); }" +
            "function initMapFn() {" +
            "  var map = L.map('propertyMap').setView([-6.7924, 39.2083], 13);" +
            "  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {" +
            "    attribution: '\u00a9 OpenStreetMap'" +
            "  }).addTo(map);" +
            "  var marker;" +
            "  map.on('click', function(e) {" +
            "    if (marker) map.removeLayer(marker);" +
            "    marker = L.marker(e.latlng).addTo(map);" +
            "    var lat = e.latlng.lat.toFixed(6);" +
            "    var lng = e.latlng.lng.toFixed(6);" +
            "    var latEl = document.querySelector('vaadin-text-field');" +
            "    var fields = document.querySelectorAll('vaadin-text-field');" +
            "    for (var i = 0; i < fields.length; i++) {" +
            "      var label = fields[i].querySelector('[slot=\"label\"]');" +
            "      if (label && label.textContent === 'Latitude') fields[i].value = lat;" +
            "      if (label && label.textContent === 'Longitude') fields[i].value = lng;" +
            "    }" +
            "  });" +
            "}"
        );
    }

    private void editProperty(Property property) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Edit Property");
        dialog.setWidth("700px");

        FormLayout formLayout = new FormLayout();

        ComboBox<Type> typeField = new ComboBox<>("Type");
        typeField.setItems(Type.values());
        typeField.setValue(property.getType());
        typeField.setWidthFull();

        NumberField priceField = new NumberField("Price");
        priceField.setValue(property.getPrice());

        ComboBox<Currency> currency = new ComboBox<>("Currency");
        currency.setItems(Currency.values());
        currency.setValue(property.getCurrency());

        TextArea descriptionField = new TextArea("Description");
        descriptionField.setWidthFull();
        descriptionField.setValue(property.getDescription());

        CheckboxGroup<String> amenities = new CheckboxGroup<>();
        amenities.setLabel("Amenities");
        amenities.setItems("WiFi", "Parking", "Pool", "Gym", "Security", "AC", "Furnished", "Balcony", "Elevator");
        if (property.getAmenity() != null) {
            amenities.setValue(new java.util.HashSet<>(property.getAmenity()));
        }
        amenities.setWidthFull();

        ComboBox<String> regionField = new ComboBox<>("Region");
        regionField.setItems(LocationData.getAllRegions());
        regionField.setWidthFull();
        if (property.getLocation() != null) {
            regionField.setValue(property.getLocation().getRegion());
        }

        ComboBox<String> districtField = new ComboBox<>("District");
        districtField.setWidthFull();

        if (property.getLocation() != null) {
            districtField.setItems(LocationData.getDistricts(property.getLocation().getRegion()));
            districtField.setValue(property.getLocation().getDistrict());
        } else {
            districtField.setItems(LocationData.getAllDistricts());
        }

        regionField.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                districtField.setItems(LocationData.getDistricts(e.getValue()));
            } else {
                districtField.setItems(LocationData.getAllDistricts());
            }
        });

        TextField streetField = new TextField("Street");
        streetField.setWidthFull();
        if (property.getLocation() != null) {
            streetField.setValue(property.getLocation().getStreet());
        }

        MultiFileBuffer buffer = new MultiFileBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/gif", "image/webp");
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setMaxFiles(5);
        upload.getElement().setAttribute("multiple", true);
        upload.setUploadButton(new Button("Upload Images"));

        Div imagePreviewContainer = new Div();
        imagePreviewContainer.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("gap", "10px")
                .set("margin-top", "10px");

        List<String> uploadedImageUrls = new ArrayList<>();
        if (property.getPropertyImage() != null) {
            for (PropertyImage pi : property.getPropertyImage()) {
                uploadedImageUrls.add(pi.getImageUrl());
                Image preview = new Image(pi.getImageUrl(), "Property Image");
                preview.setWidth("100px");
                preview.setHeight("100px");
                preview.getStyle().set("object-fit", "cover")
                        .set("border-radius", "4px")
                        .set("border", "1px solid #ddd");
                imagePreviewContainer.add(preview);
            }
        }

        upload.addSucceededListener(e -> {
            try {
                String imageUrl = saveFile(buffer.getInputStream(e.getFileName()), e.getFileName());
                uploadedImageUrls.add(imageUrl);

                Image preview = new Image(imageUrl, "Property Image");
                preview.setWidth("100px");
                preview.setHeight("100px");
                preview.getStyle().set("object-fit", "cover")
                        .set("border-radius", "4px")
                        .set("border", "1px solid #ddd");
                imagePreviewContainer.add(preview);
            } catch (Exception ex) {
                Notification.show("Failed to upload: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        upload.addFailedListener(e ->
                Notification.show("Upload failed: " + e.getReason().getMessage(), 3000, Notification.Position.MIDDLE)
        );

        Button saveBtn = new Button("Save");
        saveBtn.addClassName("btn-success");
        saveBtn.addClickListener(e -> {
            if (typeField.isEmpty() || priceField.isEmpty() || descriptionField.isEmpty()) {
                Notification.show("Please fill all fields", 3000, Notification.Position.MIDDLE);
                return;
            }

            property.setType(typeField.getValue());
            property.setPrice(priceField.getValue());
            property.setCurrency(currency.getValue());
            property.setDescription(descriptionField.getValue());
            property.setAmenity(new java.util.ArrayList<>(amenities.getValue()));

            if (!uploadedImageUrls.isEmpty()) {
                List<PropertyImage> images = new ArrayList<>();
                for (String url : uploadedImageUrls) {
                    PropertyImage pi = new PropertyImage();
                    pi.setImageUrl(url);
                    pi.setProperty(property);
                    images.add(pi);
                }
                property.setPropertyImage(images);
            }

            Location loc = property.getLocation();
            if (loc == null) {
                loc = new Location();
                loc.setProperty(property);
                property.setLocation(loc);
            }
            loc.setRegion(regionField.getValue());
            loc.setDistrict(districtField.getValue());
            loc.setStreet(streetField.getValue());

            propertyService.updateProperty(property);
            dialog.close();
            refreshGrid();
            Notification.show("Property updated successfully!", 3000, Notification.Position.MIDDLE);
        });

        Button cancelBtn = new Button("Cancel");
        cancelBtn.addClassName("btn-outline");
        cancelBtn.addClickListener(e -> dialog.close());

        formLayout.add(typeField, priceField, currency, descriptionField, amenities, regionField, districtField, streetField, upload, imagePreviewContainer);
        dialog.add(formLayout, new HorizontalLayout(saveBtn, cancelBtn));
        dialog.open();
    }
}