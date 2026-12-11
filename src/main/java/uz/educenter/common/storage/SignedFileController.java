package uz.educenter.common.storage;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves a stored file behind a signed link (see {@link SignedLinks}). Returning a {@link Resource} lets
 * Spring MVC answer HTTP range requests, so the browser's video player can seek.
 */
@Hidden
@RestController
@RequiredArgsConstructor
public class SignedFileController {

    private final SignedLinks links;
    private final LocalFileStorage storage;

    @GetMapping(SignedLinks.PATH)
    public ResponseEntity<Resource> download(@RequestParam String key, @RequestParam long expires,
                                             @RequestParam String signature) {
        if (!links.isValid(key, expires, signature)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        FileSystemResource file = new FileSystemResource(storage.pathOf(key));
        MediaType type = MediaTypeFactory.getMediaType(file).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(type).body(file);
    }
}
