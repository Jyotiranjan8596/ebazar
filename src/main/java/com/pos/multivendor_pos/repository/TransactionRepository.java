package com.pos.multivendor_pos.repository;

import com.pos.multivendor_pos.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Integer> {

    @Query(value = """
        SELECT COUNT(*)
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE()
    """, nativeQuery = true)
    Long getTodayTransactionCount();

    @Query(value = """
        SELECT COALESCE(SUM(bill_amount),0)
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE()
    """, nativeQuery = true)
    Double getTodayRevenue();

    @Query(value = """
        SELECT COALESCE(COUNT(*),0)
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE() - INTERVAL 1 DAY
    """, nativeQuery = true)
    Long getYesterdayTransactionCount();

    @Query(value = """
        SELECT COALESCE(SUM(bill_amount),0)
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE() - INTERVAL 1 DAY
    """, nativeQuery = true)
    Double getYesterdayRevenue();

    @Query(value = """
        SELECT COALESCE(AVG(bill_amount),0)
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE()
    """, nativeQuery = true)
    Double getTodayAverageBill();

    @Query(value = """
        SELECT
            DATE(transaction_date) as txDate,
            COUNT(*) as txCount,
            COALESCE(SUM(bill_amount),0) as revenue
        FROM transactions
        WHERE DATE(transaction_date) >= CURDATE() - INTERVAL 6 DAY
        GROUP BY DATE(transaction_date)
        ORDER BY DATE(transaction_date)
    """, nativeQuery = true)
    List<Object[]> getLast7DaysInsights();

    @Query(value = """
        SELECT
            payment_method,
            COUNT(*) as txCount,
            COALESCE(SUM(bill_amount),0) as revenue
        FROM transactions
        WHERE DATE(transaction_date) = CURDATE()
        GROUP BY payment_method
        ORDER BY revenue DESC
    """, nativeQuery = true)
    List<Object[]> getTodayPaymentMethodBreakdown();

    @Query(value = """
        SELECT
            c.customer_name,
            COUNT(*) as txCount,
            COALESCE(SUM(t.bill_amount),0) as revenue
        FROM transactions t
        JOIN customers c
            ON c.customer_id = t.customer_id
        WHERE DATE(t.transaction_date) = CURDATE()
        GROUP BY c.customer_name
        ORDER BY revenue DESC
    """, nativeQuery = true)
    List<Object[]> getTopCustomersToday();

    @Query(value = """
    SELECT
    t.transaction_id,
    c.customer_name,
    c.phone_number,
    t.bill_amount,
    t.payment_method,
    t.transaction_date
    FROM transactions t
    JOIN customers c
    ON t.customer_id = c.customer_id
    ORDER BY t.transaction_date DESC
    """, nativeQuery = true)
    List<Object[]> getTransactionHistory();

    @Query(value = """
    SELECT
    t.transaction_id,
    c.customer_name,
    c.phone_number,
    t.bill_amount,
    t.payment_method,
    t.transaction_date
    FROM transactions t
    JOIN customers c
    ON t.customer_id = c.customer_id
    WHERE c.phone_number LIKE %:phone%
    ORDER BY t.transaction_date DESC
    """, nativeQuery = true)
    List<Object[]> searchByPhone(@Param("phone") String phone);

    @Query(value = """
    SELECT
    t.transaction_id,
    c.customer_name,
    c.phone_number,
    t.bill_amount,
    t.payment_method,
    t.transaction_date
    FROM transactions t
    JOIN customers c
    ON t.customer_id = c.customer_id
    WHERE DATE(t.transaction_date)=:date
    ORDER BY t.transaction_date DESC
    """, nativeQuery = true)
    List<Object[]> filterByDate(@Param("date") String date);
}