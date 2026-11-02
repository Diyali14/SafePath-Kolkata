package com.safepath.kolkata.report.storage;

public interface AttachmentStorageProvider {

    String storeAttachment(byte[] content, String originalFilename, String contentType);

    byte[] loadAttachment(String fileReference);

    void deleteAttachment(String fileReference);
}
