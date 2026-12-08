# Sistema-Gestion-Taller-Mecanico

Sistema de gestión de taller mecánico en Java (POO, Streams, JUnit 5, Java Swing y MySQL).
Integrantes: Nicolás Swennosen · Hugo Iturra · Jeison Rivas

## Cómo ejecutarlo
1. Ejecutar `schema.sql` en MySQL Workbench (crea `taller_mecanico_db` y sus 5 tablas).
2. Si tu MySQL tiene clave, escribirla en `src/main/java/com/taller/persistencia/ConexionMySQL.java` (constante `CLAVE`).
3. Abrir como proyecto Maven en IntelliJ y ejecutar `com.taller.Main`.
4. Pruebas: clic derecho en `src/test/java` → Run 'All Tests'.

## Paquetes
- `modelo`: Persona y Vehiculo (abstractas), Cliente, Mecanico, Auto, Moto, OrdenReparacion, DetalleServicio, Facturable, IRepositorio
- `excepciones`: PatenteInvalida, OrdenNoEncontrada, PresupuestoInvalido
- `persistencia`: conexión JDBC y DAO de Cliente, Vehiculo y Orden
- `servicio`: TallerService (lógica + Streams)
- `vista`: VentanaPrincipal (3 pestañas Swing)

## Relaciones
- Agregación: Cliente tiene Vehiculos (siguen existiendo si se borra el cliente).
- Composición: OrdenReparacion contiene DetalleServicio (se borran con la orden).
- Dependencia: TallerService recibe OrdenReparacion como parámetro.
