package com.game.core.transactions.controller;

import com.game.core.common.dto.ApiGameResponse;
import com.game.core.transactions.dto.TransactionDto;
import com.game.core.transactions.entity.Transaction;
import com.game.core.transactions.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    public ApiGameResponse<TransactionDto> createTransaction(
            @RequestParam Long userId,
            @RequestParam Integer amount,
            @RequestParam String type
    ) {
        Transaction tx = transactionService.createTransaction(userId, amount, type);

        return ApiGameResponse.<TransactionDto>builder()
                .success(true)
                .message("Transacción creada correctamente")
                .data(TransactionDto.fromEntity(tx))
                .build();
    }

    @GetMapping("/user/{userId}")
    public ApiGameResponse<List<TransactionDto>> getUserTransactions(
            @PathVariable Long userId
    ) {
        List<TransactionDto> dtoList = transactionService.getUserTransactions(userId)
                .stream()
                .map(TransactionDto::fromEntity)
                .toList();

        return ApiGameResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Transacciones obtenidas correctamente")
                .data(dtoList)
                .build();
    }

    @GetMapping("/user/{userId}/type/{type}")
    public ApiGameResponse<List<TransactionDto>> getUserTransactionsByType(
            @PathVariable Long userId,
            @PathVariable String type
    ) {
        List<TransactionDto> dtoList = transactionService
                .getUserTransactionsByType(userId, type)
                .stream()
                .map(TransactionDto::fromEntity)
                .toList();

        return ApiGameResponse.<List<TransactionDto>>builder()
                .success(true)
                .message("Transacciones filtradas por tipo obtenidas correctamente")
                .data(dtoList)
                .build();
    }
}
