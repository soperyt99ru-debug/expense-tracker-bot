
package ru.sharapov.expensetracker;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByTelegramUserIdOrderByCreatedAtDesc(Long telegramUserId);

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM Expense e
            WHERE e.telegramUserId = :telegramUserId
            AND e.createdAt >= :start
            AND e.createdAt < :end
            """)
    BigDecimal getTotalForPeriod(
            @Param("telegramUserId") Long telegramUserId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
