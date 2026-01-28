#
# Package stage
#
FROM openjdk:17-jdk-slim
WORKDIR /app

# Install necessary packages and clean up
RUN apt-get update && apt-get install -y wget && rm -rf /var/lib/apt/lists/*

# Create a non-root user
RUN groupadd -r com3t && useradd -r -g com3t com3t

RUN mkdir /app/com3t
COPY target/com3t-3.6.19.jar com3t/com3t.jar
COPY src/main/docker/init.sh /app/init.sh
RUN chmod +x /app/init.sh

# Create directory for the volume and set permissions
RUN mkdir -p /app/universal-sentence-encoder-4-java && chown -R com3t:com3t /app

VOLUME /app/universal-sentence-encoder-4-java/

EXPOSE 8081
EXPOSE 9010

# Switch to non-root user
USER com3t

ENTRYPOINT ["/app/init.sh"]
