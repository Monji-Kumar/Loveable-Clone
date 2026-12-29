package com.monji.loveable.config.storage;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

@Component
@Slf4j
public class BucketInitializer implements ApplicationRunner {

    private final S3Client s3Client;
    private final String bucket;

    public BucketInitializer(S3Client s3Client, @Value("${storage.bucket}") String bucket) {
        this.s3Client = s3Client;
        this.bucket = bucket;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        try {
            s3Client.headBucket(b -> b.bucket(bucket));
            log.info("Bucket {} exists", bucket);
        } catch (NoSuchBucketException e) {
            s3Client.createBucket(b -> b.bucket(bucket));
            log.info("Bucket {} created", bucket);
        }
    }
}
