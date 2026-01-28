package com.senolys.com3t.storage.s3;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.senolys.com3t.service.util.FilePathUtil;
import io.minio.*;
import io.minio.errors.*;
import io.minio.messages.Item;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;

@Service
public class S3StorageService {

	public static final String METADATA_FILENAME = "MetadataRepositoryFields.json";
	public static final String MODEL_CASES_FILENAME = "ModelCases.json";

	@Value("${com3t.minio.url}")
	private String url;

	@Value("${com3t.minio.access_key}")
	private String accessKey;

	@Value("${com3t.minio.secret_key}")
	private String secretKey;

	private final Logger logger = LoggerFactory.getLogger(S3StorageService.class);


	private boolean bucketExists(String bucketId) {
		MinioClient minioClient = MinioClient.builder().endpoint(url)
				.credentials(accessKey, secretKey).build();
		try {
			return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketId).build());
		} catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
				 InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
				 XmlParserException e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * List all files recursively found in the bucket
	 * @param bucketId the name of the bucket
	 * @param prefix the path from which the scanning starts
	 * @return the paths of the files found
	 */
	public ArrayList<String> listObjects(String bucketId, String prefix){
		MinioClient minioClient = MinioClient.builder().endpoint(url)
				.credentials(accessKey, secretKey).build();
		Iterable<Result<Item>> list = minioClient.listObjects(ListObjectsArgs.builder().bucket(bucketId).prefix(prefix).recursive(true).build());
		ArrayList<String> paths = new ArrayList<>();
		list.forEach(it ->{
			Item item;
			try {
				item = it.get();
			} catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
					 InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
					 XmlParserException e) {
				throw new RuntimeException(e);
			}
			if(item != null && !item.isDir()){
				paths.add(item.objectName());
			}
		});
		return paths;
	}

	private boolean objectExists(String bucketId, String filepath) {
		MinioClient minioClient = MinioClient.builder().endpoint(url)
				.credentials(accessKey, secretKey).build();
		try {
			minioClient.statObject(StatObjectArgs.builder()
					.bucket(bucketId)
					.object(filepath).build());
			return true;
		} catch (ErrorResponseException | InsufficientDataException | InternalException | InvalidKeyException |
				 InvalidResponseException | IOException | NoSuchAlgorithmException | ServerException |
				 XmlParserException e) {
			e.printStackTrace();
			return false;
		}
	}

	public boolean areFilesUnknown(String bucketId, String... files) {
		if (!bucketExists(bucketId)) {
			return true;
		}
		return !Arrays.stream(files).allMatch(file -> objectExists(bucketId, file));
	}

	/**
	 * Upload a file on a S3 file server
	 *
	 * @param bucketId
	 * @param remoteFilename
	 * @param localFilename
	 * @throws IOException
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public void uploadFile(String bucketId, String remoteFilename, String localFilename) throws IOException,
			ServerException, InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException,
			InvalidKeyException, InvalidResponseException, XmlParserException, InternalException {
		MinioClient minioClient = MinioClient.builder().endpoint(url)
				.credentials(accessKey, secretKey).build();
		minioClient.uploadObject(
				UploadObjectArgs.builder()
						.bucket(bucketId)
						.object(remoteFilename)
						.filename(localFilename)
						.build());
	}

	/**
	 * Download a file from a S3 file server
	 *
	 * @param bucket bucket name
	 * @param object filename from the bucket
	 * @param path   path of destination on Java server
	 */
	public void downloadFile(String bucket, String object, String path) throws IOException, NoSuchAlgorithmException,
			InvalidKeyException, ErrorResponseException, InsufficientDataException, InternalException,
			InvalidResponseException, ServerException, XmlParserException, IllegalArgumentException {
		MinioClient minioClient = MinioClient.builder().endpoint(url)
				.credentials(accessKey, secretKey).build();
		minioClient.downloadObject(DownloadObjectArgs.builder().bucket(bucket).object(object).filename(path).build());
	}

	/**
	 * Download a file from a bucket. Returns the path to the file
	 *
	 * @param bucket
	 * @param distantFilename
	 * @param localFilename
	 * @return
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws IOException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public ClassPathResource downloadAndReplaceTempFile(String bucket, String distantFilename, String localFilename) throws ServerException, InsufficientDataException,
			ErrorResponseException, IOException, NoSuchAlgorithmException, InvalidKeyException,
			InvalidResponseException, XmlParserException, InternalException {
		ClassPathResource localFilePath = new ClassPathResource(localFilename);
		File file = new File(localFilePath.getPath());
		if (file.exists() && file.delete()) {
			logger.info("[COMET] - File " + localFilename + " was removed");
		}
		downloadFile(bucket, distantFilename, localFilePath.getPath());
		logger.info("[COMET] - File " + distantFilename + " has been downloaded from bucket");
		return localFilePath;
	}

	/**
	 * Save an object as a JSON file in a MinIO bucket
	 *
	 * @param bucketId the bucket to save it into
	 * @param object   the object to serialize
	 * @param filename with extension
	 * @throws IOException
	 * @throws ServerException
	 * @throws InsufficientDataException
	 * @throws ErrorResponseException
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 * @throws InvalidResponseException
	 * @throws XmlParserException
	 * @throws InternalException
	 */
	public void saveAsJsonFile(String bucketId, Object object, String filename) throws IOException, ServerException,
			InsufficientDataException, ErrorResponseException, NoSuchAlgorithmException, InvalidKeyException,
			InvalidResponseException, XmlParserException, InternalException {
		String localFilename = FilePathUtil.getLocalTempFilename(bucketId, filename);
		File localFile = new File(localFilename);
		if (localFile.exists()) {
			localFile.delete();
		}
		FileWriter fw = new FileWriter(localFile);
		ObjectMapper om = new ObjectMapper();
		String serialized = om.writerWithDefaultPrettyPrinter().writeValueAsString(object);
		fw.write(serialized);
		fw.close();
		uploadFile(bucketId, filename, localFilename);
		if (localFile.exists()) {
			localFile.delete();
		}
	}
}
