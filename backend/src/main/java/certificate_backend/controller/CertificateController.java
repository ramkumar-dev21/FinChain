package certificate_backend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import certificate_backend.model.CertificateRequest;
import certificate_backend.model.CertificateResponse;
import certificate_backend.service.BlockchainService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/certificates")
@CrossOrigin(origins = {
	    "http://localhost:5500",
	    "http://127.0.0.1:5500"
	})
public class CertificateController {

    private final BlockchainService blockchainService;

    public CertificateController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    @PostMapping("/issue")
    public ResponseEntity<CertificateResponse> issueCertificate(
            @Valid @RequestBody CertificateRequest request) throws Exception {

        String hash = blockchainService.generateHash(
                request.certificateId(),
                request.studentName(),
                request.course()
        );

        String transactionHash = blockchainService.issueCertificate(hash);

        return ResponseEntity.ok(new CertificateResponse(
                hash,
                transactionHash,
                true,
                "Certificate issued successfully"
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<CertificateResponse> verifyCertificate(
            @Valid @RequestBody CertificateRequest request) throws Exception {

        String hash = blockchainService.generateHash(
                request.certificateId(),
                request.studentName(),
                request.course()
        );

        boolean valid = blockchainService.verifyCertificate(hash);

        return ResponseEntity.ok(new CertificateResponse(
                hash,
                null,
                valid,
                valid ? "Valid certificate" : "Invalid certificate"
        ));
    }
}
