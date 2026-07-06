package com.RERMS.view;

import com.RERMS.model.Role;
import com.RERMS.model.User;
import com.RERMS.service.UserService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;

import java.util.Arrays;
import java.util.List;

@Route("register")
public class RegisterView extends VerticalLayout {

    private int currentImageIndex = 0;
    private List<String> imageUrls;
    private Image slideshowImage;
    private UI currentUI;

    private final UserService userService;

    public RegisterView(UserService userService) {
        this.userService = userService;
        initializeImageUrls();
        registerForm();
        setupSlideshow();
        injectDarkStyles();
    }

    private void injectDarkStyles() {
        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.id = 'rerms-register-styles';" +
            "s.textContent = `" +
            "  [theme='dark'] vaadin-input-container {" +
            "    background: #2a2a4e !important;" +
            "    color: #e0e0e0 !important;" +
            "    border-color: #3a3a5e !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field input," +
            "  [theme='dark'] vaadin-text-area textarea," +
            "  [theme='dark'] vaadin-email-field input," +
            "  [theme='dark'] vaadin-password-field input," +
            "  [theme='dark'] vaadin-number-field input {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field label," +
            "  [theme='dark'] vaadin-email-field label," +
            "  [theme='dark'] vaadin-password-field label," +
            "  [theme='dark'] vaadin-combo-box label {" +
            "    color: #e0e0e0 !important;" +
            "    opacity: 1 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field [part='label']," +
            "  [theme='dark'] vaadin-email-field [part='label']," +
            "  [theme='dark'] vaadin-password-field [part='label'] {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-combo-box [part='label'] {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "`;" +
            "document.head.appendChild(s);"
        );
    }

    private void initializeImageUrls() {
        imageUrls = Arrays.asList(
                "/house.jpg",
                "/house2.jpg",
                "/house3.jpg",
                "/house4.jpg",
                "/house5.jpg"
        );
    }

    private void setupSlideshow() {
        currentUI = UI.getCurrent();
        UI.getCurrent().setPollInterval(10000);
        UI.getCurrent().addPollListener(event -> changeImage());
    }

    private void changeImage() {
        if (slideshowImage != null) {
            currentImageIndex = (currentImageIndex + 1) % imageUrls.size();
            String nextImageUrl = imageUrls.get(currentImageIndex);

            currentUI.getPage().executeJs(
                    "const img = document.getElementById('slideshow-image');" +
                            "if(img) {" +
                            "  img.style.transition = 'opacity 0.9s';" +
                            "  img.style.opacity = '0';" +
                            "  setTimeout(() => {" +
                            "    img.src = $0;" +
                            "    img.style.opacity = '1';" +
                            "  }, 500);" +
                            "}",
                    nextImageUrl
            );
            slideshowImage.setSrc(nextImageUrl);
        }
    }

    public void registerForm() {
        setSizeFull();
        setPadding(false);
        setMargin(false);

        Div mainContent = new Div();
        mainContent.setSizeFull();
        mainContent.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("min-height", "100vh");

        Div cardContainer = new Div();
        cardContainer.getStyle()
                .set("background", "white")
                .set("border-radius", "20px")
                .set("box-shadow", "0 20px 60px rgba(0,0,0,0.3)")
                .set("padding", "0")
                .set("max-width", "1100px")
                .set("width", "95%")
                .set("overflow", "hidden");

        slideshowImage = new Image(imageUrls.get(0), "Property Image");
        slideshowImage.setId("slideshow-image");
        slideshowImage.setWidth("100%");
        slideshowImage.setHeight("100%");
        slideshowImage.getStyle()
                .set("object-fit", "cover")
                .set("position", "absolute")
                .set("inset", "0")
                .set("transition", "opacity 0.5s ease-in-out");

        VerticalLayout formLayout = new VerticalLayout();
        formLayout.setWidth("100%");
        formLayout.setPadding(false);
        formLayout.setSpacing(false);
        formLayout.getStyle().set("padding", "32px");

        Span branding = new Span("RERMS");
        branding.getStyle()
                .set("font-size", "28px")
                .set("font-weight", "bold")
                .set("color", "#28a745")
                .set("text-align", "center")
                .set("display", "block")
                .set("margin-bottom", "4px");

        H1 title = new H1("Create Account");
        title.getStyle()
                .set("color", "#333")
                .set("text-align", "center")
                .set("margin-top", "0")
                .set("margin-bottom", "20px")
                .set("font-size", "24px")
                .set("font-weight", "600");

        TextField fName = new TextField("First Name");
        fName.setWidthFull();
        TextField lName = new TextField("Last Name");
        lName.setWidthFull();

        HorizontalLayout nameRow = new HorizontalLayout(fName, lName);
        nameRow.setWidthFull();
        nameRow.setSpacing(true);

        EmailField email = new EmailField("Email");
        email.setWidthFull();
        email.setPlaceholder("Eg your@email.com");

        TextField phone = new TextField("Phone");
        phone.setWidthFull();

        HorizontalLayout contactRow = new HorizontalLayout(email, phone);
        contactRow.setWidthFull();
        contactRow.setSpacing(true);

        PasswordField password = new PasswordField("Password");
        password.setWidthFull();
        PasswordField confirmPassword = new PasswordField("Confirm Password");
        confirmPassword.setWidthFull();

        HorizontalLayout passwordRow = new HorizontalLayout(password, confirmPassword);
        passwordRow.setWidthFull();
        passwordRow.setSpacing(true);

        ComboBox<Role> roleField = new ComboBox<>("Role");
        roleField.setItems(Role.TENANT, Role.LANDLORD);
        roleField.setValue(Role.TENANT);
        roleField.setWidthFull();

        Button regButton = new Button("Register", VaadinIcon.USER_CHECK.create());
        regButton.setWidthFull();
        regButton.getStyle()
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("color", "white")
                .set("border-radius", "10px")
                .set("padding", "12px")
                .set("font-size", "16px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("border", "none")
                .set("transition", "all 0.3s ease")
                .set("box-shadow", "0 4px 15px rgba(40,167,69,0.4)");

        regButton.addClickListener(event -> {
            if (fName.isEmpty()) {
                fName.focus();
                Notification.show("Please fill First Name", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (lName.isEmpty()) {
                lName.focus();
                Notification.show("Please fill Last Name", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (email.isEmpty()) {
                email.focus();
                Notification.show("Please fill Email Address", 3000, Notification.Position.MIDDLE);
                return;
            }
            String emailVal = email.getValue();
            if (!emailVal.contains("@") || !emailVal.contains(".")) {
                email.focus();
                Notification.show("Please enter a valid email address", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (phone.isEmpty()) {
                phone.focus();
                Notification.show("Please fill Phone Number", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (password.isEmpty()) {
                password.focus();
                Notification.show("Please fill Password", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (confirmPassword.isEmpty()) {
                confirmPassword.focus();
                Notification.show("Please confirm your Password", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (!password.getValue().equals(confirmPassword.getValue())) {
                confirmPassword.focus();
                Notification.show("Passwords do not match!", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (password.getValue().length() < 6) {
                password.focus();
                Notification.show("Password must be at least 6 characters", 3000, Notification.Position.MIDDLE);
                return;
            }

            try {
                User newUser = new User();
                newUser.setFirstName(fName.getValue());
                newUser.setLastName(lName.getValue());
                newUser.setEmail(emailVal);
                newUser.setPhoneNumber(phone.getValue());
                newUser.setPassword(password.getValue());
                newUser.setRole(roleField.getValue() != null ? roleField.getValue() : Role.TENANT);

                userService.registerUser(newUser);

                Notification.show("Registration successful! Redirecting to login...", 3000, Notification.Position.MIDDLE);
                UI.getCurrent().getPage().executeJs("setTimeout(() => window.location.href = '/login', 1000);");
            } catch (RuntimeException ex) {
                Notification.show("Registration failed: " + ex.getMessage(), 4000, Notification.Position.MIDDLE);
            }
        });

        Div orDiv = new Div("Or sign up with");
        orDiv.getStyle().set("text-align", "center").set("color", "#888").set("font-size", "13px").set("margin", "8px 0");

        Button googleButton = new Button("Google", VaadinIcon.EXTERNAL_LINK.create());
        googleButton.setWidthFull();
        googleButton.getStyle()
                .set("background", "white")
                .set("color", "#1a73e8")
                .set("border", "2px solid #1a73e8")
                .set("border-radius", "10px")
                .set("padding", "12px")
                .set("font-size", "15px")
                .set("font-weight", "600")
                .set("cursor", "pointer");
        googleButton.addClickListener(e ->
            Notification.show("Google sign-in is not configured yet.", 3000, Notification.Position.MIDDLE)
        );

        Anchor loginLink = new Anchor("login", "Already have an account? Sign in");
        loginLink.getStyle()
                .set("text-align", "center")
                .set("color", "#1a73e8")
                .set("text-decoration", "underline")
                .set("font-size", "14px");

        formLayout.add(branding, title, nameRow, contactRow, passwordRow, roleField, regButton, orDiv, googleButton, loginLink);
        formLayout.setAlignItems(FlexComponent.Alignment.CENTER);

        Div imageContainer = new Div();
        imageContainer.setWidth("40%");
        imageContainer.getStyle()
                .set("position", "relative")
                .set("overflow", "hidden")
                .set("min-height", "100%")
                .set("display", "flex")
                .set("align-items", "stretch")
                .set("border", "3px solid rgba(255,255,255,0.3)")
                .set("border-radius", "20px 0 0 20px");
        imageContainer.add(slideshowImage);

        Div indicators = new Div();
        indicators.getStyle()
                .set("position", "absolute")
                .set("bottom", "16px")
                .set("left", "0")
                .set("right", "0")
                .set("display", "flex")
                .set("justify-content", "center")
                .set("gap", "8px");

        for (int i = 0; i < imageUrls.size(); i++) {
            Div dot = new Div();
            int index = i;
            dot.getStyle()
                    .set("width", "10px")
                    .set("height", "10px")
                    .set("border-radius", "50%")
                    .set("background", index == currentImageIndex ? "#28a745" : "rgba(255,255,255,0.6)")
                    .set("cursor", "pointer")
                    .set("transition", "all 0.3s ease");
            dot.addClickListener(event -> {
                currentImageIndex = index;
                slideshowImage.setSrc(imageUrls.get(currentImageIndex));
                updateIndicators(indicators);
            });
            indicators.add(dot);
        }

        imageContainer.add(indicators);

        Div formContainer = new Div();
        formContainer.setWidth("60%");
        formContainer.getStyle()
                .set("display", "flex")
                .set("align-items", "center");
        formContainer.add(formLayout);

        HorizontalLayout mainLayout = new HorizontalLayout();
        mainLayout.setWidthFull();
        mainLayout.setSpacing(false);
        mainLayout.setAlignItems(FlexComponent.Alignment.STRETCH);
        mainLayout.add(imageContainer, formContainer);

        cardContainer.add(mainLayout);
        mainContent.add(cardContainer);
        add(mainContent);
    }

    private void updateIndicators(Div indicators) {
        for (int i = 0; i < indicators.getComponentCount(); i++) {
            Div dot = (Div) indicators.getComponentAt(i);
            dot.getStyle().set("background", i == currentImageIndex ? "#28a745" : "rgba(255,255,255,0.6)");
        }
    }
}
