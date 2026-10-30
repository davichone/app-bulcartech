-- Catalogo local de referencia. No crea movimientos ni cantidades de stock.
-- Ejecutar unicamente contra la base local bulcartech.
BEGIN;
INSERT INTO general.unidades_medida(codigo,nombre) VALUES
 ('UND','Unidad'),('M3','Metro cubico'),('LT','Litro'),('GAL','Galon')
ON CONFLICT (codigo) DO NOTHING;
INSERT INTO inventario.categorias_producto(nombre,tipo) VALUES
 ('Bloques','producto_terminado'),('Agregados','agregado'),
 ('Materias primas','materia_prima'),('Insumos','insumo')
ON CONFLICT (nombre) DO NOTHING;
INSERT INTO inventario.productos(codigo,nombre,categoria_id,unidad_medida_id,activo)
SELECT catalogo.codigo,catalogo.nombre,c.id,u.id,true
FROM (VALUES
 ('B-AD','Adoquin de concreto','Bloques','UND'),
 ('B-10','Bloque de concreto de 10 cm','Bloques','UND'),
 ('B-12','Bloque de concreto de 12 cm','Bloques','UND'),
 ('BLQ-V14-2026','Bloque de concreto de 14 cm','Bloques','UND'),
 ('BLQ-V19-2026','Bloque de concreto de 19 cm','Bloques','UND'),
 ('A01','Arena fina','Agregados','M3'),
 ('AGR-AF-2026','Arena fina zarandeada','Agregados','M3'),
 ('AGR-AG-2026','Arena gruesa lavada','Agregados','M3'),
 ('AGR-PC-2026','Piedra chancada de media pulgada','Agregados','M3'),
 ('CEM-I-2026','Cemento Portland tipo I, bolsa de 42.5 kg','Materias primas','UND'),
 ('ADI-PL-2026','Aditivo plastificante para concreto','Insumos','LT'),
 ('COM-DB5-2026','Diesel B5 para maquinaria','Insumos','GAL')
) AS catalogo(codigo,nombre,categoria,unidad)
JOIN inventario.categorias_producto c ON c.nombre=catalogo.categoria
JOIN general.unidades_medida u ON u.codigo=catalogo.unidad
WHERE NOT EXISTS (SELECT 1 FROM inventario.productos p WHERE lower(p.codigo)=lower(catalogo.codigo));
COMMIT;
