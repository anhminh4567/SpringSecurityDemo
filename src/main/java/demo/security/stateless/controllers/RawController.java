package demo.security.stateless.controllers;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/raw")

public class RawController {

    private final ResourceLoader resourceLoader;

    public RawController(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @GetMapping("/file-large")
    public ResponseEntity<InputStreamResource> getFileLarge(){
        Resource azureFile = resourceLoader.getResource("classpath:az-104.pdf");
        try {
            InputStreamResource inputStreamResource = new InputStreamResource(azureFile.getInputStream());
            ContentDisposition contentDisposition = ContentDisposition.builder("attachment")
                    .filename("az-104.pdf")
                    .build();
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF.toString());
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(azureFile.contentLength()));
            headers.add(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString());

            return ResponseEntity.ok()
                    .headers(headers)
                    .body(inputStreamResource);
//                    .header("Content-Disposition", "attachment; filename=az-104.pdf")
//                    .body(inputStreamResource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
