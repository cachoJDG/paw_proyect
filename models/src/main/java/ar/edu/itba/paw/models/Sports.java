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

    public static Sports fromDisplayName(String displayName) {
        for (Sports sports : Sports.values()) {
            if (sports.getDisplayName().equalsIgnoreCase(displayName)) {
                return sports;
            }
        }
        throw new IllegalArgumentException("No sport found with display name: " + displayName);
    }

}





