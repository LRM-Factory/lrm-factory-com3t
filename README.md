# LRM Factory Com3t

## Build Com3t

### Pre-requisite

**Development environment**

You have to install JDK 17 and Maven.

**Elastic server**

A elastic server will be used during the run.

To start the elastic server:

```shell
docker-compose -f src\main\docker\elastic\docker-compose.yml up 
```

If it's the first time you start the server, you have to create the indexes in the database

```shell
curl -X PUT localhost:9200/equivalence_index
curl -X PUT localhost:9200/elasticrecordindex
curl -X PUT localhost:9200/migration_object
curl -X PUT localhost:9200/elasticentityindex
```
Or if you want to exec directly in the container:

```shell
docker exec -it elasticsearchdb-elasticsearchdb-1 curl -X PUT localhost:9200/equivalence_index
docker exec -it elasticsearchdb-elasticsearchdb-1 curl -X PUT localhost:9200/elasticrecordindex
docker exec -it elasticsearchdb-elasticsearchdb-1 curl -X PUT localhost:9200/migration_object
docker exec -it elasticsearchdb-elasticsearchdb-1 curl -X PUT localhost:9200/elasticentityindex
```
After creating the indexes, you can verify that they were created successfully:

```shell
curl -X GET "localhost:9200/_cat/indices?v"
```

**elasticsearchdb-elasticsearchdb-1** is the container name.

### Configure the security

Edit the properties files (application.properties, ...) and chanhe the default value for:

```properties
com3t.security.technical.code=YOUR_TECHNICAL_KEY
com3t.security.auth-api-value=YOUR_AUTH_API_KEY
```

Note: The api key must be set in the LRM Factory application.

### Build the com3t server

To build com3t, you have to type:

```shell
mvn package -Pdev
```

## Run Com3t locally

Optional: You have to build the application:

You can update the application version with the script:

```shell
 ./src/main/docker/prepare-new-version.sh [VERSION]
```

If you omit the version, it will be extract from the pom.xml. If the VERSION is defined, all files will be updated with the value.

```shell
mvn clean package -Pdev -DskipTests
```

Finaly, run:

```shell
java -Dspring.profiles.active=local -jar target\com3t-[VERSION].jar
```
If the elastic database was never initialized:

```shell
curl -X POST -H "COM3T-API-KEY=YOUR_AUTH_API_KEY"  localhost:8081/technical/update-mappings?code=YOUR_TECHNICAL_KEY 
```

Navigate to the url [http://localhost:8081/public/](http://localhost:8081/public/)

## FAQ

**Q. When I got an error during analyze, what is the cause?**
A. You perhaps forgot to initiliaze the elastic entities mapping. You have to delete the entities, when call the update-mapping url to create the mapping.

**Q. I want to edit the front end, how do I test it?**
A. You have to run the shell command:

```shell
npm run watch
```

When a file will be modified, the build will generate a new js.
