package com.RERMS.view;

import com.RERMS.model.User;
import com.RERMS.service.UserService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import static com.RERMS.util.FileUploadUtil.saveFile;

@Route(value = "profile", layout = MainLayout.class)
public class ProfileView extends VerticalLayout {

    @Autowired
    private UserService userService;

    private Image profileImage;
    private TextField firstNameField;
    private TextField lastNameField;
    private EmailField emailField;
    private TextField phoneField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;

    public ProfileView() {
        setWidthFull();
        setPadding(false);
        setSpacing(false);

        injectDarkModeStyles();

        User currentUser = SessionManager.getCurrentUser();

        Div wrapper = new Div();
        wrapper.setWidthFull();
        wrapper.getStyle()
                .set("max-width", "720px")
                .set("margin", "0 auto")
                .set("padding", "30px 20px");

        H2 pageTitle = new H2("My Profile");
        pageTitle.addClassName("section-title");
        pageTitle.getStyle().set("margin-bottom", "24px");

        Div headerCard = createProfileHeader(currentUser);
        Div personalInfoCard = createPersonalInfoCard(currentUser);
        Div securityCard = createSecurityCard();
        Div buttonBar = createButtonBar(currentUser);

        wrapper.add(pageTitle, headerCard, personalInfoCard, securityCard, buttonBar);
        add(wrapper);
    }

    private Div createProfileHeader(User currentUser) {
        Div card = new Div();
        card.addClassName("modern-card");
        card.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "24px")
                .set("margin-bottom", "20px");

        profileImage = new Image("/house.jpg", "Profile Picture");
        profileImage.setWidth("120px");
        profileImage.setHeight("120px");
        profileImage.getStyle()
                .set("border-radius", "50%")
                .set("object-fit", "cover")
                .set("border", "4px solid var(--primary, #007bff)")
                .set("flex-shrink", "0");

        if (currentUser != null && currentUser.getProfilePicture() != null) {
            profileImage.setSrc(currentUser.getProfilePicture());
        }

        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/gif", "image/webp");
        upload.setMaxFileSize(5 * 1024 * 1024);
        upload.setUploadButton(new Button("Upload Photo"));
        upload.getUploadButton().addClassName("btn-primary");
        upload.getUploadButton().getStyle().set("padding", "8px 20px").set("font-size", "13px");
        upload.addSucceededListener(e -> {
            try {
                String imageUrl = saveFile(buffer.getInputStream(), e.getFileName());
                profileImage.setSrc(imageUrl);
                if (currentUser != null) {
                    currentUser.setProfilePicture(imageUrl);
                    userService.updateUser(currentUser);
                }
                Notification.show("Profile picture updated!", 3000, Notification.Position.MIDDLE);
            } catch (Exception ex) {
                Notification.show("Failed to upload: " + ex.getMessage(), 3000, Notification.Position.MIDDLE);
            }
        });
        upload.addFailedListener(e ->
            Notification.show("Upload failed: " + e.getReason().getMessage(), 3000, Notification.Position.MIDDLE)
        );

        Div avatarCol = new Div();
        avatarCol.getStyle()
                .set("display", "flex")
                .set("flex-direction", "column")
                .set("align-items", "center")
                .set("gap", "10px");
        avatarCol.add(profileImage, new Div(upload));

        Div infoCol = new Div();
        infoCol.getStyle().set("flex", "1");

        Span displayName = new Span();
        if (currentUser != null) {
            displayName.setText(currentUser.getFirstName() + " " + currentUser.getLastName());
        }
        displayName.getStyle()
                .set("font-size", "22px")
                .set("font-weight", "700")
                .set("color", "#333")
                .set("display", "block");

        Span roleBadge = new Span();
        if (currentUser != null) {
            roleBadge.setText(currentUser.getRole().name());
        }
        roleBadge.addClassName("badge-info");
        roleBadge.getStyle()
                .set("display", "inline-block")
                .set("margin-top", "6px");

        Span emailDisplay = new Span();
        if (currentUser != null) {
            emailDisplay.setText(currentUser.getEmail());
        }
        emailDisplay.getStyle()
                .set("font-size", "14px")
                .set("color", "#888")
                .set("display", "block")
                .set("margin-top", "8px");

        infoCol.add(displayName, roleBadge, emailDisplay);
        card.add(avatarCol, infoCol);
        return card;
    }

    private Div createPersonalInfoCard(User currentUser) {
        Div card = new Div();
        card.addClassName("modern-card");
        card.getStyle().set("margin-bottom", "20px");

        H3 sectionTitle = new H3("Personal Information");
        sectionTitle.getStyle()
                .set("font-size", "18px")
                .set("font-weight", "600")
                .set("margin", "0 0 20px 0");

        Div twoColRow = new Div();
        twoColRow.getStyle()
                .set("display", "flex")
                .set("gap", "16px");

        firstNameField = new TextField("First Name");
        firstNameField.setWidthFull();
        firstNameField.setRequiredIndicatorVisible(true);
        if (currentUser != null) firstNameField.setValue(currentUser.getFirstName());

        lastNameField = new TextField("Last Name");
        lastNameField.setWidthFull();
        lastNameField.setRequiredIndicatorVisible(true);
        if (currentUser != null) lastNameField.setValue(currentUser.getLastName());

        Div firstNameCol = new Div();
        firstNameCol.getStyle().set("flex", "1");
        firstNameCol.add(firstNameField);

        Div lastNameCol = new Div();
        lastNameCol.getStyle().set("flex", "1");
        lastNameCol.add(lastNameField);

        twoColRow.add(firstNameCol, lastNameCol);

        emailField = new EmailField("Email");
        emailField.setWidthFull();
        emailField.setRequiredIndicatorVisible(true);
        if (currentUser != null) emailField.setValue(currentUser.getEmail());

        phoneField = new TextField("Phone Number");
        phoneField.setWidthFull();
        phoneField.setRequiredIndicatorVisible(true);
        if (currentUser != null) phoneField.setValue(currentUser.getPhoneNumber());

        card.add(sectionTitle, twoColRow, emailField, phoneField);
        return card;
    }

    private Div createSecurityCard() {
        Div card = new Div();
        card.addClassName("modern-card");
        card.getStyle().set("margin-bottom", "20px");

        H3 sectionTitle = new H3("Change Password");
        sectionTitle.getStyle()
                .set("font-size", "18px")
                .set("font-weight", "600")
                .set("margin", "0 0 20px 0");

        Div twoColRow = new Div();
        twoColRow.getStyle()
                .set("display", "flex")
                .set("gap", "16px");

        passwordField = new PasswordField("New Password");
        passwordField.setWidthFull();

        confirmPasswordField = new PasswordField("Confirm Password");
        confirmPasswordField.setWidthFull();

        Span hint = new Span("Leave blank to keep current password");
        hint.getStyle()
                .set("font-size", "13px")
                .set("color", "#999")
                .set("display", "block")
                .set("margin-top", "8px");

        Div passwordCol = new Div();
        passwordCol.getStyle().set("flex", "1");
        passwordCol.add(passwordField);

        Div confirmCol = new Div();
        confirmCol.getStyle().set("flex", "1");
        confirmCol.add(confirmPasswordField);

        twoColRow.add(passwordCol, confirmCol);
        card.add(sectionTitle, twoColRow, hint);
        return card;
    }

    private Div createButtonBar(User currentUser) {
        Div bar = new Div();
        bar.addClassName("modern-card");
        bar.getStyle()
                .set("display", "flex")
                .set("justify-content", "flex-end")
                .set("align-items", "center")
                .set("gap", "12px");

        Button cancelBtn = new Button("Cancel");
        cancelBtn.addClassName("btn-outline");
        cancelBtn.getStyle().set("padding", "10px 24px");

        Button saveBtn = new Button("Save Changes", e -> {
            if (firstNameField.isEmpty() || lastNameField.isEmpty() || emailField.isEmpty() || phoneField.isEmpty()) {
                Notification.show("Please fill all required fields", 3000, Notification.Position.MIDDLE);
                return;
            }

            if (!passwordField.isEmpty() && !passwordField.getValue().equals(confirmPasswordField.getValue())) {
                Notification.show("Passwords do not match", 3000, Notification.Position.MIDDLE);
                return;
            }

            if (currentUser != null) {
                currentUser.setFirstName(firstNameField.getValue());
                currentUser.setLastName(lastNameField.getValue());
                currentUser.setEmail(emailField.getValue());
                currentUser.setPhoneNumber(phoneField.getValue());

                if (!passwordField.isEmpty()) {
                    currentUser.setPassword(passwordField.getValue());
                }

                userService.updateUser(currentUser);
                Notification.show("Profile updated successfully!", 3000, Notification.Position.MIDDLE);
                UI.getCurrent().getPage().reload();
            }
        });
        saveBtn.addClassName("btn-success");
        saveBtn.getStyle().set("padding", "10px 28px");

        bar.add(cancelBtn, saveBtn);
        return bar;
    }

    private void injectDarkModeStyles() {
        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.id = 'rerms-profile-styles';" +
            "s.textContent = `" +
            "  [theme='dark'] .badge-info {" +
            "    background: #1e2a3a !important;" +
            "    color: #7ec8e3 !important;" +
            "  }" +
            "  [theme='dark'] .modern-card {" +
            "    background: var(--dark-card) !important;" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] .modern-card span {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] .modern-card .section-title {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "`;" +
            "document.head.appendChild(s);"
        );
    }
}
