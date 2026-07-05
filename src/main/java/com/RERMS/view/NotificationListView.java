package com.RERMS.view;

import com.RERMS.model.Notification;
import com.RERMS.model.NotificationStatus;
import com.RERMS.service.NotificationService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Route(value = "notifications", layout = MainLayout.class)
public class NotificationListView extends VerticalLayout {

    @Autowired
    private NotificationService notificationService;

    private Grid<Notification> grid;

    public NotificationListView() {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("modern-card");

        H2 title = new H2("Notifications");
        title.addClassName("section-title");

        List<Notification> notifications = loadNotifications();

        if (notifications == null || notifications.isEmpty()) {
            add(title, createEmptyState());
        } else {
            Button markAllReadBtn = new Button("Mark All as Read", VaadinIcon.CHECK_CIRCLE.create());
            markAllReadBtn.addClassName("btn-primary");
            markAllReadBtn.getStyle().set("padding", "8px 20px");
            markAllReadBtn.addClickListener(e -> {
                var user = SessionManager.getCurrentUser();
                if (user != null) {
                    notificationService.markAllAsRead(user);
                    com.vaadin.flow.component.notification.Notification.show("All notifications marked as read",
                            3000, com.vaadin.flow.component.notification.Notification.Position.MIDDLE);
                    refreshGrid();
                }
            });

            HorizontalLayout headerRow = new HorizontalLayout(title, markAllReadBtn);
            headerRow.setWidthFull();
            headerRow.setAlignItems(Alignment.CENTER);
            headerRow.getStyle().set("margin-bottom", "16px");

            grid = createGrid(notifications);
            add(headerRow, grid);

            injectUnreadRowStyles();
        }
    }

    private Div createEmptyState() {
        Div emptyState = new Div();
        emptyState.getStyle()
                .set("text-align", "center")
                .set("padding", "60px 20px")
                .set("color", "#888");

        Span icon = new Span(VaadinIcon.BELL_O.create());
        icon.getStyle().set("font-size", "48px").set("opacity", "0.4");
        Span message = new Span("No notifications yet");
        message.getStyle().set("display", "block").set("font-size", "18px").set("margin-top", "12px").set("font-weight", "600");
        Span subMessage = new Span("You will see notifications here when there are updates.");
        subMessage.getStyle().set("display", "block").set("font-size", "14px").set("margin-top", "6px").set("color", "#aaa");

        emptyState.add(icon, message, subMessage);
        return emptyState;
    }

    private Grid<Notification> createGrid(List<Notification> notifications) {
        Grid<Notification> g = new Grid<>(Notification.class);
        g.setWidthFull();
        g.addClassName("striped-grid");
        g.removeAllColumns();

        g.addColumn(Notification::getTitle).setHeader("Title").setSortable(true);
        g.addColumn(Notification::getMessage).setHeader("Message");
        g.addColumn(Notification::getCreatedAt).setHeader("Date").setSortable(true);

        g.addComponentColumn(n -> {
            Span badge = new Span(n.getStatus().name());
            badge.getStyle().set("font-size", "12px").set("font-weight", "600")
                    .set("padding", "4px 12px").set("border-radius", "12px");
            if (n.getStatus() == NotificationStatus.UNREAD) {
                badge.getStyle().set("background", "#fff3cd").set("color", "#856404");
            } else {
                badge.getStyle().set("background", "#d4edda").set("color", "#155724");
            }
            return badge;
        }).setHeader("Status").setSortable(true);

        g.addComponentColumn(this::createActions).setHeader("Actions").setWidth("120px");

        g.setItems(notifications);

        g.setPartNameGenerator(notification -> {
            if (notification.getStatus() == NotificationStatus.UNREAD) {
                return "unread-row";
            }
            return null;
        });

        return g;
    }

    private HorizontalLayout createActions(Notification notification) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        if (notification.getStatus() == NotificationStatus.UNREAD) {
            Button markBtn = new Button(VaadinIcon.CHECK.create());
            markBtn.addClassName("btn-success");
            markBtn.getStyle().set("padding", "6px 10px").set("font-size", "12px").set("min-width", "0");
            markBtn.getElement().setAttribute("title", "Mark as Read");
            markBtn.addClickListener(e -> {
                notificationService.markAsRead(notification.getId());
                refreshGrid();
            });
            actions.add(markBtn);
        } else {
            Span readIndicator = new Span(VaadinIcon.CHECK_CIRCLE.create());
            readIndicator.getStyle().set("color", "#28a745").set("opacity", "0.5").set("font-size", "18px");
            readIndicator.getElement().setAttribute("title", "Already read");
            actions.add(readIndicator);
        }

        return actions;
    }

    private void refreshGrid() {
        grid.setItems(loadNotifications());
    }

    private void injectUnreadRowStyles() {
        getUI().ifPresent(ui -> ui.getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.textContent = `" +
            "  .striped-grid vaadin-grid::part(unread-row) { background-color: #e8f4fd !important; }" +
            "  [theme='dark'] .striped-grid vaadin-grid::part(unread-row) { background-color: #1a2a4e !important; }" +
            "`; document.head.appendChild(s);"
        ));
    }

    private List<Notification> loadNotifications() {
        try {
            var user = SessionManager.getCurrentUser();
            if (user != null) {
                return notificationService.findByUser(user);
            }
            return notificationService.getAllNotifications();
        } catch (Exception e) {
            return List.of();
        }
    }
}
