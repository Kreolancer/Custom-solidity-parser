// SPDX-License-Identifier: MIT
pragma solidity ^0.8.0;

contract LotteryBank {
    address[] public players;
    mapping(address => uint256) public tickets;
    uint256 public totalTickets;

    function enter() external payable {
        require(msg.value == 0.1 ether);
        players.push(msg.sender);

        unchecked {
            tickets[msg.sender] += 1; // SWC-101
            totalTickets += 1;
        }
    }

    function drawWinner() external {
        // SWC-120: predictable randomness
        uint r = uint(
            keccak256(
                abi.encodePacked(
                    block.timestamp,
                    blockhash(block.number - 1)
                )
            )
        ) % players.length;

        address winner = players[r];

        // SWC-132: logic depends on exact balance
        require(address(this).balance == totalTickets * 0.1 ether);

        payable(winner).transfer(address(this).balance);
    }

    function clearPlayers() external {
        // SWC-105: anyone can reset state
        for (uint i = 0; i < players.length; i++) {
            tickets[players[i]] = 0;
        }
        delete players;
        totalTickets = 0;
    }
}
