package ar.edu.itba.paw.models;

public class User {

    private final String username;

    private final long id;

    public User(final long id, final String username) {
        this.username = username;

        this.id = id;
    }
    public User(final String username, final String password) {
       this(0, username);
    }

    public long getId() {
        return id;
    }


    public String getusername() {
        return username;
    }

}
