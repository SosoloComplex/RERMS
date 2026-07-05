package com.RERMS.view;

import com.RERMS.model.Role;
import com.RERMS.model.User;
import com.RERMS.util.I18N;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Hr;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.RouterLayout;

public class MainLayout extends AppLayout implements RouterLayout, BeforeEnterObserver {

    private boolean darkMode = false;
    private SideNav nav;

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (!SessionManager.isLoggedIn()) {
            event.forwardTo("/login");
            return;
        }
        User user = SessionManager.getCurrentUser();
        if (user != null && Boolean.TRUE.equals(user.getDisabled())) {
            SessionManager.logout();
            Notification.show("Your account has been disabled. Contact admin.", 4000, Notification.Position.MIDDLE);
            event.forwardTo("/login");
        }
    }

    public MainLayout() {
        createHeader();
        createDrawer();
        injectThemeStyles();
        startNotifPolling();
    }

    private void startNotifPolling() {
        UI.getCurrent().getPage().executeJs(
            "setInterval(function() {" +
            "  var xhr = new XMLHttpRequest();" +
            "  xhr.open('GET', '/api/notifications/unread-count', true);" +
            "  xhr.onload = function() {" +
            "    if (xhr.status === 200) {" +
            "      var count = parseInt(xhr.responseText);" +
            "      var badge = document.getElementById('notif-badge');" +
            "      if (badge) {" +
            "        if (count > 0) {" +
            "          badge.textContent = count > 99 ? '99+' : count;" +
            "          badge.style.display = 'flex';" +
            "        } else {" +
            "          badge.style.display = 'none';" +
            "        }" +
            "      }" +
            "      var navBadge = document.getElementById('nav-notif-badge');" +
            "      if (navBadge) {" +
            "        if (count > 0) {" +
            "          navBadge.textContent = count > 99 ? '99+' : count;" +
            "          navBadge.style.display = 'flex';" +
            "        } else {" +
            "          navBadge.style.display = 'none';" +
            "        }" +
            "      }" +
            "    }" +
            "  };" +
            "  xhr.send();" +
            "}, 10000);"
        );
    }

    private void injectThemeStyles() {
        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.id = 'rerms-theme-styles';" +
            "s.textContent = `" +
            "@import url('https://fonts.googleapis.com/css2?family=Figtree:wght@300;400;500;600;700;800&family=Poppins:wght@300;400;500;600;700;800&display=swap');" +
            ":root {" +
            "  --font-primary: 'Poppins', 'Figtree', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;" +
            "}" +
            "body {" +
            "  font-family: var(--font-primary);" +
            "  -webkit-font-smoothing: antialiased;" +
            "}" +
            "h1, h2, h3, h4, h5, h6 {" +
            "  font-family: var(--font-primary);" +
            "  letter-spacing: -0.02em;" +
            "}" +
            ":root {" +
            "  --primary: #1a73e8;" +
            "  --primary-hover: #1557b0;" +
            "  --success: #28a745;" +
            "  --danger: #dc3545;" +
            "  --warning: #ffc107;" +
            "  --dark-bg: #0f0f1a;" +
            "  --dark-surface: #1a1a2e;" +
            "  --dark-card: #16213e;" +
            "  --transition: all 0.3s ease;" +
            "  --shadow-sm: 0 1px 3px rgba(0,0,0,0.12);" +
            "  --shadow-md: 0 4px 12px rgba(0,0,0,0.15);" +
            "  --shadow-lg: 0 8px 24px rgba(0,0,0,0.18);" +
            "  --radius-sm: 6px;" +
            "  --radius-md: 10px;" +
            "  --radius-lg: 16px;" +
            "}" +

            "*, *::before, *::after {" +
            "  transition: background-color 0.3s ease, color 0.3s ease, border-color 0.3s ease, box-shadow 0.3s ease;" +
            "}" +

            ".modern-card {" +
            "  background: #ffffff;" +
            "  border-radius: var(--radius-md);" +
            "  box-shadow: var(--shadow-sm);" +
            "  padding: 24px;" +
            "  border: 1px solid #e8ecf0;" +
            "  transition: var(--transition);" +
            "}" +
            ".modern-card:hover {" +
            "  box-shadow: var(--shadow-md);" +
            "  transform: translateY(-2px);" +
            "}" +

            ".stat-card {" +
            "  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);" +
            "  border-radius: var(--radius-md);" +
            "  padding: 20px 24px;" +
            "  color: white;" +
            "  box-shadow: var(--shadow-sm);" +
            "  transition: var(--transition);" +
            "  display: flex;" +
            "  flex-direction: column;" +
            "  gap: 4px;" +
            "}" +
            ".stat-card:hover {" +
            "  box-shadow: var(--shadow-lg);" +
            "  transform: translateY(-3px);" +
            "}" +
            ".stat-card .stat-value {" +
            "  font-size: 32px;" +
            "  font-weight: 700;" +
            "  line-height: 1.2;" +
            "}" +
            ".stat-card .stat-label {" +
            "  font-size: 14px;" +
            "  opacity: 0.9;" +
            "}" +

            ".btn-primary {" +
            "  background: var(--primary) !important;" +
            "  color: white !important;" +
            "  border: none !important;" +
            "  border-radius: var(--radius-sm) !important;" +
            "  padding: 10px 24px !important;" +
            "  cursor: pointer !important;" +
            "  font-weight: 500 !important;" +
            "  transition: var(--transition) !important;" +
            "}" +
            ".btn-primary:hover {" +
            "  background: var(--primary-hover) !important;" +
            "  box-shadow: 0 2px 8px rgba(26,115,232,0.4) !important;" +
            "  transform: translateY(-1px);" +
            "}" +

            ".btn-success {" +
            "  background: var(--success) !important;" +
            "  color: white !important;" +
            "  border: none !important;" +
            "  border-radius: var(--radius-sm) !important;" +
            "  padding: 10px 24px !important;" +
            "  cursor: pointer !important;" +
            "  font-weight: 500 !important;" +
            "  transition: var(--transition) !important;" +
            "}" +
            ".btn-success:hover {" +
            "  background: #218838 !important;" +
            "  box-shadow: 0 2px 8px rgba(40,167,69,0.4) !important;" +
            "  transform: translateY(-1px);" +
            "}" +

            ".btn-danger {" +
            "  background: var(--danger) !important;" +
            "  color: white !important;" +
            "  border: none !important;" +
            "  border-radius: var(--radius-sm) !important;" +
            "  padding: 10px 24px !important;" +
            "  cursor: pointer !important;" +
            "  font-weight: 500 !important;" +
            "  transition: var(--transition) !important;" +
            "}" +
            ".btn-danger:hover {" +
            "  background: #c82333 !important;" +
            "  box-shadow: 0 2px 8px rgba(220,53,69,0.4) !important;" +
            "  transform: translateY(-1px);" +
            "}" +

            ".btn-outline {" +
            "  background: transparent !important;" +
            "  color: var(--primary) !important;" +
            "  border: 2px solid var(--primary) !important;" +
            "  border-radius: var(--radius-sm) !important;" +
            "  padding: 8px 22px !important;" +
            "  cursor: pointer !important;" +
            "  font-weight: 600 !important;" +
            "  transition: var(--transition) !important;" +
            "}" +
            ".btn-outline:hover {" +
            "  background: var(--primary) !important;" +
            "  color: white !important;" +
            "  transform: translateY(-1px);" +
            "}" +

            ".badge-success {" +
            "  display: inline-block;" +
            "  padding: 3px 10px;" +
            "  background: #d4edda;" +
            "  color: #155724;" +
            "  border-radius: 12px;" +
            "  font-size: 12px;" +
            "  font-weight: 600;" +
            "}" +
            ".badge-danger {" +
            "  display: inline-block;" +
            "  padding: 3px 10px;" +
            "  background: #f8d7da;" +
            "  color: #721c24;" +
            "  border-radius: 12px;" +
            "  font-size: 12px;" +
            "  font-weight: 600;" +
            "}" +
            ".badge-warning {" +
            "  display: inline-block;" +
            "  padding: 3px 10px;" +
            "  background: #fff3cd;" +
            "  color: #856404;" +
            "  border-radius: 12px;" +
            "  font-size: 12px;" +
            "  font-weight: 600;" +
            "}" +
            ".badge-info {" +
            "  display: inline-block;" +
            "  padding: 3px 10px;" +
            "  background: #d1ecf1;" +
            "  color: #0c5460;" +
            "  border-radius: 12px;" +
            "  font-size: 12px;" +
            "  font-weight: 600;" +
            "}" +

            "vaadin-text-field::part(input-field)," +
            "vaadin-text-area::part(input-field)," +
            "vaadin-email-field::part(input-field)," +
            "vaadin-password-field::part(input-field)," +
            "vaadin-number-field::part(input-field)," +
            "vaadin-date-picker::part(input-field)," +
            "vaadin-combo-box::part(input-field)," +
            "vaadin-select::part(input-field) {" +
            "  border-radius: var(--radius-sm);" +
            "  box-shadow: var(--shadow-sm);" +
            "  transition: var(--transition);" +
            "}" +
            "vaadin-text-field:focus-within::part(input-field)," +
            "vaadin-text-area:focus-within::part(input-field)," +
            "vaadin-email-field:focus-within::part(input-field)," +
            "vaadin-password-field:focus-within::part(input-field)," +
            "vaadin-number-field:focus-within::part(input-field)," +
            "vaadin-date-picker:focus-within::part(input-field)," +
            "vaadin-combo-box:focus-within::part(input-field)," +
            "vaadin-select:focus-within::part(input-field) {" +
            "  box-shadow: 0 0 0 3px rgba(26,115,232,0.2);" +
            "  border-color: var(--primary);" +
            "}" +

            "vaadin-grid::part(row):nth-child(even) {" +
            "  background: #f8f9fa;" +
            "}" +
            "vaadin-grid::part(row):hover {" +
            "  background: #e8f0fe;" +
            "}" +
            "vaadin-grid th {" +
            "  background: linear-gradient(135deg, #007bff 0%, #0056b3 100%) !important;" +
            "  color: white !important;" +
            "  font-weight: bold !important;" +
            "  padding: 12px 8px !important;" +
            "}" +
            "vaadin-grid td {" +
            "  padding: 12px 8px !important;" +
            "}" +
            "vaadin-grid td:last-child vaadin-horizontal-layout {" +
            "  gap: 6px !important;" +
            "}" +

            "[theme='dark'] {" +
            "  --shadow-sm: 0 1px 3px rgba(0,0,0,0.4);" +
            "  --shadow-md: 0 4px 12px rgba(0,0,0,0.5);" +
            "  --shadow-lg: 0 8px 24px rgba(0,0,0,0.6);" +
            "}" +
            "[theme='dark'] body {" +
            "  background: var(--dark-bg) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] .modern-card {" +
            "  background: var(--dark-card) !important;" +
            "  border-color: #2a3a5c !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] .stat-card {" +
            "  background: linear-gradient(135deg, #16213e, #1a1a3e) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-grid {" +
            "  background: var(--dark-surface) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-grid th {" +
            "  background: linear-gradient(135deg, #0056b3 0%, #003d80 100%) !important;" +
            "}" +
            "[theme='dark'] vaadin-grid td {" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-grid::part(row):nth-child(even) {" +
            "  background: #1e2a45 !important;" +
            "}" +
            "[theme='dark'] vaadin-grid::part(row):hover {" +
            "  background: #2a3a5c !important;" +
            "}" +
            "[theme='dark'] vaadin-dialog-overlay {" +
            "  background: var(--dark-surface) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-dialog-overlay [part='header'] {" +
            "  background: var(--dark-card) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-input-container {" +
            "  background: #2a2a4e !important;" +
            "  color: #e0e0e0 !important;" +
            "  border-color: #3a3a5e !important;" +
            "}" +
            "[theme='dark'] vaadin-text-field input," +
            "[theme='dark'] vaadin-text-area textarea," +
            "[theme='dark'] vaadin-email-field input," +
            "[theme='dark'] vaadin-password-field input," +
            "[theme='dark'] vaadin-number-field input," +
            "[theme='dark'] vaadin-date-picker input," +
            "[theme='dark'] vaadin-combo-box input {" +
            "  color: #e0e0e0 !important;" +
            "  background: #2a2a4e !important;" +
            "}" +
            "[theme='dark'] vaadin-select {" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-select vaadin-select-value-button {" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-combo-box-item {" +
            "  background: var(--dark-surface) !important;" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] vaadin-combo-box-item:hover {" +
            "  background: #2a2a4e !important;" +
            "}" +
            "[theme='dark'] label, [theme='dark'] .v-label {" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] h1, [theme='dark'] h2, [theme='dark'] h3, [theme='dark'] h4," +
            "[theme='dark'] h5, [theme='dark'] h6 {" +
            "  color: #e0e0e0 !important;" +
            "}" +
            "[theme='dark'] p, [theme='dark'] span:not([id^='notif']) {" +
            "  color: #e0e0e0;" +
            "}" +
            "[theme='dark'] vaadin-side-nav-item {" +
            "  color: #c0c0c0 !important;" +
            "}" +
            "[theme='dark'] vaadin-side-nav-item:hover {" +
            "  color: #ffffff !important;" +
            "}" +
            "[theme='dark'] vaadin-vertical-layout {" +
            "  background: transparent !important;" +
            "}" +
            "[theme='dark'] .btn-outline {" +
            "  color: #66b0ff !important;" +
            "  border-color: #66b0ff !important;" +
            "}" +
            "[theme='dark'] .btn-outline:hover {" +
            "  background: #66b0ff !important;" +
            "  color: #0f0f1a !important;" +
            "}" +
            "[theme='dark'] .badge-success {" +
            "  background: #1e3a2e !important;" +
            "  color: #5cd48a !important;" +
            "}" +
            "[theme='dark'] .badge-danger {" +
            "  background: #3a1e1e !important;" +
            "  color: #f08080 !important;" +
            "}" +
            "[theme='dark'] .badge-warning {" +
            "  background: #3a3520 !important;" +
            "  color: #ffd700 !important;" +
            "}" +
            "[theme='dark'] .badge-info {" +
            "  background: #1e2a3a !important;" +
            "  color: #7ec8e3 !important;" +
            "}" +

            "@media (max-width: 768px) {" +
            "  .modern-card { padding: 16px; }" +
            "  .stat-card { padding: 16px; margin-bottom: 12px; }" +
            "  .stat-card .stat-value { font-size: 24px; }" +
            "  vaadin-grid th, vaadin-grid td { padding: 8px 4px !important; font-size: 13px; }" +
            "}" +

            "`;" +
            "document.head.appendChild(s);"
        );
    }

    private void createHeader() {
        H1 titleLabel = new H1("RERMS");
        titleLabel.getStyle()
                .set("font-size", "24px")
                .set("margin", "0")
                .set("font-weight", "700")
                .set("background", "linear-gradient(135deg, #1a73e8, #4fc3f7)")
                .set("-webkit-background-clip", "text")
                .set("-webkit-text-fill-color", "transparent")
                .set("background-clip", "text");

        Button modeToggle = new Button(VaadinIcon.ADJUST.create());
        modeToggle.getStyle()
                .set("background", "transparent")
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("font-size", "18px");
        modeToggle.addClickListener(e -> toggleTheme());

        Button notifBtn = new Button(VaadinIcon.BELL.create());
        notifBtn.getStyle()
                .set("background", "transparent")
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("position", "relative")
                .set("font-size", "18px");
        notifBtn.addClickListener(e -> UI.getCurrent().navigate(NotificationListView.class));

        Span headerNotifBadge = new Span("0");
        headerNotifBadge.setId("notif-badge");
        headerNotifBadge.getStyle()
                .set("position", "absolute")
                .set("top", "-4px")
                .set("right", "-4px")
                .set("background", "#dc3545")
                .set("color", "white")
                .set("border-radius", "50%")
                .set("min-width", "20px")
                .set("height", "20px")
                .set("font-size", "11px")
                .set("font-weight", "bold")
                .set("display", "none")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("line-height", "1")
                .set("padding", "0 4px")
                .set("box-shadow", "0 2px 4px rgba(0,0,0,0.2)");
        notifBtn.getElement().appendChild(headerNotifBadge.getElement());

        Button settingsBtn = new Button(VaadinIcon.COG.create());
        settingsBtn.getStyle()
                .set("background", "transparent")
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("font-size", "18px");
        settingsBtn.addClickListener(e -> openSettingsDialog());

        User currentUser = SessionManager.getCurrentUser();
        Span userNameSpan = new Span();
        Span roleBadge = new Span();
        if (currentUser != null) {
            userNameSpan.setText(currentUser.getFirstName() != null ? currentUser.getFirstName() : "");
            userNameSpan.getStyle()
                    .set("font-weight", "600")
                    .set("font-size", "14px")
                    .set("color", "#333");

            roleBadge.setText(currentUser.getRole().name());
            roleBadge.getStyle()
                    .set("font-size", "11px")
                    .set("font-weight", "700")
                    .set("padding", "2px 8px")
                    .set("border-radius", "10px")
                    .set("text-transform", "uppercase")
                    .set("letter-spacing", "0.5px")
                    .set("color", "white");
            switch (currentUser.getRole()) {
                case ADMIN:
                    roleBadge.getStyle().set("background", "#dc3545");
                    break;
                case LANDLORD:
                    roleBadge.getStyle().set("background", "#28a745");
                    break;
                case TENANT:
                    roleBadge.getStyle().set("background", "#1a73e8");
                    break;
            }
        }

        Button logoutBtn = new Button(VaadinIcon.SIGN_OUT.create());
        logoutBtn.getStyle()
                .set("background", "transparent")
                .set("border", "1px solid #ddd")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("color", "#dc3545")
                .set("font-size", "18px");
        logoutBtn.addClickListener(e -> {
            SessionManager.logout();
            UI.getCurrent().navigate("/login");
        });

        HorizontalLayout headerLayout = new HorizontalLayout(
                new DrawerToggle(),
                titleLabel,
                modeToggle,
                notifBtn,
                settingsBtn,
                userNameSpan,
                roleBadge,
                logoutBtn
        );
        headerLayout.setWidthFull();
        headerLayout.expand(titleLabel);
        headerLayout.setAlignItems(FlexComponent.Alignment.CENTER);
        headerLayout.setPadding(true);
        headerLayout.getStyle().set("gap", "8px");

        addToNavbar(headerLayout);
    }

    private void createDrawer() {
        String lang = I18N.getCurrentLang();
        User currentUser = SessionManager.getCurrentUser();

        VerticalLayout drawerContent = new VerticalLayout();
        drawerContent.setSpacing(false);
        drawerContent.setPadding(false);
        drawerContent.setAlignItems(FlexComponent.Alignment.STRETCH);

        VerticalLayout profileSection = new VerticalLayout();
        profileSection.setAlignItems(FlexComponent.Alignment.CENTER);
        profileSection.setPadding(true);
        profileSection.setSpacing(true);
        profileSection.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 100%)")
                .set("padding", "24px 16px");

        Span avatar = new Span();
        if (currentUser != null) {
            String initials = "";
            if (currentUser.getFirstName() != null && !currentUser.getFirstName().isEmpty())
                initials += currentUser.getFirstName().charAt(0);
            if (currentUser.getLastName() != null && !currentUser.getLastName().isEmpty())
                initials += currentUser.getLastName().charAt(0);
            avatar.setText(initials.isEmpty() ? "?" : initials.toUpperCase());
        }
        avatar.getStyle()
                .set("width", "56px")
                .set("height", "56px")
                .set("border-radius", "50%")
                .set("background", "rgba(255,255,255,0.25)")
                .set("color", "white")
                .set("font-size", "22px")
                .set("font-weight", "700")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("border", "2px solid rgba(255,255,255,0.5)");

        Span drawerName = new Span();
        if (currentUser != null) {
            String fullName = "";
            if (currentUser.getFirstName() != null) fullName += currentUser.getFirstName() + " ";
            if (currentUser.getLastName() != null) fullName += currentUser.getLastName();
            drawerName.setText(fullName.trim().isEmpty() ? "User" : fullName.trim());
        }
        drawerName.getStyle()
                .set("color", "white")
                .set("font-weight", "600")
                .set("font-size", "16px")
                .set("text-align", "center");

        Span drawerEmail = new Span();
        if (currentUser != null)
            drawerEmail.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
        drawerEmail.getStyle()
                .set("color", "rgba(255,255,255,0.8)")
                .set("font-size", "12px")
                .set("text-align", "center");

        Span drawerRoleBadge = new Span();
        if (currentUser != null) drawerRoleBadge.setText(currentUser.getRole().name());
        drawerRoleBadge.getStyle()
                .set("font-size", "11px")
                .set("font-weight", "700")
                .set("padding", "3px 12px")
                .set("border-radius", "10px")
                .set("text-transform", "uppercase")
                .set("letter-spacing", "0.5px")
                .set("background", "rgba(255,255,255,0.2)")
                .set("color", "white");

        profileSection.add(avatar, drawerName, drawerEmail, drawerRoleBadge);

        nav = new SideNav();
        nav.setLabel(I18N.get("nav.navigation", lang));

        nav.addItem(new SideNavItem(I18N.get("nav.home", lang), DefaultView.class, VaadinIcon.HOME.create()));

        if (currentUser != null) {
            switch (currentUser.getRole()) {
                case TENANT:
                    nav.addItem(new SideNavItem(I18N.get("nav.properties", lang), PropertiesListView.class, VaadinIcon.BUILDING.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.applications", lang), BookingListView.class, VaadinIcon.CLIPBOARD.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.payments", lang), PaymentListView.class, VaadinIcon.DOLLAR.create()));
                    break;
                case LANDLORD:
                    nav.addItem(new SideNavItem(I18N.get("nav.myproperties", lang), LandlordPropertyListView.class, VaadinIcon.EDIT.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.bookings", lang), LandlordBookingView.class, VaadinIcon.CHART.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.payments", lang), PaymentListView.class, VaadinIcon.DOLLAR.create()));
                    break;
                case ADMIN:
                    nav.addItem(new SideNavItem(I18N.get("nav.admin", lang), AdminDashboardView.class, VaadinIcon.DASHBOARD.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.properties", lang), PropertiesListView.class, VaadinIcon.BUILDING.create()));
                    nav.addItem(new SideNavItem(I18N.get("nav.bookings", lang), BookingListView.class, VaadinIcon.CALENDAR.create()));
                    break;
            }

            SideNavItem notifItem = new SideNavItem(I18N.get("nav.notifications", lang), NotificationListView.class, VaadinIcon.BELL.create());
            Span navNotifBadge = new Span("0");
            navNotifBadge.setId("nav-notif-badge");
            navNotifBadge.getStyle()
                    .set("background", "#ff4444")
                    .set("color", "white")
                    .set("border-radius", "50%")
                    .set("min-width", "20px")
                    .set("height", "20px")
                    .set("font-size", "11px")
                    .set("font-weight", "bold")
                    .set("display", "none")
                    .set("align-items", "center")
                    .set("justify-content", "center")
                    .set("line-height", "1")
                    .set("padding", "0 4px");
            notifItem.setSuffixComponent(navNotifBadge);
            nav.addItem(notifItem);

            nav.addItem(new SideNavItem(I18N.get("nav.profile", lang), ProfileView.class, VaadinIcon.USER.create()));
        }

        Hr divider = new Hr();
        divider.getStyle()
                .set("border", "none")
                .set("border-top", "1px solid #e0e0e0")
                .set("margin", "8px 16px");

        drawerContent.add(profileSection, nav, divider);
        addToDrawer(drawerContent);
    }

    private void toggleTheme() {
        darkMode = !darkMode;
        if (darkMode) {
            UI.getCurrent().getElement().executeJs(
                "document.documentElement.setAttribute('theme', 'dark');" +
                "document.body.style.background = '#0f0f1a';" +
                "document.body.style.color = '#e0e0e0';"
            );
        } else {
            UI.getCurrent().getElement().executeJs(
                "document.documentElement.removeAttribute('theme');" +
                "document.body.style.background = '';" +
                "document.body.style.color = '';"
            );
        }
        Notification.show(darkMode ? I18N.get("dark") : I18N.get("light"));
    }

    private void openSettingsDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(I18N.get("settings"));

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        H3 langTitle = new H3(I18N.get("language"));
        RadioButtonGroup<String> language = new RadioButtonGroup<>();
        language.setItems(I18N.get("lang.english"), I18N.get("lang.swahili"), I18N.get("lang.french"));
        String currentLang = I18N.getCurrentLang();
        language.setValue(
            "en".equals(currentLang) ? I18N.get("lang.english") :
            "sw".equals(currentLang) ? I18N.get("lang.swahili") : I18N.get("lang.french")
        );
        language.addValueChangeListener(e -> {
            String lang;
            if (e.getValue().equals(I18N.get("lang.english"))) lang = "en";
            else if (e.getValue().equals(I18N.get("lang.swahili"))) lang = "sw";
            else lang = "fr";
            I18N.setLanguage(lang);
            UI.getCurrent().getPage().executeJs(
                "localStorage.setItem('app-lang', $0)", lang
            );
            Notification.show(I18N.get("lang.changed") + e.getValue());
            UI.getCurrent().getPage().reload();
        });

        content.add(langTitle, language);

        Button closeBtn = new Button(I18N.get("close"), e -> dialog.close());
        closeBtn.getStyle()
                .set("background", "#6c757d")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px 20px")
                .set("cursor", "pointer");

        dialog.add(content, closeBtn);
        dialog.open();
    }
}
