import { network } from "hardhat";

async function main() {
    const { viem } = await network.connect();

    console.log("Deploying CertificateStorage...");

    const certificate = await viem.deployContract("CertificateStorage");

    console.log("Contract deployed successfully!");
    console.log("Contract Address:", certificate.address);
}

main().catch((error) => {
    console.error(error);
    process.exitCode = 1;
});
