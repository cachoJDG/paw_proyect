package ar.edu.itba.paw.webapp.auth;

import java.util.Date;

public class JwtTokenDetails {
    private String id;
    private String token;
    private String email;
    private Date issuedDate;
    private Date expirationDate;
    private JwtTokenType tokenType;

    private JwtTokenDetails() {}

    // Getters
    public String getId() { return id; }
    public String getToken() { return token; }
    public String getEmail() { return email; } // Usualmente el "Subject"
    public Date getIssuedDate() { return issuedDate; }
    public Date getExpirationDate() { return expirationDate; }
    public JwtTokenType getTokenType() { return tokenType; }

    // Builder Pattern
    public static class Builder {
        private final JwtTokenDetails details;

        public Builder() {
            this.details = new JwtTokenDetails();
        }

        public Builder setId(String id) { details.id = id; return this; }
        public Builder setToken(String token) { details.token = token; return this; }
        public Builder setEmail(String email) { details.email = email; return this; }
        public Builder setIssuedDate(Date issuedDate) { details.issuedDate = issuedDate; return this; }
        public Builder setExpirationDate(Date expirationDate) { details.expirationDate = expirationDate; return this; }
        public Builder setTokenType(JwtTokenType tokenType) { details.tokenType = tokenType; return this; }

        public JwtTokenDetails build() {
            return details;
        }
    }
}