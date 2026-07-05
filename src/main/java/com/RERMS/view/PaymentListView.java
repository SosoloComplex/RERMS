package com.RERMS.view;

import com.RERMS.model.Payment;
import com.RERMS.model.TransactionStatus;
import com.RERMS.service.PaymentService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Route(value = "payments", layout = MainLayout.class)
public class PaymentListView extends VerticalLayout {

    @Autowired
    private PaymentService paymentService;

    private Grid<Payment> grid;
    private Div statsRow;
    private ComboBox<String> statusFilter;

    public PaymentListView() {
        setWidthFull();
        setPadding(true);
        setSpacing(true);
        addClassName("modern-card");

        H2 title = new H2("Payment History");
        title.addClassName("section-title");

        List<Payment> payments = loadPayments();

        if (payments == null || payments.isEmpty()) {
            add(title, createEmptyState());
        } else {
            statsRow = createStatsRow(payments);
            statusFilter = createStatusFilter();
            grid = createGrid(payments);

            Div filterRow = new Div(statusFilter);
            filterRow.getStyle().set("margin-bottom", "16px");

            add(title, statsRow, filterRow, grid);
        }
    }

    private Div createEmptyState() {
        Div emptyState = new Div();
        emptyState.getStyle()
                .set("text-align", "center")
                .set("padding", "60px 20px")
                .set("color", "#888");

        Span icon = new Span(VaadinIcon.MONEY.create());
        icon.getStyle().set("font-size", "48px").set("opacity", "0.4");
        Span message = new Span("No payments yet");
        message.getStyle().set("display", "block").set("font-size", "18px").set("margin-top", "12px").set("font-weight", "600");
        Span subMessage = new Span("Your payment history will appear here once you make a booking.");
        subMessage.getStyle().set("display", "block").set("font-size", "14px").set("margin-top", "6px").set("color", "#aaa");

        emptyState.add(icon, message, subMessage);
        return emptyState;
    }

    private Div createStatsRow(List<Payment> payments) {
        long total = payments.size();
        double totalAmount = payments.stream().mapToDouble(Payment::getAmount).sum();
        long pending = payments.stream().filter(p -> p.getStatus() == TransactionStatus.PENDING).count();
        long completed = payments.stream().filter(p -> p.getStatus() == TransactionStatus.COMPLETED).count();

        Div row = new Div();
        row.getStyle().set("display", "flex").set("gap", "16px").set("flex-wrap", "wrap").set("margin-bottom", "20px");

        row.add(createStatCard("Total Payments", String.valueOf(total), "#667eea"),
                createStatCard("Total Amount", String.format("%.2f", totalAmount), "#1a73e8"),
                createStatCard("Pending", String.valueOf(pending), "#ffc107"),
                createStatCard("Completed", String.valueOf(completed), "#28a745"));
        return row;
    }

    private Div createStatCard(String label, String value, String color) {
        Div card = new Div();
        card.addClassName("stat-card");
        card.getStyle().set("background", "linear-gradient(135deg, " + color + " 0%, " + color + "dd 100%)");
        Span valSpan = new Span(value);
        valSpan.addClassName("stat-value");
        Span labelSpan = new Span(label);
        labelSpan.addClassName("stat-label");
        card.add(valSpan, labelSpan);
        return card;
    }

    private ComboBox<String> createStatusFilter() {
        ComboBox<String> filter = new ComboBox<>("Filter by Status");
        filter.setItems(java.util.stream.Stream.concat(java.util.stream.Stream.of("All"), java.util.Arrays.stream(TransactionStatus.values()).map(Enum::name)).toList());
        filter.setValue("All");
        filter.setWidth("250px");
        filter.addValueChangeListener(e -> refreshGrid());
        return filter;
    }

    private Grid<Payment> createGrid(List<Payment> payments) {
        Grid<Payment> g = new Grid<>(Payment.class);
        g.setWidthFull();
        g.addClassName("striped-grid");
        g.removeAllColumns();

        g.addColumn(Payment::getAmount).setHeader("Amount").setSortable(true);
        g.addColumn(Payment::getCurrency).setHeader("Currency").setSortable(true);
        g.addColumn(Payment::getPaymentMethod).setHeader("Method").setSortable(true);

        g.addComponentColumn(p -> {
            if ("PHONE".equals(p.getPaymentMethod())) {
                return new Span(p.getPhoneNumber());
            }
            return new Span((p.getBankName() != null ? p.getBankName() : "") + " – " +
                    (p.getBankAccountNumber() != null ? p.getBankAccountNumber() : ""));
        }).setHeader("Payment Details");

        g.addColumn(Payment::getDueDate).setHeader("Due Date").setSortable(true);

        g.addComponentColumn(p -> {
            Span badge = new Span(p.getStatus().name());
            badge.getStyle().set("font-size", "12px").set("font-weight", "600")
                    .set("padding", "4px 12px").set("border-radius", "12px");
            switch (p.getStatus()) {
                case COMPLETED -> badge.getStyle().set("background", "#d4edda").set("color", "#155724");
                case PENDING -> badge.getStyle().set("background", "#fff3cd").set("color", "#856404");
                case FAILED -> badge.getStyle().set("background", "#f8d7da").set("color", "#721c24");
            }
            return badge;
        }).setHeader("Status").setSortable(true);

        g.addComponentColumn(this::createActions).setHeader("Actions").setWidth("120px");

        g.setItems(payments);
        return g;
    }

    private HorizontalLayout createActions(Payment payment) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        Button viewBtn = new Button("View Details", VaadinIcon.EYE.create());
        viewBtn.addClassName("btn-outline");
        viewBtn.getStyle().set("padding", "6px 14px").set("font-size", "12px");
        viewBtn.addClickListener(e -> openPaymentDetailDialog(payment));

        actions.add(viewBtn);
        return actions;
    }

    private void openPaymentDetailDialog(Payment payment) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Payment Details");
        dialog.setWidth("500px");

        VerticalLayout content = new VerticalLayout();
        content.setSpacing(true);

        content.add(createDetailRow("Amount", payment.getAmount() + " " + payment.getCurrency()));
        content.add(createDetailRow("Method", payment.getPaymentMethod()));

        if ("PHONE".equals(payment.getPaymentMethod())) {
            content.add(createDetailRow("Phone Number", payment.getPhoneNumber()));
        } else {
            content.add(createDetailRow("Bank Name", payment.getBankName()));
            content.add(createDetailRow("Account Number", payment.getBankAccountNumber()));
        }

        content.add(createDetailRow("Due Date", String.valueOf(payment.getDueDate())));
        content.add(createDetailRow("Status", payment.getStatus().name()));
        content.add(createDetailRow("Created", String.valueOf(payment.getCreatedAt())));

        if (payment.getTransactionReference() != null) {
            content.add(createDetailRow("Transaction Ref", payment.getTransactionReference()));
        }

        HorizontalLayout buttons = new HorizontalLayout();
        buttons.setWidthFull();
        buttons.setJustifyContentMode(FlexComponent.JustifyContentMode.END);

        Button closeBtn = new Button("Close", e -> dialog.close());
        closeBtn.addClassName("btn-outline");
        closeBtn.getStyle().set("padding", "8px 20px");

        buttons.add(closeBtn);
        content.add(buttons);
        dialog.add(content);
        dialog.open();
    }

    private Div createDetailRow(String label, String value) {
        Div row = new Div();
        row.getStyle().set("display", "flex").set("gap", "8px").set("padding", "4px 0");
        Span labelSpan = new Span(label + ":");
        labelSpan.getStyle().set("font-weight", "600").set("color", "#555").set("min-width", "130px");
        Span valueSpan = new Span(value != null ? value : "—");
        valueSpan.getStyle().set("color", "#333");
        row.add(labelSpan, valueSpan);
        return row;
    }

    private void refreshGrid() {
        List<Payment> all = loadPayments();
        String filter = statusFilter.getValue();
        if (!"All".equals(filter)) {
            TransactionStatus status = TransactionStatus.valueOf(filter);
            all = all.stream().filter(p -> p.getStatus() == status).collect(Collectors.toList());
        }
        grid.setItems(all);
        updateStats(all);
    }

    private void updateStats(List<Payment> payments) {
        long total = payments.size();
        double totalAmount = payments.stream().mapToDouble(Payment::getAmount).sum();
        long pending = payments.stream().filter(p -> p.getStatus() == TransactionStatus.PENDING).count();
        long completed = payments.stream().filter(p -> p.getStatus() == TransactionStatus.COMPLETED).count();
        statsRow.removeAll();
        statsRow.add(createStatCard("Total Payments", String.valueOf(total), "#667eea"),
                createStatCard("Total Amount", String.format("%.2f", totalAmount), "#1a73e8"),
                createStatCard("Pending", String.valueOf(pending), "#ffc107"),
                createStatCard("Completed", String.valueOf(completed), "#28a745"));
    }

    private List<Payment> loadPayments() {
        try {
            var user = SessionManager.getCurrentUser();
            if (user != null) {
                return paymentService.findByUser(user);
            }
            return paymentService.getAllPayments();
        } catch (Exception e) {
            return List.of();
        }
    }
}
