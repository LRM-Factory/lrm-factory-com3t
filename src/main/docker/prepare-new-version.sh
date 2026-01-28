#!/bin/bash

NEWVERSION="${1:-$(grep -A1 com3t pom.xml|grep version|sed -e 's#.*<version>\(.*\)</version>#\1#')}"

echo "Using version '${NEWVERSION}'"

sed -i -e "/^COPY/s/com3t-.*\.jar /com3t-${NEWVERSION}\.jar /" src/main/docker/Dockerfile
sed -i -e '/<artifactId>com3t<\/artifactId>/,/<version>/ s#<version>.*</version>#<version>'${NEWVERSION}'</version>#' pom.xml
