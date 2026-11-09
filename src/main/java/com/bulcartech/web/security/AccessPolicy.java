package com.bulcartech.web.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;
import java.util.*;
import static com.bulcartech.web.security.Permission.*;


@Component
public class AccessPolicy {
    private static final Map<BusinessRole, Set<Permission>> MATRIX;
    static {
        var matrix = new EnumMap<BusinessRole, Set<Permission>>(BusinessRole.class);
        matrix.put(BusinessRole.ADMIN, Set.copyOf(EnumSet.allOf(Permission.class)));
        matrix.put(BusinessRole.GERENTE, Set.of(DASHBOARD_VIEW, STOCK_VIEW, KARDEX_VIEW, SALES_VIEW,
                CLIENTS_VIEW, PURCHASES_VIEW, SUPPLIERS_VIEW, PRODUCTION_VIEW, EXTRACTION_VIEW,
                PAYMENT_HISTORY_VIEW, FINANCE_VIEW));
        var secretary = EnumSet.of(STOCK_VIEW, SALES_VIEW, SALES_WRITE, CLIENTS_VIEW, CLIENTS_MANAGE, PAYMENT_HISTORY_VIEW);
        matrix.put(BusinessRole.SECRETARIA, Set.copyOf(secretary));
        var warehouse = Set.of(STOCK_VIEW, KARDEX_VIEW, INVENTORY_MANAGE);
        matrix.put(BusinessRole.ALMACENERO, warehouse);
        var plant = Set.of(STOCK_VIEW, KARDEX_VIEW, PRODUCTION_VIEW, PRODUCTION_RECORD);
        matrix.put(BusinessRole.ENCARGADO_PLANTA, plant); matrix.put(BusinessRole.PERSONAL_PLANTA, plant);
        matrix.put(BusinessRole.ASISTENTE_CANTERA, Set.of(STOCK_VIEW, KARDEX_VIEW, EXTRACTION_VIEW, EXTRACTION_RECORD));
        MATRIX = Collections.unmodifiableMap(matrix);
    }

    private final RolePermissionStore stored;
    public AccessPolicy() { this.stored = null; }
    @org.springframework.beans.factory.annotation.Autowired
    public AccessPolicy(RolePermissionStore stored) { this.stored = stored; }

    public static Set<Permission> defaults(BusinessRole role) { return MATRIX.get(role); }

    public Set<Permission> forRole(BusinessRole role) {
        if (role == BusinessRole.ADMIN) return MATRIX.get(role);
        var configured = stored == null ? Optional.<Set<Permission>>empty() : stored.find(role);
        var result = EnumSet.noneOf(Permission.class);
        result.addAll(configured.orElse(MATRIX.get(role)));
        result.remove(USERS_MANAGE);
        return Collections.unmodifiableSet(result);
    }

    public boolean can(Authentication authentication, Permission permission) {
        return permissions(authentication).contains(permission);
    }

    public boolean hasRole(Authentication authentication, BusinessRole role) {
        return authenticated(authentication) && authentication.getAuthorities().stream()
                .anyMatch(authority -> BusinessRole.resolve(authority.getAuthority()).orElse(null) == role);
    }

    private boolean authenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    public AuthorizationManager<RequestAuthorizationContext> require(Permission permission) {
        return (authentication, context) -> new AuthorizationDecision(can(authentication.get(), permission));
    }

    public Set<Permission> permissions(Authentication authentication) {
        var result = EnumSet.noneOf(Permission.class);
        if (authenticated(authentication)) authentication.getAuthorities().stream()
                .map(authority -> BusinessRole.resolve(authority.getAuthority()))
                .flatMap(Optional::stream).forEach(role -> result.addAll(forRole(role)));
        return Collections.unmodifiableSet(result);
    }

    public String home(Authentication authentication) {
        if (can(authentication, DASHBOARD_VIEW)) return "/dashboard";
        if (can(authentication, SALES_VIEW)) return "/ventas";
        if (can(authentication, PRODUCTION_VIEW)) return "/produccion/registros";
        if (can(authentication, EXTRACTION_VIEW)) return "/extraccion/registros";
        if (can(authentication, STOCK_VIEW)) return "/inventario/stock";
        if (can(authentication, PURCHASES_VIEW)) return "/compras";
        if (can(authentication, CLIENTS_VIEW)) return "/clientes";
        if (can(authentication, SUPPLIERS_VIEW)) return "/proveedores";
        if (can(authentication, FINANCE_VIEW)) return "/finanzas/caja-bancos";
        if (can(authentication, INVENTORY_MANAGE)) return "/inventario/productos";
        if (can(authentication, KARDEX_VIEW)) return "/inventario/kardex";
        if (can(authentication, PAYMENT_HISTORY_VIEW)) return "/ventas/pagos-pasarela";
        return "/sin-permisos";
    }

    public String label(Authentication authentication) {
        if (authentication == null) return "Sin acceso";
        return authentication.getAuthorities().stream()
                .map(authority -> BusinessRole.resolve(authority.getAuthority()))
                .flatMap(Optional::stream).map(BusinessRole::getLabel).findFirst().orElse("Sin acceso");
    }
}
