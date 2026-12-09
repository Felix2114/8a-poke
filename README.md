# practica 8a

Programa de regresion multiple con los datos y la formula del intervalo de prediccion del 70 % del pdf.

## requisitos

- java 21
- maven 3
- un agente de jenkins con java, maven y bash disponibles

## ejecutar

Desde la carpeta `8a`:

```sh
mvn clean package
java -jar target/programa-8a-1.0-SNAPSHOT.jar
```

Sin argumentos se ejecutan las dos pruebas del pdf. Para elegir una prueba:

```sh
java -jar target/programa-8a-1.0-SNAPSHOT.jar 1
java -jar target/programa-8a-1.0-SNAPSHOT.jar 2
```

Para usar otra estimacion, indica la prueba y las lineas agregadas, reutilizadas y modificadas:

```sh
java -jar target/programa-8a-1.0-SNAPSHOT.jar 2 650 3000 155
```

Los resultados se muestran en consola y se guardan en `output/output8.txt` y en `output/prueba1.txt` o `output/prueba2.txt`.

## jenkins

Sube el contenido de `8a` a la raiz de un repositorio y crea un pipeline en jenkins. En la configuracion selecciona `pipeline script from scm`, indica la url y la rama del repositorio y usa `Jenkinsfile` como ruta del script. El agente debe ser compatible con la expresion de etiqueta `!windows` y tener java 21, maven y bash. El pipeline compila, ejecuta las pruebas, corre el programa y guarda el jar y los resultados como artefactos.
