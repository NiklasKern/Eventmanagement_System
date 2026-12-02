package at.fhv.eventmangement.presentation.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Set;

// Runs on every request: if the permissions of this session were changed, swap them in now
public class PermissionRefreshFilter extends OncePerRequestFilter {

    private final PendingPermissionUpdates pendingUpdates;
    private final SecurityContextRepository contextRepository = new HttpSessionSecurityContextRepository();

    public PermissionRefreshFilter(PendingPermissionUpdates pendingUpdates) {
        this.pendingUpdates = pendingUpdates;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        Authentication current = SecurityContextHolder.getContext().getAuthentication();

        if (session != null && current != null) {
            Set<String> newPermissions = pendingUpdates.takeFor(session.getId());
            if (newPermissions != null) {
                replacePermissions(current, newPermissions, request, response);
            }
        }

        chain.doFilter(request, response);
    }

    private void replacePermissions(Authentication current, Set<String> newPermissions,
                                    HttpServletRequest request, HttpServletResponse response) {
        List<SimpleGrantedAuthority> authorities = newPermissions.stream().map(SimpleGrantedAuthority::new).toList();

        // same user, new permissions
        UsernamePasswordAuthenticationToken updated =
                UsernamePasswordAuthenticationToken.authenticated(current.getPrincipal(), null, authorities);
        updated.setDetails(current.getDetails());

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(updated);
        SecurityContextHolder.setContext(context);      // for this request
        contextRepository.saveContext(context, request, response);  // for the following requests
    }
}