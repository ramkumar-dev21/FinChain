package certificate_backend.model;

import jakarta.validation.constraints.NotBlank;

public record CertificateRequest(
        @NotBlank(message = "Certificate ID is required") String certificateId,
        @NotBlank(message = "Student name is required") String studentName,
        @NotBlank(message = "Course is required") String course
) {
}
