package com.retail.utils;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

@Component
public class S3Util {
  private final String bucket = env("S3_BUCKET", "retail-app-assets");
  private final String regionName = env("AWS_REGION", "ap-south-1");
  private final S3Client s3Client;
  private final boolean localStorage;

  public S3Util() {
    this.localStorage = isPlaceholder(env("AWS_ACCESS_KEY_ID", "")) || isPlaceholder(env("AWS_SECRET_ACCESS_KEY", ""));
    Region region = Region.of(regionName);
    var credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create(
        env("AWS_ACCESS_KEY_ID", "local"),
        env("AWS_SECRET_ACCESS_KEY", "local")));
    this.s3Client = S3Client.builder().region(region).credentialsProvider(credentials).build();
  }

  public String uploadBytes(String key, byte[] data, String contentType) {
    if (localStorage) {
      return uploadLocal(key, data);
    }
    PutObjectRequest request = PutObjectRequest.builder()
        .bucket(bucket)
        .key(key)
        .contentType(contentType)
        .build();
    s3Client.putObject(request, RequestBody.fromBytes(data));
    return publicUrl(key);
  }

  public String uploadMultipart(String key, MultipartFile file) {
    try {
      return uploadBytes(key, file.getBytes(), file.getContentType() == null ? "application/octet-stream" : file.getContentType());
    } catch (IOException ex) {
      throw new IllegalStateException("Unable to read multipart file", ex);
    }
  }

  public String generatePresignedUrl(String key, Duration ttl) {
    if (localStorage) {
      return "http://localhost:8080/local-assets/" + key;
    }
    var presigner = S3Presigner.builder().region(Region.of(regionName)).build();
    var request = GetObjectPresignRequest.builder()
        .signatureDuration(ttl)
        .getObjectRequest(GetObjectRequest.builder().bucket(bucket).key(key).build())
        .build();
    return presigner.presignGetObject(request).url().toString();
  }

  private String publicUrl(String key) {
    return "https://" + bucket + ".s3." + regionName + ".amazonaws.com/" +
        URLEncoder.encode(key, StandardCharsets.UTF_8).replace("+", "%20");
  }

  private static String env(String key, String fallback) {
    String value = System.getenv(key);
    return value == null || value.isBlank() ? fallback : value;
  }

  private String uploadLocal(String key, byte[] data) {
    try {
      Path file = Path.of("local-storage").resolve(key.replace("/", Path.of("/").toString()));
      Files.createDirectories(file.getParent());
      Files.write(file, data);
      return "http://localhost:8080/local-assets/" + key;
    } catch (IOException ex) {
      throw new IllegalStateException("Unable to write local storage file", ex);
    }
  }

  private boolean isPlaceholder(String value) {
    return value == null || value.isBlank() || value.startsWith("<") || "local".equals(value);
  }
}
