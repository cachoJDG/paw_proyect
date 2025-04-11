package ar.edu.itba.paw.webapp.auth;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.io.Serial;
import java.util.Collection;
import java.util.UUID;

public class PawAuthUser extends User {

    @Serial
    private static final long serialVersionUID = 1L;

    private final UUID u_id;



    public PawAuthUser(String username, String password, Collection<? extends GrantedAuthority> authorities, UUID u_id) {
        super(username,password, authorities);
        this.u_id = u_id;
    }
    public PawAuthUser(String username, String password, boolean enabled, boolean accountNonExpired,
                       boolean credentialsNonExpired, boolean accountNonLocked,
                       Collection<? extends GrantedAuthority> authorities, UUID u_id) {
        super(username,password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
        this.u_id = u_id;
    }

    public UUID getU_id() {
        return u_id;
    }

}
