
const API_URL = "http://localhost:8081/api/certificates";

document.addEventListener("DOMContentLoaded", function () {

    const issueButton = document.getElementById("issueButton");
    const verifyButton = document.getElementById("verifyButton");

    if (!issueButton || !verifyButton) {
        console.error("Issue or Verify button not found in HTML!");
        alert("Button connection error! Check your index.html.");
        return;
    }

    // =====================================
    // ISSUE CERTIFICATE
    // =====================================

    issueButton.addEventListener("click", async function () {

        const certificateId = document.getElementById("issueCertificateId").value.trim();
        const studentName = document.getElementById("issueStudentName").value.trim();
        const course = document.getElementById("issueCourse").value.trim();
        const result = document.getElementById("issueResult");

        if (!certificateId || !studentName || !course) {
            alert("Please fill in all certificate details!");
            return;
        }

        issueButton.disabled = true;
        result.textContent = "Issuing certificate...";

        try {

            const response = await fetch(API_URL + "/issue", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    certificateId: certificateId,
                    studentName: studentName,
                    course: course
                })
            });

            const data = await response.json();

            if (!response.ok) {
                throw new Error(data.message || data.error || "Certificate issuing failed.");
            }

            result.innerHTML = `
                <h3 style="color: green;">Certificate Issued Successfully!</h3>
                <p><b>Certificate Hash:</b> ${data.certificateHash}</p>
                <p><b>Transaction Hash:</b> ${data.transactionHash}</p>
            `;

            alert("SUCCESS!\n\nCertificate Issued Successfully!");

        } catch (error) {

            result.textContent = "Error: " + error.message;

            alert("ERROR!\n\n" + error.message);

            console.error("Issue Error:", error);

        } finally {

            issueButton.disabled = false;

        }

    });


    // =====================================
    // VERIFY CERTIFICATE
    // =====================================

    verifyButton.addEventListener("click", async function () {

        const certificateId = document.getElementById("verifyCertificateId").value.trim();
        const studentName = document.getElementById("verifyStudentName").value.trim();
        const course = document.getElementById("verifyCourse").value.trim();
        const result = document.getElementById("verifyResult");

        if (!certificateId || !studentName || !course) {
            alert("Please fill in all certificate details!");
            return;
        }

        verifyButton.disabled = true;
        result.textContent = "Verifying certificate...";

        try {

            const response = await fetch(API_URL + "/verify", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    certificateId: certificateId,
                    studentName: studentName,
                    course: course
                })
            });

            const data = await response.json();

            console.log("Verification Response:", data);

            if (!response.ok) {
                throw new Error(data.message || data.error || "Verification failed.");
            }

            if (data.valid === true) {

                result.innerHTML = `
                    <h3 style="color: green;">VALID CERTIFICATE</h3>
                    <p>Certificate Verified Successfully!</p>
                    <p><b>Certificate Hash:</b> ${data.certificateHash}</p>
                `;

                alert("SUCCESS!\n\nCertificate Verified Successfully!\n\nVALID CERTIFICATE");

            } else {

                result.innerHTML = `
                    <h3 style="color: red;">INVALID CERTIFICATE</h3>
                    <p>Certificate Verification Failed!</p>
                    <p><b>Certificate Hash:</b> ${data.certificateHash}</p>
                `;

                alert("FAILED!\n\nINVALID CERTIFICATE");
            }

        } catch (error) {

            result.textContent = "Error: " + error.message;

            alert("VERIFICATION ERROR!\n\n" + error.message);

            console.error("Verification Error:", error);

        } finally {

            verifyButton.disabled = false;

        }

    });

});
