package uz.educenter.billing.report.controller;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import uz.educenter.billing.report.dto.BinaryFile;

public final class FileResponses {

    private FileResponses() {
    }

    public static ResponseEntity<byte[]> attachment(BinaryFile file) {
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment().filename(file.fileName()).build().toString())
                .contentLength(file.content().length)
                .body(file.content());
    }
}
