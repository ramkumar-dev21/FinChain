import { network } from "hardhat";
import { keccak256, toBytes } from "viem";

async function main() {
    const { viem } = await network.connect();

    const contractAddress = "0x5fbdb2315678afecb367f032d93f642f64180aa3";
    const certificate = await viem.getContractAt(
        "CertificateStorage",
        contractAddress
    );

    const certificateId = "CERT101";
    const studentName = "Ram Kumar";
    const course = "B.Tech CSE";

    const certificateHash = keccak256(
        toBytes(certificateId + studentName + course)
    );

    console.log("Certificate Hash:", certificateHash);

    const issueHash = await certificate.write.issueCertificate([certificateHash]);
    console.log("Issue Transaction:", issueHash);

    const isValid = await certificate.read.verifyCertificate([certificateHash]);
    console.log("Certificate Verification Result:", isValid);
    console.log(isValid ? "VALID CERTIFICATE" : "INVALID CERTIFICATE");
}

main().catch((error) => {
    console.error(error);
    process.exitCode = 1;
});
