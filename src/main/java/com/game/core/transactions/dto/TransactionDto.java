package com.game.core.transactions.dto;

import com.game.core.transactions.entity.Transaction;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionDto {
    private Long id;
    private Long userId;
    private Integer amount;
    private String type;
    private LocalDateTime createdAt;

    public static TransactionDto fromEntity(Transaction tx) {
        return TransactionDto.builder()
                .id(tx.getId())
                .userId(tx.getUser().getId())
                .amount(tx.getAmount())
                .type(tx.getType())
                .createdAt(tx.getCreatedAt().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime())
                .build();
    }
}