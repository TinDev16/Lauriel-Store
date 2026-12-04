package com.lauriel.store.security;

import com.lauriel.store.service.StoreCartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;

public class RoleAwareAuthenticationSuccessHandler
    implements AuthenticationSuccessHandler
{

    private final HttpSessionRequestCache requestCache =
        new HttpSessionRequestCache();
    private final int adminPort;
    private final int storefrontPort;
    private final StoreCartService carts;

    public RoleAwareAuthenticationSuccessHandler(
        int adminPort,
        int storefrontPort,
        StoreCartService carts
    ) {
        this.adminPort = adminPort;
        this.storefrontPort = storefrontPort;
        this.carts = carts;
    }

    @Override
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws IOException, ServletException {
        int localPort = request.getLocalPort();
        boolean isMultiPort = (adminPort != storefrontPort);

        boolean backOffice = authentication
            .getAuthorities()
            .stream()
            .anyMatch(
                authority ->
                    authority.getAuthority().equals("ROLE_SUPER_ADMIN") ||
                    authority.getAuthority().equals("ROLE_MANAGE") ||
                    authority.getAuthority().equals("ROLE_STAFF")
            );

        if (backOffice) {
            if (isMultiPort && localPort == storefrontPort) {
                // Tài khoản nội bộ không được phép đăng nhập ở cổng khách hàng (8081)
                SecurityContextHolder.clearContext();
                var session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/login?admin_only");
                return;
            }
            boolean isSuperAdmin = authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_SUPER_ADMIN"));
            boolean isStaffOnly = authentication
                .getAuthorities()
                .stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_STAFF"));
            requestCache.removeRequest(request, response);
            String destination = isSuperAdmin
                ? "/manage/accounts"
                : (isStaffOnly ? "/staff/dashboard" : "/manage");
            response.sendRedirect(target(request, adminPort, destination));
            return;
        }

        if (isMultiPort && localPort == adminPort) {
            // Khách hàng không được phép đăng nhập ở cổng quản trị (8080)
            SecurityContextHolder.clearContext();
            var session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            response.sendRedirect(request.getContextPath() + "/login?customer_only");
            return;
        }

        if (
            carts != null &&
            authentication.getPrincipal() instanceof StoreUserDetails customer
        ) {
            carts.activateCustomerCart(
                request.getSession(true),
                customer.getUserId()
            );
        }
        var saved = requestCache.getRequest(request, response);
        String target = "/shop";
        if (saved != null) {
            try {
                var uri = java.net.URI.create(saved.getRedirectUrl());
                String path = uri.getPath();
                if (
                    path != null &&
                    (path.equals("/shop/checkout") ||
                        path.startsWith("/shop/orders") ||
                        path.startsWith("/shop/profile"))
                ) {
                    target =
                        path +
                        (uri.getRawQuery() == null
                            ? ""
                            : "?" + uri.getRawQuery());
                }
            } catch (IllegalArgumentException ignored) {
                target = "/shop";
            }
            requestCache.removeRequest(request, response);
        }
        response.sendRedirect(target(request, storefrontPort, target));
    }

    private String target(HttpServletRequest request, int port, String path) {
        if (
            request.getLocalPort() != adminPort &&
            request.getLocalPort() != storefrontPort
        ) {
            return request.getContextPath() + path;
        }
        return (
            request.getScheme() +
            "://" +
            request.getServerName() +
            ":" +
            port +
            request.getContextPath() +
            path
        );
    }
}
