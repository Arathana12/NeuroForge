package com.stdace.neuroforge.security;

import com.stdace.neuroforge.enums.UserRole;
import com.stdace.neuroforge.exception.ForbiddenException;
import com.stdace.neuroforge.exception.UnauthorizedException;
import lombok.experimental.UtilityClass;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

@UtilityClass
public class CurrentUserUtil {

    public static UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }

        Object principal = auth.getPrincipal();
        if (principal instanceof com.stdace.neuroforge.security.CustomUserDetails cud) {
            return cud.getUser().getId();
        }

        if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            throw new UnauthorizedException("Principal is UserDetails only; prefer CustomUserDetails");
        }

        throw new UnauthorizedException("Unable to resolve current user");
    }

    public static UserRole getCurrentUserRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof com.stdace.neuroforge.security.CustomUserDetails cud) {
            return cud.getUser().getRole();
        }

        if (principal instanceof org.springframework.security.core.userdetails.UserDetails ud) {
            throw new UnauthorizedException("Principal is UserDetails only; prefer CustomUserDetails");
        }

        throw new UnauthorizedException("Unable to resolve current user");
    }

    public static UUID getCurrentUserOrganizationId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Not authenticated");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof com.stdace.neuroforge.security.CustomUserDetails cud) {
            var org = cud.getUser().getOrganization();
            if (org == null) {
                throw new ForbiddenException("SUPER_ADMIN does not belong to any organization");
            }
            return org.getId();
        }
        throw new UnauthorizedException("Unable to resolve current user organization");
    }
}