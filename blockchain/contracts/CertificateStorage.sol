// SPDX-License-Identifier: MIT
pragma solidity ^0.8.20;

contract CertificateStorage {
    address public owner;
    mapping(bytes32 => bool) public certificates;

    constructor() {
        owner = msg.sender;
    }

    modifier onlyOwner() {
        require(msg.sender == owner, "Only owner can issue certificates");
        _;
    }

    function issueCertificate(bytes32 certificateHash) public onlyOwner {
        require(!certificates[certificateHash], "Certificate already exists");
        certificates[certificateHash] = true;
    }

    function verifyCertificate(bytes32 certificateHash) public view returns (bool) {
        return certificates[certificateHash];
    }
}
