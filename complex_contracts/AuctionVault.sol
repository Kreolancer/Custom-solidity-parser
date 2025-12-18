// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract AuctionVault {
    address public highestBidder;
    uint256 public highestBid;
    uint256 public endTime;

    address[] public bidders;
    mapping(address => uint256) public refunds;

    constructor(uint256 _duration) payable {
        endTime = block.timestamp + _duration; // SWC-116
        highestBid = msg.value;
        highestBidder = msg.sender;
    }

    function bid() external payable {
        require(block.timestamp < endTime, "Auction ended");

        // SWC-114: front-running (no commit-reveal)
        require(msg.value > highestBid, "Low bid");

        if (highestBidder != address(0)) {
            refunds[highestBidder] += highestBid;
            bidders.push(highestBidder);
        }

        highestBid = msg.value;
        highestBidder = msg.sender;
    }

    function withdrawRefund() external {
        uint amount = refunds[msg.sender];
        require(amount > 0);

        // SWC-107 + SWC-104
        (bool ok, ) = msg.sender.call{value: amount}("");
        require(ok);

        refunds[msg.sender] = 0;
    }

    function refundAll() external {
        // SWC-113: DoS if one transfer fails
        for (uint i = 0; i < bidders.length; i++) {
            payable(bidders[i]).transfer(refunds[bidders[i]]);
            refunds[bidders[i]] = 0;
        }
    }
}
