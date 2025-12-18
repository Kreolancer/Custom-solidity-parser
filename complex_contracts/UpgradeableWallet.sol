// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract UpgradeableWallet {
    address public owner;
    address public implementation; // proxy target

    constructor() {
        owner = msg.sender;
    }

    // SWC-115
    function withdrawAll() external {
        require(tx.origin == owner, "Not owner");
        payable(msg.sender).transfer(address(this).balance);
    }

    // SWC-100
    function setOwner(address newOwner) public {
        owner = newOwner;
    }

    // SWC-124
    function upgrade(address impl) external {
        implementation = impl;
    }

    fallback() external payable {
        // SWC-112 / SWC-124
        (bool ok, ) = implementation.delegatecall(msg.data);
        require(ok);
    }

    // SWC-106
    function kill() external {
        selfdestruct(payable(msg.sender));
    }

    receive() external payable {}
}
