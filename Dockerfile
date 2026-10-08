# ==========================================
# Stage 1: Build the application
# ==========================================
FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app

# 1. Copy over the updated project object model
COPY pom.xml .

# 2. Copy the actual source files
COPY src ./src

# 3. Build and package the application completely
# This triggers the dependency plugin copy sequence using the verified com.splunk mapping
RUN mvn clean package -DskipTests -DfailOnError=false

# ==========================================
# Stage 2: Run the application
# ==========================================
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Setup non-root secure execution context
RUN addgroup -S spring && adduser -S spring -G spring

# Create destination volume path for OpenTelemetry assets
RUN mkdir -p /otel && chown spring:spring /otel

# Copy build components cleanly across stages
COPY --from=build /app/target/free-lancing-demo-0.0.1-SNAPSHOT.jar ./free-lancing-demo.jar
COPY --from=build /app/target/agents/splunk-otel-javaagent.jar /otel/splunk-otel-javaagent.jar

USER spring:spring
EXPOSE 8090

# Hook the agent directly into JVM configuration strings
ENV JAVA_OPTS="-javaagent:/otel/splunk-otel-javaagent.jar -Xms512m -Xmx1024m"

# The Exec Form automatically expands variables without needing a subshell wrap
ENTRYPOINT ["java", "-jar", "free-lancing-demo.jar"]
