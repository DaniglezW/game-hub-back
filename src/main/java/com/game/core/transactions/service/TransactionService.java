package com.game.core.transactions.service;

import com.game.core.transactions.entity.Transaction;
import com.game.core.transactions.repository.TransactionRepository;
import com.game.core.user.entity.User;
import com.game.core.user.repository.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UsersRepository usersRepository;

    @Autowired
    public TransactionService(TransactionRepository transactionRepository, UsersRepository usersRepository) {
        this.transactionRepository = transactionRepository;
        this.usersRepository = usersRepository;
    }

    public Transaction createTransaction(Long userId, Integer amount, String type) {

        Optional<User> user = usersRepository.findById(userId);

        if (user.isPresent()) {
            Transaction tx = Transaction.builder()
                    .user(user.get())
                    .amount(amount)
                    .type(type)
                    .createdAt(Instant.now())
                    .build();
            return transactionRepository.save(tx);
        }
        return null;
    }

    public List<Transaction> getUserTransactions(Long userId) {
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Transaction> getUserTransactionsByType(Long userId, String type) {
        return transactionRepository.findByUserIdAndTypeOrderByCreatedAtDesc(userId, type);
    }

}