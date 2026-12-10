package com.example.nexpay.payment.service;

import com.example.nexpay.payment.dto.PaymentResponse;
import com.example.nexpay.payment.dto.TransferRequest;
import com.example.nexpay.user.model.User;
import com.example.nexpay.user.repository.UserRepository;
import com.example.nexpay.wallet.model.Wallet;
import com.example.nexpay.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final WalletRepository walletRepository;

    @Transactional
    public PaymentResponse transferMoney(String senderEmail, TransferRequest request) {
        if (senderEmail.equalsIgnoreCase(request.getRecipientEmail())) {
            throw new RuntimeException("Cannot transfer money to yourself!");
        }

        User sender = userRepository.findByEmail(senderEmail)
                .orElseThrow(() -> new RuntimeException("Sender not found!"));

        User recipient = userRepository.findByEmail(request.getRecipientEmail())
                .orElseThrow(() -> new RuntimeException("Recipient not found!"));

        // Acquire row locks in deterministic ascending user ID order to prevent circular-wait deadlocks
        Long firstLockId = Math.min(sender.getId(), recipient.getId());
        Long secondLockId = Math.max(sender.getId(), recipient.getId());

        Wallet firstWallet = walletRepository.findByUserIdWithLock(firstLockId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + firstLockId));

        Wallet secondWallet = walletRepository.findByUserIdWithLock(secondLockId)
                .orElseThrow(() -> new RuntimeException("Wallet not found for user ID: " + secondLockId));

        Wallet senderWallet = sender.getId().equals(firstLockId) ? firstWallet : secondWallet;
        Wallet recipientWallet = recipient.getId().equals(firstLockId) ? firstWallet : secondWallet;

        if (senderWallet.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance!");
        }

        senderWallet.setBalance(senderWallet.getBalance().subtract(request.getAmount()));
        recipientWallet.setBalance(recipientWallet.getBalance().add(request.getAmount()));

        walletRepository.save(senderWallet);
        walletRepository.save(recipientWallet);

        return PaymentResponse.builder()
                .senderEmail(sender.getEmail())
                .recipientEmail(recipient.getEmail())
                .amount(request.getAmount())
                .senderRemainingBalance(senderWallet.getBalance())
                .timestamp(LocalDateTime.now())
                .status("SUCCESS")
                .message("Transfer completed successfully")
                .build();
    }
}
