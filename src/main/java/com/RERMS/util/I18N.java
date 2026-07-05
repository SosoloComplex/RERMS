package com.RERMS.util;

import com.vaadin.flow.component.UI;

import java.util.Map;

public class I18N {

    private static final Map<String, Map<String, String>> translations = Map.of(
        "en", Map.ofEntries(
            Map.entry("app.title", "RERMS - Real Estate Rental Management System"),
            Map.entry("nav.home", "Home"),
            Map.entry("nav.properties", "Browse Properties"),
            Map.entry("nav.applications", "My Applications"),
            Map.entry("nav.bookings", "Bookings"),
            Map.entry("nav.myproperties", "My Properties"),
            Map.entry("nav.payments", "Payments"),
            Map.entry("nav.notifications", "Notifications"),
            Map.entry("nav.admin", "Admin Dashboard"),
            Map.entry("nav.profile", "Profile"),
            Map.entry("nav.navigation", "Navigation"),
            Map.entry("logout", "Logout"),
            Map.entry("settings", "Settings"),
            Map.entry("language", "Change Language"),
            Map.entry("close", "Close"),
            Map.entry("dark", "Dark mode enabled"),
            Map.entry("light", "Light mode enabled"),
            Map.entry("lang.english", "English"),
            Map.entry("lang.swahili", "Swahili"),
            Map.entry("lang.french", "French"),
            Map.entry("lang.changed", "Language changed to "),
            Map.entry("no.notifications", "No notifications yet"),
            Map.entry("no.payments", "No payments yet"),
            Map.entry("no.properties", "No properties available"),
            Map.entry("search", "Search"),
            Map.entry("add.property", "Add New Property"),
            Map.entry("edit", "Edit"),
            Map.entry("delete", "Delete"),
            Map.entry("save", "Save"),
            Map.entry("cancel", "Cancel"),
            Map.entry("book", "Book Now"),
            Map.entry("view.detail", "View Detail"),
            Map.entry("forgot.password", "Forgot Password?"),
            Map.entry("remember.me", "Remember Me"),
            Map.entry("login", "Login"),
            Map.entry("register", "Register")
        ),
        "sw", Map.ofEntries(
            Map.entry("app.title", "RERMS - Mfumo wa Usimamizi wa Kukodishaji Mali"),
            Map.entry("nav.home", "Nyumbani"),
            Map.entry("nav.properties", "Vinajengo"),
            Map.entry("nav.applications", "Maombi Yangu"),
            Map.entry("nav.bookings", "Uhifadhi"),
            Map.entry("nav.myproperties", "Mali Yangu"),
            Map.entry("nav.payments", "Malipo"),
            Map.entry("nav.notifications", "Arifa"),
            Map.entry("nav.admin", "Dashibodi ya Msimamizi"),
            Map.entry("nav.profile", "Wasifu"),
            Map.entry("nav.navigation", "Urambazaji"),
            Map.entry("logout", "Toka"),
            Map.entry("settings", "Mipangilio"),
            Map.entry("language", "Badilisha Lugha"),
            Map.entry("close", "Funga"),
            Map.entry("dark", "Hali ya giza imewashwa"),
            Map.entry("light", "Hali ya mwanga imewashwa"),
            Map.entry("lang.english", "Kiingereza"),
            Map.entry("lang.swahili", "Kiswahili"),
            Map.entry("lang.french", "Kifaransa"),
            Map.entry("lang.changed", "Lugha imebadilishwa hadi "),
            Map.entry("no.notifications", "Hakuna arifa bado"),
            Map.entry("no.payments", "Hakuna malipo bado"),
            Map.entry("no.properties", "Hakuna mali inayopatikana"),
            Map.entry("search", "Tafuta"),
            Map.entry("add.property", "Ongeza Mali Mpya"),
            Map.entry("edit", "Hariri"),
            Map.entry("delete", "Futa"),
            Map.entry("save", "Hifadhi"),
            Map.entry("cancel", "Ghairi"),
            Map.entry("book", "Kitabu Sasa"),
            Map.entry("view.detail", "Angalia Maelezo"),
            Map.entry("forgot.password", "Umesahau Nywila?"),
            Map.entry("remember.me", "Nikumbuke"),
            Map.entry("login", "Ingia"),
            Map.entry("register", "Jisajili")
        ),
        "fr", Map.ofEntries(
            Map.entry("app.title", "RERMS - Système de Gestion Locative Immobilière"),
            Map.entry("nav.home", "Accueil"),
            Map.entry("nav.properties", "Propriétés"),
            Map.entry("nav.applications", "Mes Demandes"),
            Map.entry("nav.bookings", "Réservations"),
            Map.entry("nav.myproperties", "Mes Propriétés"),
            Map.entry("nav.payments", "Paiements"),
            Map.entry("nav.notifications", "Notifications"),
            Map.entry("nav.admin", "Tableau de Bord Admin"),
            Map.entry("nav.profile", "Profil"),
            Map.entry("nav.navigation", "Navigation"),
            Map.entry("logout", "Déconnexion"),
            Map.entry("settings", "Paramètres"),
            Map.entry("language", "Changer de Langue"),
            Map.entry("close", "Fermer"),
            Map.entry("dark", "Mode sombre activé"),
            Map.entry("light", "Mode clair activé"),
            Map.entry("lang.english", "Anglais"),
            Map.entry("lang.swahili", "Swahili"),
            Map.entry("lang.french", "Français"),
            Map.entry("lang.changed", "Langue changée en "),
            Map.entry("no.notifications", "Aucune notification pour le moment"),
            Map.entry("no.payments", "Aucun paiement pour le moment"),
            Map.entry("no.properties", "Aucune propriété disponible"),
            Map.entry("search", "Rechercher"),
            Map.entry("add.property", "Ajouter une Propriété"),
            Map.entry("edit", "Modifier"),
            Map.entry("delete", "Supprimer"),
            Map.entry("save", "Enregistrer"),
            Map.entry("cancel", "Annuler"),
            Map.entry("book", "Réserver"),
            Map.entry("view.detail", "Voir Détails"),
            Map.entry("forgot.password", "Mot de passe oublié?"),
            Map.entry("remember.me", "Se souvenir de moi"),
            Map.entry("login", "Connexion"),
            Map.entry("register", "S'inscrire")
        )
    );

    public static String get(String key) {
        String lang = getCurrentLang();
        Map<String, String> langMap = translations.getOrDefault(lang, translations.get("en"));
        return langMap.getOrDefault(key, key);
    }

    public static String get(String key, String lang) {
        Map<String, String> langMap = translations.getOrDefault(lang, translations.get("en"));
        return langMap.getOrDefault(key, key);
    }

    public static String getCurrentLang() {
        try {
            String lang = (String) UI.getCurrent().getSession().getAttribute("locale");
            return lang != null ? lang : "en";
        } catch (Exception e) {
            return "en";
        }
    }

    public static void setLanguage(String lang) {
        try {
            UI.getCurrent().getSession().setAttribute("locale", lang);
        } catch (Exception ignored) {
        }
    }
}
