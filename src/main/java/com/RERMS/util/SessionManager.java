package com.RERMS.util;

import com.RERMS.model.User;
import com.vaadin.flow.component.UI;

public class SessionManager {

    private static final String USER_KEY = "currentUser";

    public static void setCurrentUser(User user) {
        UI.getCurrent().getSession().setAttribute(USER_KEY, user);
    }

    public static User getCurrentUser() {
        return (User) UI.getCurrent().getSession().getAttribute(USER_KEY);
    }

    public static boolean isLoggedIn() {
        return getCurrentUser() != null;
    }

    public static void logout() {
        UI.getCurrent().getSession().close();
    }
}
