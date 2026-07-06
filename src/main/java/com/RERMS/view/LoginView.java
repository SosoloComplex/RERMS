package com.RERMS.view;

import com.RERMS.model.User;
import com.RERMS.service.EmailService;
import com.RERMS.service.UserService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

@Route("login")
public class LoginView extends VerticalLayout {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    public LoginView() {
        setSizeFull();
        setPadding(false);
        setMargin(false);

        injectDarkStyles();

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
                .set("padding", "40px")
                .set("max-width", "400px")
                .set("width", "90%");

        VerticalLayout formLayout = new VerticalLayout();
        formLayout.setWidth("100%");
        formLayout.setPadding(true);
        formLayout.setSpacing(true);

        Span branding = new Span("RERMS");
        branding.getStyle()
                .set("font-size", "32px")
                .set("font-weight", "bold")
                .set("color", "#28a745")
                .set("text-align", "center")
                .set("display", "block")
                .set("margin-bottom", "0");

        H1 title = new H1("Welcome Back");
        title.getStyle()
                .set("color", "#333")
                .set("text-align", "center")
                .set("margin-top", "0")
                .set("margin-bottom", "20px")
                .set("font-size", "24px")
                .set("font-weight", "600");

        EmailField emailField = new EmailField("Email");
        emailField.setWidthFull();
        emailField.setPlaceholder("Enter your email");
        emailField.setPrefixComponent(new Icon(VaadinIcon.ENVELOPE));

        PasswordField passwordField = new PasswordField("Password");
        passwordField.setWidthFull();
        passwordField.setPlaceholder("Enter your password");
        passwordField.setPrefixComponent(new Icon(VaadinIcon.LOCK));

        Checkbox rememberMe = new Checkbox("Remember Me");
        rememberMe.getStyle().set("color", "#666");

        Anchor forgotPassword = new Anchor("#", "Forgot Password?");
        forgotPassword.getStyle()
                .set("color", "#dc3545")
                .set("text-decoration", "underline")
                .set("cursor", "pointer")
                .set("font-size", "13px");
        forgotPassword.getElement().addEventListener("click", e -> openForgotPasswordDialog());

        HorizontalLayout rememberForgotRow = new HorizontalLayout(rememberMe, forgotPassword);
        rememberForgotRow.setWidthFull();
        rememberForgotRow.setAlignItems(FlexComponent.Alignment.CENTER);
        rememberForgotRow.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        Button loginBtn = new Button("Login");
        loginBtn.setWidthFull();
        loginBtn.getStyle()
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("color", "white")
                .set("border-radius", "10px")
                .set("padding", "15px")
                .set("font-size", "16px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("border", "none")
                .set("transition", "all 0.3s ease")
                .set("box-shadow", "0 4px 15px rgba(40,167,69,0.4)");

        loginBtn.addClickListener(e -> {
            if (emailField.isEmpty()) {
                emailField.focus();
                Notification.show("Please enter your email", 3000, Notification.Position.MIDDLE);
                return;
            }
            if (passwordField.isEmpty()) {
                passwordField.focus();
                Notification.show("Please enter your password", 3000, Notification.Position.MIDDLE);
                return;
            }

            if (userService.authenticateUser(emailField.getValue(), passwordField.getValue())) {
                User user = userService.findByEmail(emailField.getValue()).orElse(null);
                if (user != null) {
                    if (Boolean.TRUE.equals(user.getDisabled())) {
                        Notification.show("Your account has been disabled. Contact admin.", 4000, Notification.Position.MIDDLE);
                        return;
                    }
                    SessionManager.setCurrentUser(user);
                }
                if (rememberMe.getValue()) {
                    getUI().ifPresent(ui -> ui.getPage().executeJs(
                        "localStorage.setItem('remembered-email', $0)", emailField.getValue()
                    ));
                } else {
                    getUI().ifPresent(ui -> ui.getPage().executeJs(
                        "localStorage.removeItem('remembered-email')"
                    ));
                }
                Notification.show("Login successful!", 3000, Notification.Position.MIDDLE);
                getUI().ifPresent(ui -> ui.navigate("dashboard"));
            } else {
                Notification.show("Invalid email or password", 3000, Notification.Position.MIDDLE);
            }
        });

        Anchor signUpLink = new Anchor("register", "Don't have an account? Register");
        signUpLink.getStyle()
                .set("text-align", "center")
                .set("color", "#1a73e8")
                .set("text-decoration", "underline")
                .set("font-size", "14px");

        formLayout.add(branding, title, emailField, passwordField, loginBtn, rememberForgotRow, signUpLink);
        formLayout.setAlignItems(FlexComponent.Alignment.CENTER);

        cardContainer.add(formLayout);
        mainContent.add(cardContainer);
        add(mainContent);

        getUI().ifPresent(ui -> ui.getPage().executeJs(
            "var remembered = localStorage.getItem('remembered-email');" +
            "if (remembered) {" +
            "  document.querySelector('vaadin-email-field').value = remembered;" +
            "}"
        ));
    }

    private void injectDarkStyles() {
        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.id = 'rerms-login-styles';" +
            "s.textContent = `" +
            "  [theme='dark'] vaadin-dialog-overlay {" +
            "    background: #1a1a2e !important;" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-dialog-overlay [part='header'] {" +
            "    background: #16213e !important;" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-input-container {" +
            "    background: #2a2a4e !important;" +
            "    color: #e0e0e0 !important;" +
            "    border-color: #3a3a5e !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field input," +
            "  [theme='dark'] vaadin-email-field input," +
            "  [theme='dark'] vaadin-password-field input {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field label," +
            "  [theme='dark'] vaadin-email-field label," +
            "  [theme='dark'] vaadin-password-field label {" +
            "    color: #e0e0e0 !important;" +
            "    opacity: 1 !important;" +
            "  }" +
            "  [theme='dark'] vaadin-text-field [part='label']," +
            "  [theme='dark'] vaadin-email-field [part='label']," +
            "  [theme='dark'] vaadin-password-field [part='label'] {" +
            "    color: #e0e0e0 !important;" +
            "  }" +
            "`;" +
            "document.head.appendChild(s);"
        );
    }

    private void openForgotPasswordDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Reset Password");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        H3 instruction = new H3("Enter your email to receive a confirmation code");
        instruction.getStyle().set("color", "#333").set("font-size", "14px").set("font-weight", "normal");

        EmailField resetEmail = new EmailField("Email Address");
        resetEmail.setWidthFull();

        Button sendCodeBtn = new Button("Send Confirmation Code");
        sendCodeBtn.setWidthFull();
        sendCodeBtn.addClassName("btn-primary");

        sendCodeBtn.addClickListener(e -> {
            if (resetEmail.isEmpty()) {
                Notification.show("Please enter your email", 3000, Notification.Position.MIDDLE);
                return;
            }
            String email = resetEmail.getValue();
            String code = String.format("%06d", (int)(Math.random() * 1000000));
            getUI().ifPresent(ui -> ui.getSession().setAttribute("resetCode", code));
            getUI().ifPresent(ui -> ui.getSession().setAttribute("resetEmail", email));

            emailService.sendResetCode(email, code);
            Notification.show("Confirmation code sent to " + email, 5000, Notification.Position.MIDDLE);
            dialog.close();
            openVerifyCodeDialog();
        });

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        cancelBtn.addClassName("btn-outline");

        content.add(instruction, resetEmail, sendCodeBtn, cancelBtn);
        dialog.add(content);
        dialog.open();
    }

    private void openVerifyCodeDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Verify Code");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        TextField codeField = new TextField("Enter Confirmation Code");
        codeField.setWidthFull();

        PasswordField newPassword = new PasswordField("New Password");
        newPassword.setWidthFull();

        Button resetBtn = new Button("Reset Password");
        resetBtn.setWidthFull();
        resetBtn.addClassName("btn-success");

        resetBtn.addClickListener(e -> {
            String storedCode = (String) getUI().map(ui -> ui.getSession().getAttribute("resetCode")).orElse("");
            String storedEmail = (String) getUI().map(ui -> ui.getSession().getAttribute("resetEmail")).orElse("");

            if (codeField.getValue().equals(storedCode)) {
                User user = userService.findByEmail(storedEmail).orElse(null);
                if (user != null) {
                    user.setPassword(newPassword.getValue());
                    userService.updateUser(user);
                    Notification.show("Password reset successfully!", 3000, Notification.Position.MIDDLE);
                    dialog.close();
                } else {
                    Notification.show("User not found", 3000, Notification.Position.MIDDLE);
                }
            } else {
                Notification.show("Invalid confirmation code", 3000, Notification.Position.MIDDLE);
            }
        });

        content.add(codeField, newPassword, resetBtn);
        dialog.add(content);
        dialog.open();
    }
}
