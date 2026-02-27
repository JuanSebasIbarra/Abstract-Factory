# Demo Abstract Factory con Java Swing

Este proyecto demuestra el patrón Abstract Factory y añade una interfaz gráfica con Java Swing.

Resumen rápido
- Código fuente: `src/`
- Salida de compilación: `out/`
- Clase principal: `Main` (archivo `src/Main.java`) — ejecutable desde terminal.

Temas (factories)
- `kde` (por defecto) — tema claro
- `gnome` o `dark` — tema oscuro

Cómo compilar
```fish
mkdir -p out
javac -d out (find src -name '*.java')
```

Cómo ejecutar
- Tema por defecto (kde):
```fish
java -cp out Main
```
- Tema explícito:
```fish
java -cp out Main gnome
# o
java -cp out Main kde
```
- Usando variable de entorno (fish):
```fish
env GUI_THEME=gnome java -cp out Main
```

Notas
- En este demo, `Main.java` contiene implementaciones Swing de `Window`, `Button` y `GUIFactory` y funciona sin paquetes. Los archivos originales en `src/` con paquete `interfaces` permanecen en el proyecto pero no se usan por la demo Swing (puedes integrarlos si prefieres una organización por paquetes).
- Si quieres un `jar` ejecutable, puedes empaquetar el contenido de `out/` con:
```fish
jar cfe out/app.jar Main -C out .
java -jar out/app.jar gnome
```

Siguientes pasos sugeridos
- Mover las clases a paquetes (`app`, `gui`) para una estructura más limpia.
- Añadir tests no-GUI para las fábricas (comprobar tipos de instancia).
- Añadir más componentes y temas.

Si quieres, puedo:
- Reorganizar los archivos en paquetes y actualizar `Main`.
- Añadir un `run.fish` ya ejecutable y darle permisos desde aquí.
