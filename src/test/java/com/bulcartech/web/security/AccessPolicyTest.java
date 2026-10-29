package com.bulcartech.web.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AccessPolicyTest {
    private final AccessPolicy policy = new AccessPolicy();

    @Test void secretaryCanSellAndRegisterClientsButCannotOperateTheWarehouseOrFinance() {
        var auth = actor("SECRETARIA");
        assertTrue(policy.can(auth, Permission.SALES_WRITE));
        assertTrue(policy.can(auth, Permission.CLIENTS_MANAGE));
        assertTrue(policy.can(auth, Permission.STOCK_VIEW));
        assertFalse(policy.can(auth, Permission.INVENTORY_MANAGE));
        assertFalse(policy.can(auth, Permission.FINANCE_MANAGE));
        assertFalse(policy.can(auth, Permission.SALES_SUPERVISE));
        assertEquals("/ventas", policy.home(auth));
    }

    @Test void operationalRolesStayWithinTheirResponsibilities() {
        assertTrue(policy.can(actor("ENCARGADO_PLANTA"), Permission.PRODUCTION_RECORD));
        assertTrue(policy.can(actor("PERSONAL_PLANTA"), Permission.PRODUCTION_RECORD));
        assertFalse(policy.can(actor("PERSONAL_PLANTA"), Permission.EXTRACTION_RECORD));
        assertTrue(policy.can(actor("ASISTENTE_CANTERA"), Permission.EXTRACTION_RECORD));
        assertFalse(policy.can(actor("ASISTENTE_CANTERA"), Permission.PRODUCTION_RECORD));
        assertTrue(policy.can(actor("JEFE_ALMACEN"), Permission.INVENTORY_MANAGE));
        assertTrue(policy.can(actor("ALMACENERO"), Permission.INVENTORY_MANAGE));
        assertFalse(policy.can(actor("ALMACENERO"), Permission.SALES_WRITE));
    }

    @Test void salesHeadSupervisesSalesAndManagerConsultsProductionWithoutRegisteringIt() {
        assertTrue(policy.can(actor("JEFE_VENTAS"), Permission.SALES_SUPERVISE));
        assertTrue(policy.can(actor("GERENTE"), Permission.PRODUCTION_VIEW));
        assertFalse(policy.can(actor("GERENTE"), Permission.PRODUCTION_RECORD));
        assertTrue(policy.can(actor("GERENTE"), Permission.FINANCE_MANAGE));
    }

    @Test void administratorAndDeveloperRetainAllPermissionsAndAliasesAreRecognized() {
        for (var permission : Permission.values()) {
            assertTrue(policy.can(actor("ADMIN"), permission));
            assertTrue(policy.can(actor("DEVELOPER"), permission));
        }
        assertTrue(policy.can(actor("Administración"), Permission.FINANCE_MANAGE));
        assertTrue(policy.can(actor("Jefe de Almacén"), Permission.INVENTORY_MANAGE));
        assertTrue(policy.can(actor("Administrador"), Permission.USERS_MANAGE));
    }

    @Test void missingAndUnknownRolesHaveNoBusinessPermissions() {
        for (var permission : Permission.values()) {
            assertFalse(policy.can(actor("USER"), permission));
            assertFalse(policy.can(actor("UNKNOWN_ROLE"), permission));
            assertFalse(policy.can(null, permission));
        }
        assertEquals("/sin-permisos", policy.home(actor("UNKNOWN_ROLE")));
    }

    static UsernamePasswordAuthenticationToken actor(String role) {
        return new UsernamePasswordAuthenticationToken("actor", "", List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }
}
