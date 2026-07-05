package com.RERMS.view;

import com.RERMS.model.Location;
import com.RERMS.model.Property;
import com.RERMS.model.Type;
import com.RERMS.repository.LocationRepository;
import com.RERMS.service.PropertyService;
import com.RERMS.util.SessionManager;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

import java.util.Arrays;
import java.util.List;

@Route("/")
public class HomeView extends VerticalLayout {

    private final PropertyService propertyService;
    private final LocationRepository locationRepository;
    private ComboBox<Type> typeFilter;
    private ComboBox<String> regionFilter;
    private ComboBox<String> districtFilter;
    private NumberField minPrice;
    private NumberField maxPrice;
    private Div propertiesContainer;
    private List<Property> allProperties;
    private boolean darkMode = false;

    private int currentImageIndex = 0;
    private List<String> imageUrls;
    private Image slideshowImage;
    private Image slideshowImage2;
    private UI currentUI;

    public HomeView(PropertyService propertyService, LocationRepository locationRepository) {
        this.propertyService = propertyService;
        this.locationRepository = locationRepository;
        setWidthFull();
        setPadding(false);
        setMargin(false);
        setSpacing(false);

        add(createHeaderBar());
        add(createHeroSection());
        add(createHowToUseSection());
        add(createAboutSection());
        add(createPropertiesSection());
        add(createContactSection());
        add(createFooter());

        injectLandingStyles();
        initializeImageUrls();
        setupSlideshow();
    }

    private void initializeImageUrls() {
        imageUrls = Arrays.asList("/house.jpg", "/house2.jpg", "/house3.jpg", "/house4.jpg", "/house5.jpg");
    }

    private void setupSlideshow() {
        currentUI = UI.getCurrent();
        UI.getCurrent().setPollInterval(5000);
        UI.getCurrent().addPollListener(event -> changeImage());
    }

    private void changeImage() {
        if (slideshowImage != null) {
            currentImageIndex = (currentImageIndex + 1) % imageUrls.size();
            String nextImageUrl = imageUrls.get(currentImageIndex);
            currentUI.getPage().executeJs(
                "const img = document.getElementById('hero-slideshow');" +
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

    private Span createNavLink(String text, String sectionId) {
        Span link = new Span(text);
        link.getStyle()
                .set("color", "#555")
                .set("text-decoration", "none")
                .set("font-size", "14px")
                .set("font-weight", "500")
                .set("cursor", "pointer")
                .set("padding", "8px 12px")
                .set("border-radius", "6px")
                .set("transition", "all 0.3s ease");
        link.getElement().addEventListener("click", e ->
            UI.getCurrent().getPage().executeJs(
                "document.getElementById('" + sectionId + "').scrollIntoView({behavior: 'smooth', block: 'start'});"
            )
        );
        link.getElement().addEventListener("mouseenter", e ->
            link.getStyle().set("background", "rgba(40,167,69,0.1)").set("color", "#28a745")
        );
        link.getElement().addEventListener("mouseleave", e ->
            link.getStyle().set("background", "transparent").set("color", "#555")
        );
        return link;
    }

    private Div createHeaderBar() {
        Div header = new Div();
        header.setId("home-header");
        header.setWidthFull();
        header.getStyle()
                .set("background", "rgba(255,255,255,0.95)")
                .set("backdrop-filter", "blur(10px)")
                .set("box-shadow", "0 2px 20px rgba(0,0,0,0.08)")
                .set("padding", "0 20px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("position", "sticky")
                .set("top", "0")
                .set("z-index", "1000")
                .set("height", "64px")
                .set("border-bottom", "1px solid rgba(0,0,0,0.05)");

        Div brand = createLogo();

        HorizontalLayout navLinks = new HorizontalLayout();
        navLinks.setSpacing(true);
        navLinks.setAlignItems(FlexComponent.Alignment.CENTER);
        navLinks.getStyle().set("gap", "4px");
        navLinks.add(createNavLink("How to Use", "how-to-use-section"));
        navLinks.add(createNavLink("Properties", "properties-section"));
        navLinks.add(createNavLink("About", "about-section"));
        navLinks.add(createNavLink("Contact", "contact-section"));

        HorizontalLayout rightSection = new HorizontalLayout();
        rightSection.setSpacing(true);
        rightSection.setAlignItems(FlexComponent.Alignment.CENTER);

        Button modeToggle = new Button(VaadinIcon.ADJUST.create());
        modeToggle.getElement().setAttribute("title", "Toggle dark mode");
        modeToggle.getStyle()
                .set("background", "transparent")
                .set("border", "1px solid #e0e0e0")
                .set("border-radius", "8px")
                .set("padding", "8px")
                .set("cursor", "pointer")
                .set("font-size", "18px")
                .set("color", "#555")
                .set("transition", "all 0.3s ease")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("width", "38px")
                .set("height", "38px");
        modeToggle.addClickListener(e -> toggleTheme());

        RouterLink loginLink = new RouterLink("Login", LoginView.class);
        loginLink.getStyle()
                .set("color", "#007bff")
                .set("text-decoration", "none")
                .set("font-weight", "600")
                .set("font-size", "14px")
                .set("padding", "8px 16px")
                .set("transition", "color 0.3s");

        Button getStartedBtn = new Button("Get Started");
        getStartedBtn.getStyle()
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px 24px")
                .set("cursor", "pointer")
                .set("font-weight", "bold")
                .set("font-size", "14px")
                .set("transition", "all 0.3s ease")
                .set("box-shadow", "0 4px 15px rgba(40,167,69,0.3)");
        getStartedBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("register")));

        rightSection.add(modeToggle, loginLink, getStartedBtn);

        Div headerInner = new Div();
        headerInner.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "space-between")
                .set("max-width", "1400px")
                .set("width", "100%")
                .set("margin", "0 auto");
        headerInner.add(brand, navLinks, rightSection);
        header.add(headerInner);
        return header;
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
    }

    private void injectLandingStyles() {
        UI.getCurrent().getPage().executeJs(
            "const s = document.createElement('style');" +
            "s.id = 'rerms-landing-styles';" +
            "s.textContent = `" +
"  @import url('https://fonts.googleapis.com/css2?family=Figtree:wght@300;400;500;600;700;800&family=Poppins:wght@300;400;500;600;700;800&display=swap');" +
            "  html { scroll-behavior: smooth; }" +
            "  body { font-family: 'Poppins', 'Figtree', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; }" +
            "  h1, h2, h3, h4, h5, h6 { font-family: 'Poppins', 'Figtree', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; letter-spacing: -0.02em; }" +
            "  p, div, span { font-family: 'Poppins', 'Figtree', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; -webkit-font-smoothing: antialiased; }" +
            "  @keyframes fadeIn {" +
            "    from { opacity: 0; transform: translateY(30px); }" +
            "    to { opacity: 1; transform: translateY(0); }" +
            "  }" +
            "  @keyframes slideInLeft {" +
            "    from { opacity: 0; transform: translateX(-60px); }" +
            "    to { opacity: 1; transform: translateX(0); }" +
            "  }" +
            "  @keyframes slideInRight {" +
            "    from { opacity: 0; transform: translateX(60px); }" +
            "    to { opacity: 1; transform: translateX(0); }" +
            "  }" +
            "  @keyframes pulse {" +
            "    0% { transform: scale(1); }" +
            "    50% { transform: scale(1.05); }" +
            "    100% { transform: scale(1); }" +
            "  }" +
            "  @keyframes float {" +
            "    0% { transform: translateY(0px); }" +
            "    50% { transform: translateY(-10px); }" +
            "    100% { transform: translateY(0px); }" +
            "  }" +
            "  @keyframes textGlow {" +
            "    0% { filter: drop-shadow(0 4px 20px rgba(0,0,0,0.3)); }" +
            "    50% { filter: drop-shadow(0 4px 40px rgba(40,167,69,0.4)) drop-shadow(0 0 60px rgba(102,126,234,0.2)); }" +
            "    100% { filter: drop-shadow(0 4px 20px rgba(0,0,0,0.3)); }" +
            "  }" +
            "  @keyframes shimmer {" +
            "    0% { background-position: -200% center; }" +
            "    100% { background-position: 200% center; }" +
            "  }" +
            "  .hero-title { animation: fadeIn 1s ease forwards, textGlow 4s ease-in-out infinite 1s; background-size: 200% auto; }" +
            "  .hero-subtitle { animation: fadeIn 1s ease forwards; text-shadow: 0 0 30px rgba(0,0,0,0.5), 0 4px 20px rgba(0,0,0,0.3), 0 0 60px rgba(255,255,255,0.15); }" +
            "  .hero-desc { animation: slideInLeft 0.8s ease forwards 0.4s; opacity: 0; }" +
            "  .animate-fade-in { animation: fadeIn 0.8s ease forwards; opacity: 0; }" +
            "  .animate-slide-left { animation: slideInLeft 0.8s ease forwards; opacity: 0; }" +
            "  .animate-slide-right { animation: slideInRight 0.8s ease forwards; opacity: 0; }" +
            "  .animate-float { animation: float 3s ease-in-out infinite; }" +
            "  .animate-pulse { animation: pulse 2s ease-in-out infinite; }" +
            "  .delay-1 { animation-delay: 0.2s; }" +
            "  .delay-2 { animation-delay: 0.4s; }" +
            "  .delay-3 { animation-delay: 0.6s; }" +
            "  .delay-4 { animation-delay: 0.8s; }" +
            "  .delay-5 { animation-delay: 1.0s; }" +
            "  .section-title { font-size: 34px; font-weight: 700; color: #ffffff; margin-bottom: 8px; letter-spacing: -0.03em; line-height: 1.2; text-shadow: 0 2px 10px rgba(0,0,0,0.3); }" +
            "  .section-subtitle { font-size: 17px; color: rgba(255,255,255,0.8); margin-bottom: 40px; font-weight: 400; letter-spacing: -0.01em; text-shadow: 0 1px 8px rgba(0,0,0,0.2); }" +
            "  .step-card { background: white; border-radius: 16px; padding: 35px 25px; text-align: center; box-shadow: 0 5px 25px rgba(0,0,0,0.06); transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275); border: 1px solid rgba(0,0,0,0.04); font-family: 'Poppins', 'Figtree', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; }" +
            "  .step-card:hover { transform: translateY(-12px) scale(1.02); box-shadow: 0 15px 40px rgba(0,0,0,0.12); border-color: rgba(40,167,69,0.2); }" +
            "  .step-card:hover .step-icon { animation: pulse 0.6s ease; }" +
            "  .property-card { border: 1px solid #eee; border-radius: 12px; padding: 16px; box-shadow: 0 4px 15px rgba(0,0,0,0.06); background: white; display: flex; flex-direction: column; transition: all 0.4s ease; overflow: hidden; }" +
            "  .property-card:hover { transform: translateY(-8px); box-shadow: 0 15px 35px rgba(0,0,0,0.12); border-color: rgba(40,167,69,0.2); }" +
            "  .property-card img { transition: transform 0.5s ease; }" +
            "  .property-card:hover img { transform: scale(1.05); }" +
            "  .feature-card { transition: all 0.4s ease; }" +
            "  .feature-card:hover { transform: translateY(-8px); box-shadow: 0 12px 30px rgba(0,0,0,0.1) !important; }" +
            "  .contact-item { transition: transform 0.3s ease; }" +
            "  .contact-item:hover { transform: translateY(-6px); box-shadow: 0 12px 30px rgba(0,0,0,0.12) !important; border-color: rgba(40,167,69,0.2) !important; }" +
            "  .footer-link { color: #888; text-decoration: none; font-size: 14px; transition: color 0.3s ease, transform 0.3s ease; display: inline-block; }" +
            "  .footer-link:hover { color: #28a745; transform: translateY(-2px); }" +
            "  .hero-btn { transition: all 0.3s ease !important; position: relative; overflow: hidden; }" +
            "  .hero-btn:hover { transform: translateY(-3px) !important; box-shadow: 0 8px 25px rgba(0,0,0,0.2) !important; }" +
            "  .hero-btn:active { transform: translateY(0) !important; }" +
            "  [theme='dark'] #home-header { background: rgba(15,15,26,0.95) !important; border-bottom-color: rgba(255,255,255,0.05) !important; }" +
            "  [theme='dark'] #home-header span { color: #c0c0c0 !important; }" +
            "  [theme='dark'] .section-title { color: #e0e0e0 !important; }" +
            "  [theme='dark'] .section-subtitle { color: #999 !important; }" +
            "  [theme='dark'] .step-card { background: #1a1a2e !important; border-color: #2a2a4e !important; }" +
            "  [theme='dark'] .step-card h3 { color: #e0e0e0 !important; }" +
            "  [theme='dark'] .step-card div { color: #aaa !important; }" +
            "  [theme='dark'] .property-card { background: #1a1a2e !important; border-color: #2a2a4e !important; }" +
            "  [theme='dark'] .property-card span { color: #c0c0c0 !important; }" +
            "  [theme='dark'] .feature-card { background: #1a1a2e !important; }" +
            "  [theme='dark'] .feature-card span { color: #aaa !important; }" +
            "  [theme='dark'] .contact-item span { color: #c0c0c0 !important; }" +
            "  [theme='dark'] .contact-item div { color: #aaa !important; }" +
            "  [theme='dark'] h1, [theme='dark'] h2, [theme='dark'] h3, [theme='dark'] h4 { color: #e0e0e0 !important; }" +
            "  [theme='dark'] #how-to-use-section { background: linear-gradient(135deg, #1a1a2e 0%, #2d1b4e 50%, #1a1a2e 100%) !important; }" +
            "  [theme='dark'] #about-section { background: linear-gradient(135deg, #1a1a2e 0%, #2d1b4e 50%, #1a1a2e 100%) !important; }" +
            "  [theme='dark'] #properties-section { background: linear-gradient(135deg, #1a1a2e 0%, #2d1b4e 50%, #1a1a2e 100%) !important; }" +
            "  [theme='dark'] #contact-section { background: linear-gradient(135deg, #1a1a2e 0%, #2d1b4e 50%, #1a1a2e 100%) !important; }" +
            "  .about-text { color: rgba(255,255,255,0.85) !important; font-size: 15px; line-height: 1.8; }" +
            "  .cta-text { color: rgba(255,255,255,0.8) !important; }" +
            "  .no-properties-msg { color: rgba(255,255,255,0.7) !important; }" +
            "  .feature-card span { color: rgba(255,255,255,0.8) !important; }" +
            "  .contact-item span { color: #e0e0e0 !important; }" +
            "  [theme='dark'] .about-text { color: rgba(255,255,255,0.85) !important; }" +
            "  [theme='dark'] .cta-text { color: rgba(255,255,255,0.8) !important; }" +
            "  [theme='dark'] .no-properties-msg { color: rgba(255,255,255,0.7) !important; }" +
            "  [theme='dark'] .property-card .property-type { color: #e0e0e0 !important; }" +
            "  [theme='dark'] .property-card .property-price { color: #4ade80 !important; }" +
            "  [theme='dark'] .property-card .property-location { color: #aaa !important; }" +
            "  @media (max-width: 768px) { .section-title { font-size: 24px; } }" +
            "`; document.head.appendChild(s);"
        );
    }

    private Div createLogo() {
        Div logo = new Div();
        logo.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "10px")
                .set("cursor", "pointer");

        Div iconBox = new Div();
        iconBox.getStyle()
                .set("width", "38px")
                .set("height", "38px")
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("border-radius", "10px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("font-size", "20px")
                .set("color", "white")
                .set("box-shadow", "0 4px 12px rgba(40,167,69,0.3)");
        iconBox.add(VaadinIcon.HOME.create());

        Span name = new Span("RERMS");
        name.getStyle()
                .set("font-size", "24px")
                .set("font-weight", "700")
                .set("color", "#28a745");

        logo.add(iconBox, name);
        return logo;
    }

    private Div createHeroSection() {
        Div section = new Div();
        section.setWidthFull();
        section.getStyle()
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("min-height", "calc(100vh - 10px)")
                .set("padding", "20px")
                .set("position", "relative")
                .set("overflow", "hidden");

        Div bgShape1 = new Div();
        bgShape1.getStyle()
                .set("position", "absolute")
                .set("top", "-100px")
                .set("right", "-100px")
                .set("width", "400px")
                .set("height", "400px")
                .set("border-radius", "50%")
                .set("background", "rgba(255,255,255,0.06)")
                .set("animation", "float 6s ease-in-out infinite");
        section.add(bgShape1);

        Div bgShape2 = new Div();
        bgShape2.getStyle()
                .set("position", "absolute")
                .set("bottom", "-80px")
                .set("left", "-80px")
                .set("width", "300px")
                .set("height", "300px")
                .set("border-radius", "50%")
                .set("background", "rgba(255,255,255,0.05)")
                .set("animation", "float 8s ease-in-out infinite reverse");
        section.add(bgShape2);

        Div splitContainer = new Div();
        splitContainer.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("gap", "40px")
                .set("max-width", "1200px")
                .set("width", "100%")
                .set("position", "relative")
                .set("z-index", "1");

        Div textContent = new Div();
        textContent.getStyle()
                .set("flex", "1")
                .set("padding", "40px");
        textContent.addClassName("animate-fade-in");

        H3 subtitle = new H3("Real Estate Rental Management System");
        subtitle.addClassName("hero-subtitle");
        subtitle.getStyle()
                .set("color", "#ffffff")
                .set("margin-bottom", "16px")
                .set("font-size", "48px")
                .set("font-weight", "800")
                .set("letter-spacing", "-0.02em")
                .set("line-height", "1.15")
                .set("text-shadow", "0 0 30px rgba(0,0,0,0.5), 0 4px 20px rgba(0,0,0,0.3)");

        Div description = new Div();
        description.addClassName("hero-desc");
        description.setText("Find your perfect rental home or list your property with ease. " +
                "RERMS connects tenants and landlords through a seamless digital platform " +
                "for managing properties, bookings, payments, and more.");
        description.getStyle()
                .set("color", "rgba(255,255,255,0.8)")
                .set("font-size", "17px")
                .set("margin-bottom", "35px")
                .set("line-height", "1.9")
                .set("max-width", "560px")
                .set("text-shadow", "0 1px 8px rgba(0,0,0,0.15)");

        HorizontalLayout buttonLayout = new HorizontalLayout();
        buttonLayout.setWidthFull();
        buttonLayout.setSpacing(true);

        Button viewPropertiesBtn = new Button(VaadinIcon.BUILDING.create());
        viewPropertiesBtn.setText("View Properties");
        viewPropertiesBtn.addClassName("hero-btn");
        viewPropertiesBtn.getStyle()
                .set("background", "linear-gradient(135deg, #1a73e8 0%, #1557b0 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "12px")
                .set("padding", "14px 30px")
                .set("font-size", "16px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("transition", "all 0.3s ease");
        viewPropertiesBtn.getElement().addEventListener("click", e ->
            UI.getCurrent().getPage().executeJs("document.getElementById('properties-section').scrollIntoView({behavior: 'smooth'});")
        );

        Button loginBtn = new Button("Login");
        loginBtn.addClassName("hero-btn");
        loginBtn.getStyle()
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "12px")
                .set("padding", "14px 30px")
                .set("font-size", "16px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("transition", "all 0.3s ease");
        loginBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("login")));

        Button registerBtn = new Button("Register");
        registerBtn.addClassName("hero-btn");
        registerBtn.getStyle()
                .set("background", "transparent")
                .set("color", "#28a745")
                .set("border", "2px solid #28a745")
                .set("border-radius", "12px")
                .set("padding", "12px 30px")
                .set("font-size", "16px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("transition", "all 0.3s ease");
        registerBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("register")));

        buttonLayout.add(viewPropertiesBtn, loginBtn, registerBtn);
        textContent.add(subtitle, description, buttonLayout);

        Div imageDiv = new Div();
        imageDiv.getStyle()
                .set("flex", "0.85")
                .set("position", "relative")
                .set("height", "460px")
                .set("border-radius", "24px")
                .set("overflow", "hidden")
                .set("box-shadow", "0 25px 80px rgba(0,0,0,0.2)")
                .set("border", "1px solid rgba(255,255,255,0.3)")
                .set("background", "rgba(0,0,0,0.2)");

        slideshowImage = new Image(imageUrls != null ? imageUrls.get(0) : "/house.jpg", "Property Image");
        slideshowImage.setId("hero-slideshow");
        slideshowImage.setWidth("100%");
        slideshowImage.setHeight("100%");
        slideshowImage.getStyle()
                .set("object-fit", "cover")
                .set("position", "absolute")
                .set("inset", "0")
                .set("transition", "opacity 0.5s ease-in-out");

        Div indicators = new Div();
        indicators.getStyle()
                .set("position", "absolute")
                .set("bottom", "16px")
                .set("left", "0")
                .set("right", "0")
                .set("display", "flex")
                .set("justify-content", "center")
                .set("gap", "8px");

        for (int i = 0; i < (imageUrls != null ? imageUrls.size() : 5); i++) {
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
                updateHeroIndicators(indicators);
            });
            indicators.add(dot);
        }

        imageDiv.add(slideshowImage, indicators);
        splitContainer.add(textContent, imageDiv);
        section.add(splitContainer);
        return section;
    }

    private void updateHeroIndicators(Div indicators) {
        for (int i = 0; i < indicators.getComponentCount(); i++) {
            Div dot = (Div) indicators.getComponentAt(i);
            dot.getStyle().set("background", i == currentImageIndex ? "#28a745" : "rgba(255,255,255,0.6)");
        }
    }

    private Div createHowToUseSection() {
        Div section = new Div();
        section.setId("how-to-use-section");
        section.setWidthFull();
        section.getStyle()
                .set("padding", "80px 20px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("text-align", "center");

        H2 title = new H2("How to Use RERMS");
        title.addClassName("section-title");

        Div subtitle = new Div("Follow these simple steps to get started");
        subtitle.addClassName("section-subtitle");

        Div stepsContainer = new Div();
        stepsContainer.getStyle()
                .set("display", "flex")
                .set("flex-wrap", "wrap")
                .set("justify-content", "center")
                .set("gap", "30px")
                .set("max-width", "1100px")
                .set("margin", "0 auto");

        stepsContainer.add(createStepCard(VaadinIcon.USER, "1. Register an Account",
                "Create your free account as a Tenant or Landlord. Fill in your details and verify your email to get started.", "delay-1"));
        stepsContainer.add(createStepCard(VaadinIcon.SEARCH, "2. Browse Properties",
                "Explore available rental properties using filters like type, location, and price range. View detailed information and photos.", "delay-2"));
        stepsContainer.add(createStepCard(VaadinIcon.CALENDAR, "3. Book a Property",
                "Select your preferred property, choose dates, and submit a booking request. The landlord will review and confirm your booking.", "delay-3"));
        stepsContainer.add(createStepCard(VaadinIcon.DOLLAR, "4. Make Payments",
                "Complete secure payments via Mobile Money (M-Pesa/Airtel) or Bank Transfer. Track all your transactions in one place.", "delay-4"));
        stepsContainer.add(createStepCard(VaadinIcon.EDIT, "5. List Your Property",
                "Landlords can list properties with photos, amenities, and pricing. Manage bookings and communicate with tenants easily.", "delay-5"));

        section.add(title, subtitle, stepsContainer);
        return section;
    }

    private Div createStepCard(VaadinIcon icon, String stepTitle, String stepDesc, String delayClass) {
        Div card = new Div();
        card.addClassName("step-card");
        card.addClassName("animate-fade-in");
        card.addClassName(delayClass);
        card.getStyle().set("width", "280px");

        Div iconDiv = new Div();
        iconDiv.addClassName("step-icon");
        iconDiv.getStyle()
                .set("font-size", "40px")
                .set("color", "#28a745")
                .set("margin-bottom", "15px")
                .set("display", "inline-block");
        iconDiv.add(icon.create());

        H3 cardTitle = new H3(stepTitle);
        cardTitle.getStyle()
                .set("font-size", "18px")
                .set("color", "#333")
                .set("margin-bottom", "10px");

        Div cardDesc = new Div(stepDesc);
        cardDesc.getStyle()
                .set("color", "#888")
                .set("font-size", "14px")
                .set("line-height", "1.6");

        card.add(iconDiv, cardTitle, cardDesc);
        return card;
    }

    private Div createAboutSection() {
        Div section = new Div();
        section.setId("about-section");
        section.setWidthFull();
        section.getStyle()
                .set("padding", "80px 20px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("text-align", "center");

        H2 title = new H2("About RERMS");
        title.addClassName("section-title");

        Div contentContainer = new Div();
        contentContainer.getStyle()
                .set("max-width", "900px")
                .set("margin", "0 auto")
                .set("text-align", "left");

        Div aboutText = new Div();
        aboutText.addClassName("about-text");
        aboutText.getStyle()
                .set("color", "#666")
                .set("font-size", "15px")
                .set("line-height", "1.8");

        aboutText.add(new Span("RERMS (Real Estate Rental Management System) is a comprehensive digital platform " +
                "designed to simplify the rental experience for both tenants and landlords. Our mission is to " +
                "bridge the gap between property seekers and property owners through technology."));
        aboutText.add(new Span("Founded with the vision of making rental management accessible and efficient, " +
                "RERMS provides end-to-end solutions including property listings, booking management, " +
                "payment processing, and real-time notifications. Whether you're looking for your next " +
                "home or managing multiple rental properties, RERMS empowers you with the tools you need."));

        HorizontalLayout featuresLayout = new HorizontalLayout();
        featuresLayout.setWidthFull();
        featuresLayout.setSpacing(true);
        featuresLayout.getStyle().set("margin-top", "40px");

        featuresLayout.add(createFeatureCard("100+", "Properties Listed"));
        featuresLayout.add(createFeatureCard("500+", "Happy Tenants"));
        featuresLayout.add(createFeatureCard("50+", "Trusted Landlords"));
        featuresLayout.add(createFeatureCard("99%", "Satisfaction Rate"));

        contentContainer.add(aboutText, featuresLayout);
        section.add(title, contentContainer);
        return section;
    }

    private VerticalLayout createFeatureCard(String number, String label) {
        VerticalLayout card = new VerticalLayout();
        card.addClassName("feature-card");
        card.setAlignItems(FlexComponent.Alignment.CENTER);
        card.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "25px")
                .set("box-shadow", "0 4px 15px rgba(0,0,0,0.06)")
                .set("text-align", "center")
                .set("flex", "1")
                .set("border", "1px solid rgba(0,0,0,0.04)");

        H2 num = new H2(number);
        num.getStyle()
                .set("color", "#28a745")
                .set("font-size", "38px")
                .set("margin", "0")
                .set("font-weight", "bold");

        Span lbl = new Span(label);
        lbl.getStyle()
                .set("color", "#888")
                .set("font-size", "14px")
                .set("font-weight", "500");

        card.add(num, lbl);
        return card;
    }

    private Div createPropertiesSection() {
        Div section = new Div();
        section.setId("properties-section");
        section.setWidthFull();
        section.getStyle()
                .set("padding", "80px 20px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("text-align", "center");

        H2 title = new H2("Available Properties");
        title.addClassName("section-title");

        Div subtitle = new Div("Browse our latest rental listings");
        subtitle.addClassName("section-subtitle");

        typeFilter = new ComboBox<>("Type");
        typeFilter.setItems(Type.values());
        typeFilter.setWidth("150px");
        typeFilter.addValueChangeListener(e -> filterProperties());

        regionFilter = new ComboBox<>("Region");
        regionFilter.setItems(locationRepository.findDistinctRegions());
        regionFilter.setWidth("150px");
        regionFilter.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                districtFilter.setItems(locationRepository.findDistrictsByRegion(e.getValue()));
            } else {
                districtFilter.setItems(locationRepository.findDistinctDistricts());
            }
            filterProperties();
        });

        districtFilter = new ComboBox<>("District");
        districtFilter.setItems(locationRepository.findDistinctDistricts());
        districtFilter.setWidth("150px");
        districtFilter.addValueChangeListener(e -> filterProperties());

        minPrice = new NumberField("Min Price");
        minPrice.setPlaceholder("Min");
        minPrice.setWidth("120px");
        minPrice.addValueChangeListener(e -> filterProperties());

        maxPrice = new NumberField("Max Price");
        maxPrice.setPlaceholder("Max");
        maxPrice.setWidth("120px");
        maxPrice.addValueChangeListener(e -> filterProperties());

        Button resetBtn = new Button("Reset", e -> {
            typeFilter.clear();
            regionFilter.clear();
            districtFilter.clear();
            minPrice.clear();
            maxPrice.clear();
            allProperties = propertyService.findAvailableProperties();
            displayProperties(allProperties);
        });
        resetBtn.getStyle()
                .set("background", "#6c757d")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px 20px")
                .set("cursor", "pointer");

        HorizontalLayout filterLayout = new HorizontalLayout(typeFilter, regionFilter, districtFilter, minPrice, maxPrice, resetBtn);
        filterLayout.setSpacing(true);
        filterLayout.setAlignItems(FlexComponent.Alignment.END);
        filterLayout.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        filterLayout.setWidthFull();
        filterLayout.getStyle().set("max-width", "1200px").set("margin", "0 auto 30px");

        propertiesContainer = new Div();
        propertiesContainer.setWidthFull();
        propertiesContainer.getStyle()
                .set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fill, minmax(320px, 1fr))")
                .set("gap", "25px")
                .set("max-width", "1200px")
                .set("margin", "0 auto");

        allProperties = propertyService.findAvailableProperties();
        displayProperties(allProperties);

        section.add(title, subtitle, filterLayout, propertiesContainer);
        return section;
    }

    private void filterProperties() {
        Type type = typeFilter.getValue();
        String region = regionFilter.getValue();
        String district = districtFilter.getValue();
        Double min = minPrice.getValue();
        Double max = maxPrice.getValue();

        List<Property> results = propertyService.findAvailableProperties();

        if (type != null) {
            results = results.stream().filter(p -> p.getType() == type).toList();
        }
        if (region != null) {
            results = results.stream().filter(p -> p.getLocation() != null && region.equals(p.getLocation().getRegion())).toList();
        }
        if (district != null) {
            results = results.stream().filter(p -> p.getLocation() != null && district.equals(p.getLocation().getDistrict())).toList();
        }
        if (min != null) {
            results = results.stream().filter(p -> p.getPrice() >= min).toList();
        }
        if (max != null) {
            results = results.stream().filter(p -> p.getPrice() <= max).toList();
        }

        displayProperties(results);
    }

    private void displayProperties(List<Property> properties) {
        propertiesContainer.removeAll();
        if (properties.isEmpty()) {
            Div emptyMsg = new Div("No properties found matching your filters.");
            emptyMsg.addClassName("no-properties-msg");
            emptyMsg.getStyle().set("color", "#888").set("font-size", "16px").set("padding", "40px");
            propertiesContainer.add(emptyMsg);
        } else {
            for (Property property : properties) {
                propertiesContainer.add(createPropertyCard(property));
            }
        }
    }

    private Div createPropertyCard(Property property) {
        Div card = new Div();
        card.addClassName("property-card");
        card.addClassName("animate-fade-in");

        String imageUrl = property.getPropertyImage() != null && !property.getPropertyImage().isEmpty()
                ? property.getPropertyImage().get(0).getImageUrl()
                : "/house.jpg";

        Image image = new Image(imageUrl, "Property Image");
        image.setWidth("100%");
        image.setHeight("200px");
        image.getStyle().set("object-fit", "cover").set("border-radius", "8px");
        image.getElement().addEventListener("error", e -> image.setSrc("/house.jpg"));

        Div details = new Div();
        details.getStyle().set("padding-top", "10px");

        Span typeSpan = new Span(property.getType().name().replace("_", " "));
        typeSpan.addClassName("property-type");
        typeSpan.getStyle()
                .set("color", "#333")
                .set("font-weight", "bold")
                .set("font-size", "18px")
                .set("display", "block");

        Span priceSpan = new Span(property.getPrice() + " " + property.getCurrency() + "/month");
        priceSpan.addClassName("property-price");
        priceSpan.getStyle()
                .set("color", "#28a745")
                .set("font-weight", "bold")
                .set("font-size", "16px")
                .set("display", "block")
                .set("margin", "5px 0");

        if (property.getLocation() != null) {
            String locText = (property.getLocation().getStreet() != null ? property.getLocation().getStreet() + ", " : "")
                    + (property.getLocation().getDistrict() != null ? property.getLocation().getDistrict() + ", " : "")
                    + (property.getLocation().getRegion() != null ? property.getLocation().getRegion() : "");
            Span locSpan = new Span(locText);
            locSpan.addClassName("property-location");
            locSpan.getStyle().set("color", "#888").set("font-size", "13px").set("display", "block");
            details.add(locSpan);
        }

        details.add(typeSpan, priceSpan);

        Div buttonContainer = new Div();
        buttonContainer.getStyle()
                .set("display", "flex")
                .set("justify-content", "space-between")
                .set("margin-top", "12px");

        Button viewDetailBtn = new Button("View Detail");
        viewDetailBtn.getStyle()
                .set("background", "linear-gradient(135deg, #007bff 0%, #0056b3 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("width", "48%")
                .set("font-size", "13px")
                .set("transition", "all 0.3s ease");

        Button bookBtn = new Button("Book Now");
        bookBtn.getStyle()
                .set("background", "linear-gradient(135deg, #28a745 0%, #20c997 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "10px")
                .set("cursor", "pointer")
                .set("width", "48%")
                .set("font-size", "13px")
                .set("transition", "all 0.3s ease");
        bookBtn.addClickListener(e -> {
            if (SessionManager.getCurrentUser() == null) {
                Notification.show("Please register or login first to book a property", 3000, Notification.Position.MIDDLE);
                getUI().ifPresent(ui -> ui.navigate("register"));
            } else {
                getUI().ifPresent(ui -> ui.navigate("properties"));
            }
        });

        if (SessionManager.getCurrentUser() != null) {
            viewDetailBtn.addClickListener(e -> getUI().ifPresent(ui -> ui.navigate("properties")));
        } else {
            viewDetailBtn.addClickListener(e -> {
                Notification.show("Please register or login first to view details", 3000, Notification.Position.MIDDLE);
                getUI().ifPresent(ui -> ui.navigate("register"));
            });
        }

        buttonContainer.add(viewDetailBtn, bookBtn);
        card.add(image, details, buttonContainer);
        return card;
    }

    private Div createContactSection() {
        Div section = new Div();
        section.setId("contact-section");
        section.setWidthFull();
        section.getStyle()
                .set("padding", "80px 20px")
                .set("background", "linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)")
                .set("text-align", "center");

        H2 title = new H2("Contact Us");
        title.addClassName("section-title");

        Div subtitle = new Div("We'd love to hear from you. Get in touch!");
        subtitle.addClassName("section-subtitle");

        Div contactContainer = new Div();
        contactContainer.getStyle()
                .set("max-width", "1100px")
                .set("margin", "0 auto");

        HorizontalLayout infoRow = new HorizontalLayout();
        infoRow.setWidthFull();
        infoRow.setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
        infoRow.setSpacing(true);
        infoRow.getStyle().set("gap", "20px").set("flex-wrap", "wrap");

        infoRow.add(createContactItem(VaadinIcon.ENVELOPE, "Email", "support@rerms.com"));
        infoRow.add(createContactItem(VaadinIcon.PHONE, "Phone", "+255 123 456 789"));
        infoRow.add(createContactItem(VaadinIcon.HOME, "Address", "123 Maktaba Street, Dar es Salaam, Tanzania"));
        infoRow.add(createContactItem(VaadinIcon.CALENDAR, "Working Hours", "Mon - Fri: 8:00 AM - 5:00 PM"));

        VerticalLayout ctaColumn = new VerticalLayout();
        ctaColumn.setWidthFull();
        ctaColumn.setAlignItems(FlexComponent.Alignment.CENTER);
        ctaColumn.getStyle().set("margin-top", "40px");

        H4 ctaTitle = new H4("Need Help?");
        ctaTitle.getStyle().set("color", "#ffffff").set("margin-bottom", "8px").set("text-shadow", "0 2px 8px rgba(0,0,0,0.3)");

        Div ctaText = new Div("Our support team is ready to assist you with any questions, " +
                "issues, or feedback. Reach out to us and we'll get back to you within 24 hours.");
        ctaText.addClassName("cta-text");
        ctaText.getStyle()
                .set("color", "#888")
                .set("font-size", "14px")
                .set("line-height", "1.6")
                .set("max-width", "450px");

        Button contactBtn = new Button(VaadinIcon.ENVELOPE.create());
        contactBtn.setText("Send us an Email");
        contactBtn.getStyle()
                .set("background", "linear-gradient(135deg, #007bff 0%, #0056b3 100%)")
                .set("color", "white")
                .set("border", "none")
                .set("border-radius", "8px")
                .set("padding", "12px 24px")
                .set("font-size", "14px")
                .set("font-weight", "bold")
                .set("cursor", "pointer")
                .set("margin-top", "12px")
                .set("transition", "all 0.3s ease")
                .set("box-shadow", "0 4px 15px rgba(0,123,255,0.3)");
        contactBtn.addClickListener(e ->
            Notification.show("Email sent to support@rerms.com", 3000, Notification.Position.MIDDLE)
        );

        ctaColumn.add(ctaTitle, ctaText, contactBtn);
        contactContainer.add(infoRow, ctaColumn);
        section.add(title, subtitle, contactContainer);
        return section;
    }

    private Div createContactItem(VaadinIcon icon, String label, String value) {
        Div item = new Div();
        item.addClassName("contact-item");
        item.getStyle()
                .set("background", "white")
                .set("border-radius", "16px")
                .set("padding", "20px")
                .set("box-shadow", "0 4px 15px rgba(0,0,0,0.06)")
                .set("text-align", "center")
                .set("flex", "1")
                .set("min-width", "180px")
                .set("border", "1px solid rgba(0,0,0,0.04)")
                .set("transition", "all 0.3s ease");

        Div topRow = new Div();
        topRow.getStyle()
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center")
                .set("gap", "8px")
                .set("margin-bottom", "8px");

        Div iconDiv = new Div();
        iconDiv.getStyle()
                .set("font-size", "22px")
                .set("color", "#28a745")
                .set("width", "40px")
                .set("height", "40px")
                .set("background", "rgba(40,167,69,0.1)")
                .set("border-radius", "10px")
                .set("display", "flex")
                .set("align-items", "center")
                .set("justify-content", "center");
        iconDiv.add(icon.create());

        Span labelSpan = new Span(label);
        labelSpan.getStyle()
                .set("color", "#333")
                .set("font-weight", "bold")
                .set("font-size", "14px");

        topRow.add(iconDiv, labelSpan);

        Span valueSpan = new Span(value);
        valueSpan.getStyle()
                .set("color", "#888")
                .set("font-size", "13px")
                .set("display", "block");

        item.add(topRow, valueSpan);
        return item;
    }

    private Div createFooter() {
        Div footer = new Div();
        footer.setWidthFull();
        footer.getStyle()
                .set("background", "linear-gradient(135deg, #0f0f1a 0%, #1a1a2e 100%)")
                .set("color", "#ccc")
                .set("padding", "60px 20px 30px")
                .set("text-align", "center");

        Div content = new Div();
        content.getStyle()
                .set("max-width", "1200px")
                .set("margin", "0 auto");

        Div brand = createLogo();

        Div tagline = new Div("Real Estate Rental Management System");
        tagline.getStyle().set("color", "#888").set("margin-bottom", "25px").set("font-size", "14px");

        Div links = new Div();
        links.getStyle().set("margin-bottom", "25px");
        String[] linkNames = {"Home", "Properties", "Login", "Register"};
        String[] linkHrefs = {"#how-to-use-section", "#properties-section", "login", "register"};
        for (int i = 0; i < linkNames.length; i++) {
            Anchor link = new Anchor(linkHrefs[i], linkNames[i]);
            link.addClassName("footer-link");
            if (i < linkNames.length - 1) {
                link.getStyle().set("margin-right", "25px");
            }
            links.add(link);
        }

        Div copyright = new Div("© 2026 RERMS. All rights reserved.");
        copyright.getStyle().set("color", "#555").set("font-size", "13px");

        content.add(brand, tagline, links, copyright);
        footer.add(content);

        UI.getCurrent().getPage().executeJs(
            "var fl = document.querySelectorAll('.footer-link');" +
            "fl.forEach(function(l) {" +
            "  l.addEventListener('click', function(e) {" +
            "    e.preventDefault();" +
            "    var txt = l.textContent.trim();" +
            "    if(txt === 'Home') document.getElementById('how-to-use-section').scrollIntoView({behavior:'smooth'});" +
            "    else if(txt === 'Properties') document.getElementById('properties-section').scrollIntoView({behavior:'smooth'});" +
            "    else if(txt === 'Login') window.location.href = '/login';" +
            "    else if(txt === 'Register') window.location.href = '/register';" +
            "  });" +
            "});"
        );
        return footer;
    }
}
