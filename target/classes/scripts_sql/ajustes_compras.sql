BEGIN;
ALTER TABLE comercial.compras ADD COLUMN IF NOT EXISTS usuario_id bigint REFERENCES seguridad.usuarios(id);
ALTER TABLE comercial.compras ADD COLUMN IF NOT EXISTS observaciones text;
CREATE UNIQUE INDEX IF NOT EXISTS compras_documento_proveedor_uk ON comercial.compras(proveedor_id,tipo_documento,serie_documento,numero_documento) WHERE numero_documento IS NOT NULL;
CREATE UNIQUE INDEX IF NOT EXISTS cuentas_por_pagar_compra_uk ON finanzas.cuentas_por_pagar(compra_id) WHERE compra_id IS NOT NULL;
INSERT INTO inventario.tipos_movimiento_inventario(codigo,nombre,naturaleza) VALUES('COMPRA_ENTRADA','Entrada por compra','entrada') ON CONFLICT(codigo) DO NOTHING;
COMMIT;
