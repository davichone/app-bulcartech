package com.bulcartech.web.security;

public enum Permission {
    DASHBOARD_VIEW, STOCK_VIEW, KARDEX_VIEW, INVENTORY_MANAGE,
    SALES_VIEW, SALES_WRITE, SALES_SUPERVISE, PAYMENT_HISTORY_VIEW,
    CLIENTS_VIEW, CLIENTS_MANAGE, PURCHASES_VIEW, PURCHASES_MANAGE,
    SUPPLIERS_VIEW, SUPPLIERS_MANAGE, FINANCE_VIEW, FINANCE_MANAGE,
    PRODUCTION_VIEW, PRODUCTION_RECORD, EXTRACTION_VIEW, EXTRACTION_RECORD,
    USERS_MANAGE;

    public String getLabel() {
        return switch(this) {
            case DASHBOARD_VIEW -> "Ver indicadores y resumen";
            case STOCK_VIEW -> "Consultar existencias y exportar stock";
            case KARDEX_VIEW -> "Consultar kardex";
            case INVENTORY_MANAGE -> "Gestionar productos, ajustes y transferencias";
            case SALES_VIEW -> "Consultar ventas";
            case SALES_WRITE -> "Registrar, editar y emitir ventas";
            case SALES_SUPERVISE -> "Gestionar devoluciones y anular ventas confirmadas";
            case PAYMENT_HISTORY_VIEW -> "Consultar historial de pagos";
            case CLIENTS_VIEW -> "Consultar clientes";
            case CLIENTS_MANAGE -> "Registrar y editar clientes";
            case PURCHASES_VIEW -> "Consultar compras";
            case PURCHASES_MANAGE -> "Registrar, recibir, devolver y anular compras";
            case SUPPLIERS_VIEW -> "Consultar proveedores";
            case SUPPLIERS_MANAGE -> "Registrar y editar proveedores";
            case FINANCE_VIEW -> "Consultar caja, bancos, gastos y cuentas pendientes";
            case FINANCE_MANAGE -> "Registrar gastos, cobros, pagos, transferencias y reversiones";
            case PRODUCTION_VIEW -> "Consultar producción";
            case PRODUCTION_RECORD -> "Registrar producción y consumo de insumos";
            case EXTRACTION_VIEW -> "Consultar extracciones";
            case EXTRACTION_RECORD -> "Registrar extracciones";
            case USERS_MANAGE -> "Gestionar cuentas y permisos";
        };
    }
}
