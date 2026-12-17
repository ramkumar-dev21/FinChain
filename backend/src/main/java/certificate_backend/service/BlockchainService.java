package certificate_backend.service;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Bool;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Bytes32;
import org.web3j.crypto.Hash;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.response.EthSendTransaction;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.utils.Numeric;

@Service
public class BlockchainService {

    private final Web3j web3j;
    private final String contractAddress;
    private final String accountAddress;

    public BlockchainService(
            Web3j web3j,
            @Value("${blockchain.contract-address}") String contractAddress,
            @Value("${blockchain.account-address}") String accountAddress) {
        this.web3j = web3j;
        this.contractAddress = contractAddress;
        this.accountAddress = accountAddress;
    }

    public String generateHash(String certificateId, String studentName, String course) {
        String certificateData = certificateId + studentName + course;
        return Hash.sha3String(certificateData);
    }

    public String issueCertificate(String certificateHash) throws Exception {
        byte[] hashBytes = Numeric.hexStringToByteArray(certificateHash);

        Function function = new Function(
                "issueCertificate",
                List.of(new Bytes32(hashBytes)),
                Collections.emptyList()
        );

        String encodedFunction = FunctionEncoder.encode(function);

        BigInteger nonce = web3j.ethGetTransactionCount(
                accountAddress, DefaultBlockParameterName.PENDING
        ).send().getTransactionCount();

        BigInteger gasPrice = web3j.ethGasPrice().send().getGasPrice();
        BigInteger gasLimit = BigInteger.valueOf(3_000_000);

        Transaction transaction = Transaction.createFunctionCallTransaction(
                accountAddress,
                nonce,
                gasPrice,
                gasLimit,
                contractAddress,
                encodedFunction
        );

        EthSendTransaction response = web3j.ethSendTransaction(transaction).send();

        if (response.hasError()) {
            throw new RuntimeException(
                    "Blockchain transaction failed: " + response.getError().getMessage()
            );
        }

        return response.getTransactionHash();
    }

    public boolean verifyCertificate(String certificateHash) throws Exception {
        byte[] hashBytes = Numeric.hexStringToByteArray(certificateHash);

        Function function = new Function(
                "verifyCertificate",
                List.of(new Bytes32(hashBytes)),
                List.of(new TypeReference<Bool>() {})
        );

        String encodedFunction = FunctionEncoder.encode(function);

        Transaction transaction = Transaction.createEthCallTransaction(
                accountAddress,
                contractAddress,
                encodedFunction
        );

        String result = web3j.ethCall(
                transaction,
                DefaultBlockParameterName.LATEST
        ).send().getValue();

        List<Type> decoded = FunctionReturnDecoder.decode(
                result,
                function.getOutputParameters()
        );

        return !decoded.isEmpty() && Boolean.TRUE.equals(decoded.get(0).getValue());
    }
}
