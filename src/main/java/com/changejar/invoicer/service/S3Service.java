package com.changejar.invoicer.service;

import com.changejar.invoicer.exception.InvoiceGenerationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3Service {

    private static final Logger log = LoggerFactory.getLogger(S3Service.class);

    private final S3Client s3Client;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @Value("${invoice.env-identifier}")
    private String envIdentifier;

    @Value("${cdn.url}")
    private String cdnUrl;

    public S3Service(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    /**
     * Uploads PDF bytes to S3 and returns the CDN URL.
     *
     * @param pdfBytes     the PDF content
     * @param relativeKey  path relative to the env prefix, e.g. "sale-invoices/{fileName}.pdf"
     * @return CDN URL: https://cdn.myjar.app/digigold/transaction_invoices/{env}/{relativeKey}
     */
    public String upload(byte[] pdfBytes, String relativeKey) {
        String fullKey = objectPath() + relativeKey;
        log.info("Uploading PDF to S3: bucket={}, key={}", bucketName, fullKey);
        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucketName)
                            .key(fullKey)
                            .contentType("application/pdf")
                            .build(),
                    RequestBody.fromBytes(pdfBytes));
            return cdnUrl + fullKey;
        } catch (Exception e) {
            throw new InvoiceGenerationException("S3 upload failed: " + e.getMessage(), e);
        }
    }

    private String objectPath() {
        return "digigold/transaction_invoices/" + envIdentifier + "/";
    }
}

