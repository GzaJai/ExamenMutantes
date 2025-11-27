FROM eclipse-temurin:17-jdk AS runner
WORKDIR /app

COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .
COPY src src

# Fix: normalizar saltos de línea si vienen en CRLF
RUN sed -i 's/\r$//' gradlew

# Dar permisos
RUN chmod +x gradlew

# Ejecutar tests cuando se corre el contenedor
CMD ["bash", "-c", "./gradlew test --no-daemon --stacktrace"]
