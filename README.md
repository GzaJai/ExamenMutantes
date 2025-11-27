
# ExamenMutantes – Guía Completa de Instalación y Ejecución

Este proyecto implementa la verificación de ADN mutante, almacenamiento en base de datos y obtención de estadísticas. Incluye una batería completa de **tests de integración**, y un **Dockerfile** capaz de ejecutar todos los tests automáticamente al iniciar el contenedor.

---

## 📦 Instalación del Proyecto

1. Clonar el repositorio:

```bash
   git clone https://github.com/GzaJai/ExamenMutantes
````

2. Entrar al directorio:

```bash
   cd ExamenMercado
```

---

## 🐳 Construir la Imagen Docker

El Dockerfile incluido ejecuta los tests automáticamente.

Para construir la imagen:

```bash
  docker build -t mutant-tests .
```

---

## ▶️ Ejecutar los Tests dentro del Contenedor

Para correr los tests:

```bash
  docker run --rm mutant-tests
```

El contenedor realizará:

* Descarga del Gradle Wrapper (solo la primera ejecución)
* Compilación del proyecto
* Ejecución de todos los tests
* Generación del reporte Jacoco

Si todo está correcto, verás:

```
BUILD SUCCESSFUL
```

Si algún test falla, el log mostrará el detalle del error.

---

## 📁 Acceder a los Reportes de Tests

Los reportes se generan dentro del contenedor en:

```
/app/build/reports/tests/test/index.html
```

Para copiarlos a tu máquina:

```bash
  docker run --name testrun mutant-tests
  docker cp testrun:/app/build/reports ./reports
  docker rm testrun
```

Quedarán exportados en la carpeta `./reports`.

---

## 🔧 Ejecutar Tests sin Docker (opcional)

Si querés correr todo localmente:

```bash
  ./gradlew test
```

---

## 📝 Requisitos

* Docker Desktop instalado y funcionando
* (Opcional) JDK 17 si querés ejecutar el proyecto fuera del contenedor

---

## 📌 Notas

* El contenedor **no inicia la aplicación**; su único propósito es **compilar y ejecutar los tests automáticamente**, tal como requiere la entrega.
* Si la app usa H2 en memoria, los tests pueden correr sin configuraciones adicionales.