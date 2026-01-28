package com.senolys.com3t.container;

import com.senolys.com3t.Com3tApplication;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.UploadObjectArgs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.support.TestPropertySourceUtils;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.elasticsearch.ElasticsearchContainer;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.io.IOException;

@SpringBootTest(classes = Com3tApplication.class)
@ContextConfiguration(initializers = AbstractContainerBaseTest.DockerDataSourceInitializer.class)
@Testcontainers
public class AbstractContainerBaseTest {
    private static final Logger LOG = LoggerFactory.getLogger(AbstractContainerBaseTest.class);

    private static final ElasticsearchContainer elasticsearchContainer = new ElasticsearchContainer(
            DockerImageName.parse("docker.elastic.co/elasticsearch/elasticsearch:8.10.1")
    )
            .withEnv("discovery.type", "single-node")
            .withEnv("xpack.security.enabled", "false");

    protected static MinIOContainer minIOContainer = new MinIOContainer("minio/minio");

    private static final String TEST_BUCKET_NAME = "com3t";
    private static final String SOURCE_FILE_NAME = "/data/MetadataRepositoryFields.json";
    private static final String SAMPLE_SOURCE_FILE_NAME = "/data/sample.raw";
    private static final String TEST_FILE_NAME = "MetadataRepositoryFields.json";
    private static final String SAMPLE_TEST_FILE_NAME = "sample.raw";

    static {
        try {
            elasticsearchContainer.start();
            minIOContainer.start();

            // Create index for Elasticsearch
            createElasticIndex();

            // Initialize MinIO
            initializeMinio();

            LOG.info("Elasticsearch and MinIO initialized");

        } catch (final Throwable t) {
            LOG.error("Test initialization error", t);
            throw new RuntimeException("Unexpected error during test initialization", t);
        }
    }

    private static void initializeMinio() {
        try {
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(minIOContainer.getS3URL())
                    .credentials(minIOContainer.getUserName(), minIOContainer.getPassword())
                    .build();

            // Créer un bucket s'il n'existe pas
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(TEST_BUCKET_NAME).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(TEST_BUCKET_NAME).build());
            }

            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource resource = resolver.getResource(SOURCE_FILE_NAME);
            String data = resource.getFile().getAbsolutePath();

            // Uploader le fichier dans le bucket
            minioClient.uploadObject(
                    UploadObjectArgs.builder()
                            .bucket(TEST_BUCKET_NAME)
                            .object(TEST_FILE_NAME)
                            .filename(data)
                            .build());
             resource = resolver.getResource(SAMPLE_SOURCE_FILE_NAME);
            data = resource.getFile().getAbsolutePath();
            // Uploader le fichier dans le bucket
            minioClient.uploadObject(
                    UploadObjectArgs.builder()
                            .bucket(TEST_BUCKET_NAME)
                            .object(SAMPLE_TEST_FILE_NAME)
                            .filename(data)
                            .build());
            LOG.info("MinIO initialized with test bucket and file");

        } catch (Exception e) {
            LOG.error("Failed to initialize MinIO", e);
            throw new RuntimeException("Failed to initialize MinIO", e);
        }
    }

    private static void createElasticIndex() {
        try {
            // execute the following commands to create the necessary indices in Elasticsearch:
            elasticsearchContainer.execInContainer("sh", "-c", "curl -X PUT localhost:9200/equivalence_index");
            elasticsearchContainer.execInContainer("sh", "-c", "curl -X PUT localhost:9200/elasticrecordindex");
            elasticsearchContainer.execInContainer("sh", "-c", "curl -X PUT localhost:9200/migration_object");
            elasticsearchContainer.execInContainer("sh", "-c", "curl -X PUT localhost:9200/elasticentityindex");

        } catch (IOException | InterruptedException e) {
            LOG.error("Test initialization error", e);
            throw new RuntimeException("Failed to initialize Elasticsearch container", e);
        }
    }

    public static class DockerDataSourceInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

        @Override
        public void initialize(final ConfigurableApplicationContext applicationContext) {
            LOG.info("com3t.elastic.url={}", elasticsearchContainer.getHttpHostAddress());
            TestPropertySourceUtils.addInlinedPropertiesToEnvironment(applicationContext,
                    "com3t.elastic.url=" + elasticsearchContainer.getHttpHostAddress(),
                    "com3t.minio.url=" + minIOContainer.getS3URL(),
                    "com3t.minio.access_key=" + minIOContainer.getUserName(),
                    "com3t.minio.secret_key=" + minIOContainer.getPassword()
            );
        }
    }
}
