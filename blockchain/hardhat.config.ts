import hardhatViem from "@nomicfoundation/hardhat-viem";
import { defineConfig } from "hardhat/config";

export default defineConfig({
    plugins: [hardhatViem],
    solidity: {
        version: "0.8.39",
    },
    networks: {
        localhost: {
            type: "http",
            url: "http://127.0.0.1:8545",
        },
    },
});
