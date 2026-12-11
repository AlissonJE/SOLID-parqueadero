# Refactorización con SOLID: parqueadero El Parque

Sistema en Java (sin frameworks) que registra entradas y salidas de carros, motos y bicicletas, calcula el valor, recibe pagos, imprime tiquetes, notifica por correo, cierra la caja y genera un reporte. El código base funcionaba pero estaba mal diseñado; se refactorizó sin cambiar su salida y luego se le agregaron camionetas y pagos por Daviplata.

## Cómo ejecutar

```bash
javac -d out $(find src -name "*.java")
java -cp out parqueadero.app.Main
```

## Parte 1. Análisis de violaciones SOLID

| Principio | Clase y método | Problema identificado | Cambio futuro que se vuelve difícil |
|-----------|----------------|-----------------------|-------------------------------------|
| SRP | `ParqueaderoService` (toda la clase, en especial `registrarSalida`) | Una sola clase valida cupos, calcula tarifas y descuentos, procesa pagos, imprime tiquetes, envía correos, lleva los totales de caja y genera el reporte: más de seis razones para cambiar. | Cambiar el formato del tiquete, la regla de cobro por fracción o el reporte obliga a editar la misma clase donde está la lógica de pagos, con riesgo de dañar algo que ya funcionaba. |
| OCP | `ParqueaderoService.registrarEntrada` (`switch` de cupos) y `registrarSalida` (`if/else` de tarifas y `switch` de `medioPago`) | Cada tipo de vehículo y cada medio de pago está escrito en condicionales; el recargo, la referencia y el total de cada medio también. | Agregar camionetas o Daviplata obliga a modificar varios métodos que ya funcionaban. |
| OCP | `ParqueaderoService.cerrarCaja` y `generarReporteMensual` | Hay un campo por medio de pago (`totalEfectivo`, `totalTarjeta`, `totalNequi`) y un contador por tipo de vehículo. | Cada medio de pago o tipo de vehículo nuevo exige agregar campos, líneas de impresión y contadores en estos métodos. |
| LSP | `Bicicleta.getPlaca` | Lanza `UnsupportedOperationException` aunque `Vehiculo` promete tener placa. | Todo código que reciba un `Vehiculo` debe preguntar `instanceof Bicicleta` antes de usarlo (como hacía `registrarEntrada`). |
| LSP | `ClienteMensualidad.pagar` | Lanza `UnsupportedOperationException` aunque `Cliente` promete poder pagar. | `registrarSalida` necesita `instanceof ClienteMensualidad` para evitar el error; cada tipo de cliente nuevo repetiría el parche. |
| ISP | `OperacionesParqueadero` (`Taquillero.cerrarCaja`, `Taquillero.generarReporteMensual`, `Taquillero.enviarCorreoPromocional`, `Administrador.registrarEntrada`, `Administrador.registrarSalida`) | Interfaz demasiado grande: cada rol implementa métodos que no le corresponden, con excepciones o cuerpos vacíos. | Crear un rol nuevo (por ejemplo, un auditor) obligaría a implementar o falsear métodos que no usa; el tipo promete cosas que el rol no puede hacer. |
| DIP | `ParqueaderoService` (atributos con `new RepositorioMemoria()` y `new NotificadorCorreo()`); `Taquillero` y `Administrador` (dependen de `ParqueaderoService` concreto) | El módulo de alto nivel crea y depende de implementaciones concretas. | Cambiar a una base de datos, enviar por SMS o WhatsApp, o probar con dobles obliga a editar el servicio. |

## Parte 2. Cambios realizados (un commit por etapa)

1. **LSP.** `Vehiculo` expone `getIdentificador()` (placa o ficha) y `Bicicleta` ya no lanza excepción. `ClienteMensualidad` hereda `pagar`: su valor es 0, así que acumular 0 es correcto y desaparece el `instanceof` que evitaba el pago.
2. **ISP.** `OperacionesParqueadero` se divide en `OperacionesTaquilla` (entrada y salida) y `OperacionesAdministracion` (cierre de caja, reporte y promoción). Cada rol implementa solo lo suyo y ya no hay métodos vacíos ni excepciones.
3. **DIP.** Se crean las interfaces `RepositorioRegistros` y `Notificador`. El servicio las recibe por constructor y `Main` es el único lugar que hace `new` de las implementaciones. Los roles dependen de las interfaces de operaciones.
4. **OCP (vehículos y clientes).** `TipoVehiculo` (con `TipoCarro`, `TipoMoto`, `TipoBicicleta`) encapsula nombre, cupos, tarifa y etiqueta del reporte; `Vehiculo` guarda su identificador y su tipo. `Cliente`, `ClienteEstudiante` y `ClienteMensualidad` redefinen el descuento y el texto del valor. Desaparecen los `switch`, `if/else` e `instanceof` sobre tipos de vehículo y de cliente.
5. **OCP (medios de pago).** `MedioPago` (con `MedioEfectivo`, `MedioTarjeta`, `MedioNequi`) encapsula recargo y referencia. Los totales de caja se llevan por medio y el cierre recorre los medios registrados.
6. **SRP.** `ParqueaderoService` conserva solo la orquestación de entrada y salida. Se extraen `CalculadoraTarifa`, `Caja`, `Impresor`/`ImpresorConsola`, `ReporteMensual` y `CampanaPromocional`.

Decisiones de diseño:

- La rama "Tipo de vehiculo no soportado" desapareció porque ya no puede existir un `Vehiculo` sin `TipoVehiculo`.
- Las líneas de caja y reporte conservan la alineación original con `String.format("%-9s %s", ...)` y `%-11s`.
- Los únicos `new` fuera de `Main` crean estructuras internas (colecciones) y la entidad `Registro`, que no son dependencias intercambiables.
- `Administrador` depende de `Caja`, `ReporteMensual` y `CampanaPromocional`, que son reglas del negocio y no detalles de infraestructura; la infraestructura (repositorio, notificador, impresora) sí está detrás de interfaces.

## Parte 3. Extensión

- **Camioneta:** nueva clase `TipoCamioneta` (placa, $5.000 por hora o fracción, 1 cupo, línea `Camionetas:` en el reporte).
- **Daviplata:** nueva clase `MedioDaviplata` (sin recargo, referencia `DAVIPLATA-` con consecutivo desde 2001, línea `Daviplata:` en el cierre de caja).
- Solo se modificó `Main` (donde se arma la aplicación) para registrar ambas clases y agregar al escenario la entrada y salida de la camioneta `JKL321` de Jorge Perez. No se agregó ningún condicional ni se modificó ningún método existente, lo que confirma que la refactorización de la Parte 2 quedó bien hecha.

## Verificación

- Salida de la Parte 2 idéntica a `salida-esperada.txt`.
- Ninguna clase lanza `UnsupportedOperationException`.
- No quedan comprobaciones `instanceof`.
- Solo `Main` crea con `new` las dependencias de la aplicación.
- Parte 3: tiquete de la camioneta con `$15.000` y `DAVIPLATA-2001`; cierre de caja con `Daviplata: $15.000` y total `$30.654`; reporte con `Camionetas: 1` e ingresos `$30.654`.