package ar.edu.itba.paw.models;

public enum Sports {
    FOOTBALL("FOOTBALL"),
    TENNIS("TENNIS"),;


    private final String displayName;

    Sports(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}





