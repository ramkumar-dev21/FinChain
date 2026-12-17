package certificate_backend.model;

public record CertificateResponse(
        String certificateHash,
        String transactionHash,
        boolean valid,
        String message
) {
}
