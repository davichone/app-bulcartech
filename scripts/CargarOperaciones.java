import com.bulcartech.web.WebApplication;
import com.bulcartech.web.security.*;
import com.bulcartech.web.dto.comercial.*;
import com.bulcartech.web.dto.finanzas.*;
import com.bulcartech.web.dto.inventario.*;
import com.bulcartech.web.dto.produccion.*;
import com.bulcartech.web.dto.extraccion.*;
import com.bulcartech.web.services.comercial.*;
import com.bulcartech.web.services.finanzas.*;
import com.bulcartech.web.services.inventario.*;
import com.bulcartech.web.services.produccion.ProduccionService;
import com.bulcartech.web.services.extraccion.ExtraccionService;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.time.*;
import java.nio.file.*;
import java.util.*;


public class CargarOperaciones {
    final ConfigurableApplicationContext context;
    final JdbcTemplate db;
    final Validator validator;
    final LocalDate today=LocalDate.now(ZoneId.of("America/Lima"));
    final StringBuilder report=new StringBuilder("tipo\tid\treferencia\testado\n");
    final List<Long> warehouses=new ArrayList<>(), accounts=new ArrayList<>(), customers=new ArrayList<>(), suppliers=new ArrayList<>(), employees=new ArrayList<>();
    final Map<String,Long> products=new LinkedHashMap<>();
    long company, quarry, machine;
    CargarOperaciones(ConfigurableApplicationContext context) {this.context=context;db=context.getBean(JdbcTemplate.class);validator=context.getBean(Validator.class);}
    static BigDecimal n(String value) {return new BigDecimal(value);}
    <T> T valid(T form) {var errors=validator.validate(form);if(!errors.isEmpty())throw new IllegalArgumentException(errors.stream().map(e->e.getPropertyPath()+": "+e.getMessage()).toList().toString());return form;}
    long insert(String table,String columns,Object... values) {return db.queryForObject("insert into "+table+" ("+columns+") values ("+String.join(",",Collections.nCopies(values.length,"?"))+") returning id",Long.class,values);}
    void record(String type,long id,String state,String sql) {String code=sql==null?"":db.queryForObject(sql,String.class,id);report.append(type).append('\t').append(id).append('\t').append(code).append('\t').append(state).append('\n');}
    long unit(String code,String name) {var ids=db.queryForList("select id from general.unidades_medida where upper(codigo)=? order by id",Long.class,code);return ids.isEmpty()?insert("general.unidades_medida","codigo,nombre",code,name):ids.getFirst();}
    long category(String name,String type) {return insert("inventario.categorias_producto","nombre,tipo",name,type);}
    long product(String code,String name,long category,long unit) {
        var existing=db.queryForList("select id from inventario.productos where upper(codigo)=upper(?)",Long.class,code);
        long id=existing.isEmpty()?insert("inventario.productos","codigo,nombre,categoria_id,unidad_medida_id",code,name,category,unit):existing.getFirst();
        products.put(code,id);return id;
    }
    String ruc(int index) {String prefix="2098765"+String.format("%03d",index);int[] weights={5,4,3,2,7,6,5,4,3,2};int sum=0;for(int i=0;i<10;i++)sum+=(prefix.charAt(i)-'0')*weights[i];int check=11-sum%11;check=check==10?0:check==11?1:check;return prefix+check;}
    long person(String name,String document,boolean company,int index) {
        if(db.queryForObject("select count(*) from terceros.personas where numero_documento=?",Integer.class,document)>0)throw new IllegalStateException("Documento ya existente; se cancela sin modificarlo");
        return insert("terceros.personas","tipo_documento,numero_documento,nombre_completo,razon_social,direccion,departamento,provincia,distrito,telefono,email",
                company?"RUC":"DNI",document,name,company?name:null,"Av. Industrial "+(120+index*15),"LIMA","CAÑETE","CHILCA","9"+String.format("%08d",87000000+index),"contacto"+index+"@operaciones.example.com");
    }
    void masters() {
        int codeLength=db.queryForObject("select character_maximum_length from information_schema.columns where table_schema='inventario' and table_name='tipos_movimiento_inventario' and column_name='codigo'",Integer.class);
        if(codeLength<40)db.execute("alter table inventario.tipos_movimiento_inventario alter column codigo type varchar(40)");
        for(String[] type:new String[][]{{"COMPRA_ENTRADA","Recepción de compra","entrada"},{"VENTA_SALIDA","Despacho de venta","salida"},{"TRANSFERENCIA_SALIDA","Transferencia de salida","salida"},{"TRANSFERENCIA_ENTRADA","Transferencia de entrada","entrada"},{"PRODUCCION_CONSUMO","Consumo de producción","salida"},{"PRODUCCION_ENTRADA","Ingreso de producción","entrada"},{"EXTRACCION_ENTRADA","Ingreso de extracción","entrada"},{"AJUSTE_ENTRADA","Ajuste de entrada","entrada"},{"AJUSTE_SALIDA","Ajuste de salida","salida"},{"DEVOLUCION_VENTA_ENTRADA","Devolución de venta","entrada"},{"DEVOLUCION_COMPRA_SALIDA","Devolución de compra","salida"}}) {
            var existing=db.queryForList("select naturaleza from inventario.tipos_movimiento_inventario where upper(codigo)=?",String.class,type[0]);
            if(existing.isEmpty())insert("inventario.tipos_movimiento_inventario","codigo,nombre,naturaleza",(Object[])type);
            else if(existing.stream().anyMatch(nature->!nature.equalsIgnoreCase(type[2])))throw new IllegalStateException("Naturaleza incompatible para "+type[0]);
        }
        if(db.queryForObject("select count(*) from general.almacenes where codigo in ('PLANTA-CHILCA','CANTERA-CHILCA','DESPACHO-SUR')",Integer.class)>0)throw new IllegalStateException("Los almacenes de esta carga ya existen. No se duplicarán ni se modificarán.");
        var companies=db.queryForList("select id from general.empresas where activo=true order by id limit 1",Long.class);
        company=companies.isEmpty()?insert("general.empresas","ruc,razon_social,nombre_comercial,direccion_fiscal,email",
                ruc(1),"Bulcartech Demostracion SAC","Bulcartech Demo","Av. Industrial 120, Chilca","demo@example.com"):companies.getFirst();
        warehouses.add(insert("general.almacenes","empresa_id,codigo,nombre,direccion",company,"PLANTA-CHILCA","Planta de bloques de Chilca","Carretera Panamericana Sur km 64, Chilca"));
        warehouses.add(insert("general.almacenes","empresa_id,codigo,nombre,direccion",company,"CANTERA-CHILCA","Patio de agregados de Chilca","Quebrada Las Salinas, Chilca"));
        warehouses.add(insert("general.almacenes","empresa_id,codigo,nombre,direccion",company,"DESPACHO-SUR","Almacén de despacho sur","Av. Industrial 480, Chilca"));
        long und=unit("UND","Unidad"),m3=unit("M3","Metro cúbico"),lt=unit("LT","Litro"),gal=unit("GAL","Galón");
        long blocks=category("Bloques vibrocompactados","producto_terminado"),aggregates=category("Agregados para concreto","agregado"),raw=category("Cementantes","materia_prima"),supplies=category("Aditivos y combustibles","insumo");
        product("BLQ-V12-2026","Bloque de concreto de 12 cm",blocks,und);product("BLQ-V14-2026","Bloque de concreto de 14 cm",blocks,und);product("BLQ-V19-2026","Bloque de concreto de 19 cm",blocks,und);
        product("AGR-AG-2026","Arena gruesa lavada",aggregates,m3);product("AGR-AF-2026","Arena fina zarandeada",aggregates,m3);product("AGR-PC-2026","Piedra chancada de media pulgada",aggregates,m3);
        product("CEM-I-2026","Cemento Portland tipo I, bolsa de 42.5 kg",raw,und);product("ADI-PL-2026","Aditivo plastificante para concreto",supplies,lt);product("COM-DB5-2026","Diésel B5 para maquinaria",supplies,gal);
        String[] clientNames={"Constructora Valle Claro SAC","Edificaciones Costa del Sur SAC","Inversiones Los Sauces EIRL","Servicios Urbanos Horizonte SAC","Obras Civiles Piedra Azul SAC","Ferretería El Pórtico EIRL","Desarrollos Las Lomas SAC","Contratistas Alameda SAC"};
        for(int i=0;i<clientNames.length;i++){long p=person(clientNames[i],ruc(100+i),true,100+i);customers.add(insert("terceros.clientes","persona_id,codigo_cliente",p,"CLI-CS-"+(101+i)));}
        for(int i=0;i<4;i++){String[] names={"Mariela Rojas Cárdenas","Javier Salazar Huamán","Lucía Paredes Medina","Ricardo Torres Quispe"};long p=person(names[i],String.valueOf(91873001+i),false,120+i);customers.add(insert("terceros.clientes","persona_id,codigo_cliente",p,"CLI-CS-"+(109+i)));}
        String[] providerNames={"Distribuidora Cementera del Litoral SAC","Químicos para Concreto del Sur SAC","Combustibles Ruta Sur EIRL","Transportes Quebrada Verde SAC","Talleres Mecánicos Las Dunas EIRL","Suministros Industriales Pórtico SAC"};
        for(int i=0;i<providerNames.length;i++)suppliers.add(insert("terceros.proveedores","persona_id,categoria",person(providerNames[i],ruc(200+i),true,200+i),new String[]{"Cemento","Aditivos","Combustibles","Transporte","Mantenimiento","Suministros"}[i]));
        String[] names={"Patricia Medina Rojas","Carlos Huamán Salas","Elena Vargas Soto","Miguel Quispe Ramos","Rosa Cárdenas León","Diego Paredes Ruiz","Andrea Torres Núñez","Luis Salazar Peña"};
        String[] roles={"Secretaría comercial","Jefatura de almacén","Encargatura de planta","Operación de cantera","Administración","Operación de maquinaria","Ventas","Ayudante de producción"};
        for(int i=0;i<names.length;i++){long role=insert("rrhh.cargos","nombre,sueldo_referencial",roles[i],n(String.valueOf(1700+i*180)));employees.add(insert("terceros.empleados","persona_id,cargo_id,fecha_ingreso,tipo_contrato,sueldo_base",person(names[i],String.valueOf(91874001+i),false,300+i),role,today.minusMonths(8+i),"planilla",n(String.valueOf(1700+i*180))));}
        quarry=insert("general.canteras","nombre,ubicacion","Cantera Las Salinas","Quebrada Las Salinas, distrito de Chilca, Cañete");
        long type=insert("maquinaria.tipos_maquina","nombre","Cargador frontal para agregados");
        machine=insert("maquinaria.maquinas","codigo,tipo_maquina_id,marca,modelo,anio_fabricacion,horometro_actual,fecha_adquisicion","CF-CH-026",type,"Caterpillar","950 GC",2021,n("2840.50"),today.minusYears(3));
        long second=insert("maquinaria.tipos_maquina","nombre","Vibrocompactadora de bloques");
        insert("maquinaria.maquinas","codigo,tipo_maquina_id,marca,modelo,anio_fabricacion,horometro_actual,fecha_adquisicion","VB-CH-026",second,"Prensoland","Compacta",2022,n("1960.00"),today.minusYears(2));
        accounts.add(insert("finanzas.cuentas_financieras","tipo,nombre,almacen_id,moneda","banco","Cuenta operativa de planta",warehouses.get(0),"PEN"));
        accounts.add(insert("finanzas.cuentas_financieras","tipo,nombre,almacen_id,moneda","caja","Caja de despacho sur",warehouses.get(2),"PEN"));
        accounts.add(insert("finanzas.cuentas_financieras","tipo,nombre,almacen_id,moneda","caja","Caja de cantera Las Salinas",warehouses.get(1),"PEN"));
        for(int i=0;i<accounts.size();i++){var form=new MovimientoManualForm();form.setCuentaFinancieraId(accounts.get(i));form.setAlmacenId(warehouses.get(i==0?0:i==1?2:1));form.setTipoMovimiento("ingreso");form.setConcepto("Aporte de capital de trabajo");form.setFecha(today.minusDays(29));form.setMonto(n(i==0?"150000.00":i==1?"12000.00":"8000.00"));context.getBean(FinanzasService.class).registrarManual(valid(form));}
    }
    CompraItemForm purchaseLine(String code,String quantity,String price){var f=new CompraItemForm();f.setProductoId(products.get(code));f.setCantidad(n(quantity));f.setPrecioFinalUnitario(n(price));return f;}
    void purchases() {
        var service=context.getBean(CompraService.class);
        for(int i=0;i<10;i++){
            var f=new CompraForm();int provider=i%3;f.setProveedorId(suppliers.get(provider));f.setAlmacenId(warehouses.get(0));f.setCompradorId(employees.get(4));f.setFecha(today.minusDays(27-i));f.setTipoDocumento("FACTURA");f.setSerieDocumento("F026");f.setNumeroDocumento(String.valueOf(73001+i));f.setFormaPago(i%3==1?"credito":"contado");f.setObservaciones("Abastecimiento de materiales para producción y mantenimiento de planta");
            f.setDetalles(List.of(provider==0?purchaseLine("CEM-I-2026",i==0?"900":"250","31.50"):provider==1?purchaseLine("ADI-PL-2026","180","8.40"):purchaseLine("COM-DB5-2026","120","15.80")));
            service.create(valid(f));long id=db.queryForObject("select id from comercial.compras where proveedor_id=? and numero_documento=?",Long.class,f.getProveedorId(),f.getNumeroDocumento());
            if(i<6){var receipt=new RecepcionCompraForm();receipt.setCuentaFinancieraId(accounts.get(0));receipt.setFechaVencimiento(f.getFecha().plusDays(30));service.receive(id,valid(receipt));}
            else if(i==9)service.cancel(id);
            record("Compra",id,i<6?"recibida":i==9?"anulada":"pendiente","select codigo from comercial.compras where id=?");
        }
    }
    TransferForm transfer(long from,long to,String code,String quantity,String note){var f=new TransferForm();f.setAlmacenOrigenId(from);f.setAlmacenDestinoId(to);f.setObservaciones(note);var line=new TransferItemForm();line.setProductoId(products.get(code));line.setCantidad(n(quantity));f.setDetalles(List.of(line));return valid(f);}
    void operations() {
        var extraction=context.getBean(ExtraccionService.class);
        for(int i=0;i<9;i++){var f=new ExtraccionForm();f.setCanteraId(quarry);f.setAlmacenDestinoId(warehouses.get(1));f.setOperadorId(employees.get(3));f.setMaquinaId(machine);f.setFecha(today.minusDays(23-i*2));f.setObservaciones("Clasificación y acopio de agregados para despacho y producción");var lines=new ArrayList<ExtraccionDetalleForm>();for(String code:List.of("AGR-AG-2026","AGR-AF-2026","AGR-PC-2026")){var line=new ExtraccionDetalleForm();line.setProductoId(products.get(code));line.setCantidad(n(String.valueOf(28+i)));lines.add(line);}f.setDetalles(lines);extraction.create(valid(f));}
        var transfers=context.getBean(TransferenciaService.class);
        for(String code:List.of("AGR-AG-2026","AGR-PC-2026")){var created=transfers.create(transfer(warehouses.get(1),warehouses.get(0),code,"100","Reposición de agregados para mezcla de bloques"));transfers.complete(created.getId());record("Transferencia",created.getId(),"completada",null);}
        var production=context.getBean(ProduccionService.class);
        for(int i=0;i<12;i++){var f=new ProduccionForm();f.setAlmacenId(warehouses.get(0));f.setResponsableId(employees.get(2));f.setFecha(today.minusDays(19-i));f.setHoras(n(i%2==0?"7.50":"8.00"));f.setProductoId(products.get(new String[]{"BLQ-V12-2026","BLQ-V14-2026","BLQ-V19-2026"}[i%3]));f.setCantidadBuena(420+i*12);f.setCantidadRechazada(6+i%4);f.setMotivoRechazo("Fisuras y bordes incompletos detectados al desmolde");f.setObservaciones("Jornada de fabricación y clasificación para curado");var lines=new ArrayList<ConsumoForm>();for(String[] v:new String[][]{{"CEM-I-2026","18"},{"AGR-AG-2026","3.500"},{"AGR-PC-2026","2.800"},{"ADI-PL-2026","2.500"}}){var line=new ConsumoForm();line.setProductoId(products.get(v[0]));line.setCantidad(n(v[1]));lines.add(line);}f.setConsumos(lines);production.create(valid(f));}
        for(String code:List.of("BLQ-V12-2026","BLQ-V14-2026","BLQ-V19-2026")){var created=transfers.create(transfer(warehouses.get(0),warehouses.get(2),code,"350","Reposición del almacén de despacho"));transfers.complete(created.getId());}
        var pending=transfers.create(transfer(warehouses.get(0),warehouses.get(2),"BLQ-V14-2026","180","Pedido de reposición pendiente de despacho"));record("Transferencia",pending.getId(),"pendiente",null);
        var cancelled=transfers.create(transfer(warehouses.get(1),warehouses.get(0),"AGR-AF-2026","10","Requerimiento de mezcla reprogramado"));transfers.cancel(cancelled.getId());
    }
    void sales() {
        var service=context.getBean(VentaService.class);
        for(int i=0;i<14;i++){var f=new VentaForm();f.setClienteId(customers.get(i%customers.size()));f.setAlmacenId(warehouses.get(0));f.setVendedorId(employees.get(6));f.setFecha(today.minusDays(7-i%8));f.setTipoDocumento(i%customers.size()<8?"FACTURA":"BOLETA");f.setSerieDocumento(i%customers.size()<8?"F027":"B027");f.setNumeroDocumento(String.valueOf(84001+i));f.setFormaPago(i%3==0?"credito":"contado");f.setGuardarPendiente(i>=9);f.setCuentaFinancieraId(accounts.get(0));f.setFechaVencimiento(f.getFecha().plusDays(i==0?5:30));f.setObservaciones("Suministro para obra de albañilería en el corredor sur");var line=new VentaItemForm();line.setProductoId(products.get(new String[]{"BLQ-V12-2026","BLQ-V14-2026","BLQ-V19-2026"}[i%3]));line.setCantidad(n(String.valueOf(80+i*5)));line.setPrecioFinalUnitario(n(new String[]{"2.40","2.80","3.60"}[i%3]));f.setDetalles(List.of(line));long id=service.create(valid(f));if(i==13)service.cancel(id);record("Venta",id,i<9?"confirmada":i==13?"anulada":"pendiente","select codigo from comercial.ventas where id=?");}

        var f=new VentaForm();f.setClienteId(customers.get(2));f.setAlmacenId(warehouses.get(1));f.setVendedorId(employees.get(0));f.setFecha(today);f.setGuardarPendiente(true);f.setTipoDocumento("FACTURA");f.setSerieDocumento("F027");f.setNumeroDocumento("84020");var line=new VentaItemForm();line.setProductoId(products.get("AGR-AG-2026"));line.setCantidad(n("12.500"));line.setPrecioFinalUnitario(n("58.00"));f.setDetalles(List.of(line));long id=service.create(valid(f));record("Venta",id,"pendiente","select codigo from comercial.ventas where id=?");
    }
    void expensesAndBalances() {
        var expenses=context.getBean(GastoService.class);var finance=context.getBean(FinanzasService.class);
        long freight=insert("finanzas.categorias_gasto","nombre,tipo","Fletes y distribución de materiales","administrativo"),maintenance=insert("finanzas.categorias_gasto","nombre,tipo","Mantenimiento de equipos de planta","maquinaria");
        for(int i=0;i<7;i++){var f=new GastoForm();f.setAlmacenId(warehouses.get(0));f.setResponsableId(employees.get(4));f.setProveedorId(suppliers.get(i%2==0?3:4));f.setCategoriaGastoId(i%2==0?freight:maintenance);f.setFecha(today.minusDays(6-i));f.setTipoDocumento("FACTURA");f.setNumeroDocumento(String.valueOf(95001+i));f.setFormaPago(i%2==0?"contado":"credito");f.setGuardarPendiente(i>=5);f.setCuentaFinancieraId(accounts.get(0));f.setFechaVencimiento(f.getFecha().plusDays(20));f.setObservaciones(i%2==0?"Traslado de materiales y reparto a obra":"Servicio preventivo de equipo de producción");var line=new GastoItemForm();line.setDescripcion(i%2==0?"Servicio de transporte local":"Revisión y lubricación de equipo");line.setCantidad(BigDecimal.ONE);line.setImporteTotalLinea(n(String.valueOf(280+i*45)+".00"));f.setDetalles(List.of(line));long id=expenses.create(valid(f));record("Gasto",id,i>=5?"pendiente":"confirmado","select codigo from finanzas.gastos where id=?");}
        for(var row:db.queryForList("select c.id,c.monto_total from finanzas.cuentas_por_cobrar c join comercial.ventas v on v.id=c.venta_id where v.almacen_id=? order by c.id",warehouses.get(0))){var f=new PagoCuentaPorCobrarForm();f.setCuentaFinancieraId(accounts.get(0));f.setFecha(today);f.setMonto(((BigDecimal)row.get("monto_total")).divide(n("2"),2,java.math.RoundingMode.HALF_UP));finance.cobrar(((Number)row.get("id")).longValue(),valid(f));break;}
        for(var row:db.queryForList("select c.id,c.monto_total from finanzas.cuentas_por_pagar c join comercial.compras p on p.id=c.compra_id where p.almacen_destino_id=? order by c.id",warehouses.get(0))){var f=new PagoCuentaPorPagarForm();f.setCuentaFinancieraId(accounts.get(0));f.setFecha(today);f.setMonto(((BigDecimal)row.get("monto_total")).divide(n("3"),2,java.math.RoundingMode.HALF_UP));finance.pagar(((Number)row.get("id")).longValue(),valid(f));break;}
        var transfer=new TransferenciaFinancieraForm();transfer.setCuentaOrigenId(accounts.get(0));transfer.setCuentaDestinoId(accounts.get(1));transfer.setAlmacenId(warehouses.get(2));transfer.setMonto(n("2500.00"));transfer.setFecha(today);transfer.setObservaciones("Reposición de fondos para gastos de despacho");finance.transferir(valid(transfer));
    }
    void returns() {
        long sale=db.queryForObject("select id from comercial.ventas where almacen_id=? and numero_documento='84002'",Long.class,warehouses.get(0));
        var f=new DevolucionVentaForm();f.setVentaId(sale);f.setFecha(today);f.setMotivo("Unidades con bordes dañados durante la descarga");f.setCuentaFinancieraId(accounts.get(0));var line=new DevolucionVentaItemForm();line.setVentaDetalleId(db.queryForObject("select id from comercial.venta_detalle where venta_id=? order by id limit 1",Long.class,sale));line.setCantidad(n("5"));f.setDetalles(List.of(line));context.getBean(DevolucionVentaService.class).create(valid(f));
        long purchase=db.queryForObject("select id from comercial.compras where almacen_destino_id=? and numero_documento='73001'",Long.class,warehouses.get(0));
        var p=new DevolucionCompraForm();p.setCompraId(purchase);p.setFecha(today);p.setMotivo("Bolsas de cemento con empaque deteriorado");p.setCuentaFinancieraId(accounts.get(0));var pl=new DevolucionCompraItemForm();pl.setCompraDetalleId(db.queryForObject("select id from comercial.compra_detalle where compra_id=? order by id limit 1",Long.class,purchase));pl.setCantidad(n("8"));p.setDetalles(List.of(pl));context.getBean(DevolucionCompraService.class).create(valid(p));
    }
    void adjustments() {
        for(int i=0;i<2;i++){var f=new AjusteForm();f.setAlmacenId(warehouses.get(0));f.setMotivo(i==0?"Rotura de bloques durante manipulación interna":"Diferencia favorable en conteo de bolsas de cemento");var line=new AjusteItemForm();line.setProductoId(products.get(i==0?"BLQ-V12-2026":"CEM-I-2026"));line.setNaturaleza(i==0?"salida":"entrada");line.setCantidad(n(i==0?"4":"2"));f.setDetalles(List.of(line));context.getBean(AjusteInventarioService.class).create(valid(f));}
        // Tambien dejar existencias de ejemplo en los productos del catalogo inicial.
        var opening=new AjusteForm();opening.setAlmacenId(warehouses.get(0));opening.setMotivo("Existencias iniciales de demostracion del catalogo local");
        var openingLines=new ArrayList<AjusteItemForm>();
        for(String[] item:new String[][]{{"B-AD","1500"},{"B-10","1200"},{"B-12","1000"},{"A01","80"}}) {
            var ids=db.queryForList("select id from inventario.productos where upper(codigo)=? and activo=true",Long.class,item[0]);
            if(ids.isEmpty())continue;
            var line=new AjusteItemForm();line.setProductoId(ids.getFirst());line.setNaturaleza("entrada");line.setCantidad(n(item[1]));openingLines.add(line);
        }
        if(!openingLines.isEmpty()){opening.setDetalles(openingLines);context.getBean(AjusteInventarioService.class).create(valid(opening));}
    }
    void check() {
        String ids=warehouses.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(","));
        int bad=db.queryForObject("select count(*) from inventario.stock_almacen s where s.almacen_id in ("+ids+") and (s.cantidad<0 or s.cantidad<>coalesce((select sum(case when t.naturaleza='entrada' then k.cantidad else -k.cantidad end) from inventario.kardex_inventario k join inventario.tipos_movimiento_inventario t on t.id=k.tipo_movimiento_id where k.almacen_id=s.almacen_id and k.producto_id=s.producto_id),0))",Integer.class);
        if(bad!=0)throw new IllegalStateException("Existencias y Kardex no coinciden");
        for(long account:accounts){int errors=db.queryForObject("select count(*) from finanzas.cuentas_financieras c where c.id=? and (c.saldo_actual<0 or c.saldo_actual<>coalesce((select sum(case when m.tipo_movimiento='ingreso' then m.monto else -m.monto end) from finanzas.movimientos_caja_bancos m where m.cuenta_financiera_id=c.id),0))",Integer.class,account);if(errors!=0)throw new IllegalStateException("Saldo financiero inconsistente");}
        System.out.println("VALIDACION: stock, Kardex y saldos financieros coinciden.");
    }
    public static void main(String[] args) throws Exception {
        System.setProperty("spring.devtools.restart.enabled","false");
        boolean apply=Arrays.asList(args).contains("--aplicar");
        try(var context=SpringApplication.run(WebApplication.class,"--server.port=0","--dashboard.resumen.enabled=false","--spring.devtools.restart.enabled=false","--spring.datasource.hikari.data-source-properties.prepareThreshold=0","--logging.level.root=WARN","--logging.level.org.springframework=WARN","--logging.level.org.hibernate.SQL=OFF","--debug=false")){
            String url=context.getEnvironment().getProperty("spring.datasource.url", "");
            if(!url.matches("jdbc:postgresql://(?:localhost|127\\.0\\.0\\.1):5432/bulcartech(?:\\?.*)?"))
                throw new IllegalStateException("Este cargador de demostracion solo puede ejecutarse en PostgreSQL local:5432/bulcartech");
            var loader=new CargarOperaciones(context);long user=loader.db.queryForObject("select id from seguridad.usuarios where activo=true and username='admin'",Long.class);
            var principal=new AuthenticatedUser(user,"admin","","DEVELOPER",true);SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(principal,null,principal.getAuthorities()));
            var transaction=new TransactionTemplate(context.getBean(PlatformTransactionManager.class));
            transaction.executeWithoutResult(status->{loader.masters();System.out.println("MAESTROS PREPARADOS");loader.purchases();System.out.println("COMPRAS PREPARADAS");loader.operations();System.out.println("EXTRACCIÓN Y PRODUCCIÓN PREPARADAS");loader.sales();System.out.println("VENTAS PREPARADAS");loader.expensesAndBalances();loader.returns();loader.adjustments();context.getBean(com.bulcartech.web.repositories.UserRepository.class).flush();loader.check();if(!apply)status.setRollbackOnly();});
            SecurityContextHolder.clearContext();
            if(apply){Files.createDirectories(Path.of(".datos-locales"));Files.writeString(Path.of(".datos-locales/operaciones-cargadas.tsv"),loader.report);System.out.println("CARGA CONFIRMADA: 3 almacenes, 9 productos operativos y el catalogo previo, 12 clientes, 6 proveedores, 8 empleados, 10 compras, 15 ventas, 12 producciones, 9 extracciones, 7 gastos y devoluciones.");}
            else System.out.println("VERIFICACION COMPLETA: transacción revertida; no se guardaron operaciones.");
        }
    }
}
