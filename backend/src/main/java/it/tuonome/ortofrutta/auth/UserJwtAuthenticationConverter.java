package it.tuonome.ortofrutta.auth;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import it.tuonome.ortofrutta.company.CompanyContext;
import it.tuonome.ortofrutta.company.CompanyMembership;
import it.tuonome.ortofrutta.company.CompanyMembershipRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Trasforma un token valido in un'autenticazione con i permessi attuali, letti dal database per gli utenti aziendali.
 * Gli account cliente globali ricevono solo le tre autorizzazioni del portale clienti.
 * - utente inesistente o disattivato: token rifiutato (401); senza membership nel negozio selezionato,
 *   il token resta valido ma senza permessi aziendali (le API protette rispondono 403);
 * - utente che deve cambiare password: nessun permesso, può usare solo /api/auth/me e /api/auth/change-password;
 * - altrimenti: l'autorità "ACCESS" (utente attivo) più un'autorità per ogni permesso del suo ruolo.
 */
@Component
public class UserJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    public static final String ACCESS = "ACCESS";

    private final CompanyMembershipRepository memberships;
    private final UserRepository users;

    public UserJwtAuthenticationConverter(CompanyMembershipRepository memberships, UserRepository users) {
        this.memberships = memberships;
        this.users = users;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        AppUser user = users.findByUsernameIgnoreCase(jwt.getSubject())
                .filter(AppUser::isEnabled)
                .orElseThrow(() -> new BadCredentialsException("Utente non valido o disattivato"));
        if (user.isCustomerAccount()) {
            List<GrantedAuthority> customerAuthorities = new ArrayList<>();
            if (!user.isMustChangePassword()) {
                customerAuthorities.add(new SimpleGrantedAuthority(ACCESS));
                customerAuthorities.add(new SimpleGrantedAuthority(Permission.CATALOG_READ.name()));
                customerAuthorities.add(new SimpleGrantedAuthority(Permission.CUSTOMER_ORDER_CREATE.name()));
                customerAuthorities.add(new SimpleGrantedAuthority(Permission.CUSTOMER_ORDER_READ.name()));
            }
            return new JwtAuthenticationToken(jwt, customerAuthorities, user.getUsername());
        }
        CompanyMembership membership = memberships.findByCompanyAndUserId(
                        CompanyContext.requireId(), user.getId())
                .orElse(null);
        if (membership == null) {
            // A valid employee token without membership in the selected company is an authorization
            // mismatch, not an invalid credential. Empty authorities keep the user's session valid
            // for any other company where they have an active membership.
            return new JwtAuthenticationToken(jwt, List.of(), user.getUsername());
        }
        if (!membership.isEnabled() || !membership.isApproved()) {
            throw new BadCredentialsException("Utente non valido o disattivato in questa azienda");
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        if (!user.isMustChangePassword()) {
            authorities.add(new SimpleGrantedAuthority(ACCESS));
            for (Permission p : membership.getRole().effectivePermissions()) {
                authorities.add(new SimpleGrantedAuthority(p.name()));
            }
        }
        return new JwtAuthenticationToken(jwt, authorities, user.getUsername());
    }
}
