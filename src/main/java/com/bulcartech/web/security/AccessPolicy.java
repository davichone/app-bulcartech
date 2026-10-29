package com.bulcartech.web.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import java.util.*;
import static com.bulcartech.web.security.Permission.*;

/** One permission matrix shared by HTTP authorization, navigation and administration. */
@Component
public class AccessPolicy {
    private static final Map<BusinessRole, Set<Permission>> MATRIX;
    static {
        var matrix = new EnumMap<BusinessRole, Set<Permission>>(BusinessRole.class);
        matrix.put(BusinessRole.DEVELOPER, Set.copyOf(EnumSet.allOf(Permission.class)));
        matrix.put(BusinessRole.ADMIN, Set.copyOf(EnumSet.allOf(Permission.class)));
        var management = EnumSet.of(DASHBOARD_VIEW, STOCK_VIEW, KARDEX_VIEW, SALES_VIEW,
                CLIENTS_VIEW, PURCHASES_VIEW, SUPPLIERS_VIEW, PRODUCTION_VIEW, EXTRACTION_VIEW,
                PAYMENT_HISTORY_VIEW, FINANCE_MANAGE, PURCHASES_MANAGE, SUPPLIERS_MANAGE);
        var manager = EnumSet.copyOf(management); manager.add(SALES_SUPERVISE);
        matrix.put(BusinessRole.GERENTE, Set.copyOf(manager));
        var administration = EnumSet.copyOf(management); administration.add(CLIENTS_MANAGE);
        matrix.put(BusinessRole.ADMINISTRACION, Set.copyOf(administration));
        var secretary = EnumSet.of(STOCK_VIEW, SALES_VIEW, SALES_WRITE, CLIENTS_VIEW, CLIENTS_MANAGE, PAYMENT_HISTORY_VIEW);
        matrix.put(BusinessRole.SECRETARIA, Set.copyOf(secretary));
        var salesHead = EnumSet.copyOf(secretary); salesHead.addAll(EnumSet.of(SALES_SUPERVISE, KARDEX_VIEW));
        matrix.put(BusinessRole.JEFE_VENTAS, Set.copyOf(salesHead));
        var warehouse = Set.of(STOCK_VIEW, KARDEX_VIEW, INVENTORY_MANAGE);
        matrix.put(BusinessRole.JEFE_ALMACEN, warehouse); matrix.put(BusinessRole.ALMACENERO, warehouse);
        var plant = Set.of(STOCK_VIEW, KARDEX_VIEW, PRODUCTION_VIEW, PRODUCTION_RECORD);
        matrix.put(BusinessRole.ENCARGADO_PLANTA, plant); matrix.put(BusinessRole.PERSONAL_PLANTA, plant);
        matrix.put(BusinessRole.ASISTENTE_CANTERA, Set.of(STOCK_VIEW, KARDEX_VIEW, EXTRACTION_VIEW, EXTRACTION_RECORD));
        matrix.put(BusinessRole.USER, Set.of());
        MATRIX = Collections.unmodifiableMap(matrix);
    }

    public boolean can(Authentication authentication, Permission permission) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getAuthorities().stream()
                .map(authority -> BusinessRole.resolve(authority.getAuthority()).orElse(BusinessRole.USER))
                .anyMatch(role -> MATRIX.get(role).contains(permission));
    }

    public boolean hasRole(Authentication authentication, BusinessRole role) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> BusinessRole.resolve(authority.getAuthority()).orElse(BusinessRole.USER) == role);
    }

    public AuthorizationManager<RequestAuthorizationContext> require(Permission permission) {
        return (authentication, context) -> new AuthorizationDecision(can(authentication.get(), permission));
    }

    public Set<Permission> permissions(Authentication authentication) {
        var result = EnumSet.noneOf(Permission.class);
        for (var permission : Permission.values()) if (can(authentication, permission)) result.add(permission);
        return Collections.unmodifiableSet(result);
    }

    public String home(Authentication authentication) {
        if (can(authentication, DASHBOARD_VIEW)) return "/dashboard";
        if (can(authentication, SALES_VIEW)) return "/ventas";
        if (can(authentication, PRODUCTION_VIEW)) return "/produccion/registros";
        if (can(authentication, EXTRACTION_VIEW)) return "/extraccion/registros";
        if (can(authentication, STOCK_VIEW)) return "/inventario/stock";
        return "/sin-permisos";
    }

    public String label(Authentication authentication) {
        if (authentication == null) return BusinessRole.USER.getLabel();
        return authentication.getAuthorities().stream()
                .map(authority -> BusinessRole.resolve(authority.getAuthority()))
                .flatMap(Optional::stream).findFirst().orElse(BusinessRole.USER).getLabel();
    }
}
