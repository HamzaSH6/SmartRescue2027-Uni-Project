package user;

import exception.SCERSException;

/* Parent class of everyone who uses the system */
public abstract class User {
    private String userID;
    private String name;
    private String phone;
    private String email;
    private boolean loggedIn;

    protected User(String userID, String name, String phone, String email) {
        this.userID = userID;
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    /* User login */
    public void login() {
        loggedIn = true;
    }

    public void logout() {
        loggedIn = false;
    }

    public boolean isLoggedIn() {
        return loggedIn;
    }

    protected void checkLoggedIn() throws SCERSException {
        if (!loggedIn) {
            throw new SCERSException(name + " must log in first");
        }
    }

    /* Shows role name in the GUI, for example "Emergency Operator" */
    public abstract String getRole();

    public String getUserID() {
        return userID;
    }
    public String getName() {
        return name;
    }
    public String getPhone() {
        return phone;
    }
    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return name + " (" + getRole() + ")";
    }
}