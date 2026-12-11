# Cambios realizados

Para implementar las nuevas funcionalidades solo se modificaron las clases **`Ventana.java`** y **`Pista.java`**.

## `Ventana.java`

- **Figura de cohete:** Se reemplazó `Rectangle` y `fillRect` por `Polygon` con el método `crearCohete()`, usado tanto para dibujar (`fillPolygon`) como para detectar el mouse (`cohete.contains(mouse)`).
- **Salto con clic del mouse:** Se agregó `mousePressed` en el lienzo junto a un `Map` de saltos (`saltos`) y los métodos `saltarConClick()`, `iniciarSalto()` y `actualizarSaltos()`, que animan el salto vertical con gravedad dentro del `Timer`.
- **Pausa con tecla `Enter`:** Se registró `KeyEvent.VK_ENTER` usando `InputMap` y `ActionMap` para alternar la pausa de la carrera, detener los saltos mientras está pausada y mostrar `PAUSADO` en pantalla.

## `Pista.java`

- **Estado de pausa general:** Se agregó la bandera `pausada` y los métodos sincronizados `alternarPausa()` y `pausada()`.
- **Control en la carrera:** En `avanzar()` se verifica si `pausada` está activo para detener el avance de todos los hilos sin cerrarlos; en `clonar()` se bloquea la clonación en pausa y en `reiniciar()` se vuelve a poner `pausada = false`.
