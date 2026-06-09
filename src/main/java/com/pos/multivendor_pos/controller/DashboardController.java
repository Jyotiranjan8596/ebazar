package com.pos.multivendor_pos.controller;

import com.pos.multivendor_pos.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class DashboardController {

    @Autowired
    private TransactionRepository transactionRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Long todayTx = transactionRepository.getTodayTransactionCount();
        Double todayRevenue = transactionRepository.getTodayRevenue();
        Double todayAvgBill = transactionRepository.getTodayAverageBill();

        Long yesterdayTx = transactionRepository.getYesterdayTransactionCount();
        Double yesterdayRevenue = transactionRepository.getYesterdayRevenue();

        double txDeltaPct = safePctChange(todayTx, yesterdayTx);
        double revenueDeltaPct = safePctChange(todayRevenue, yesterdayRevenue);

        List<Object[]> last7 = transactionRepository.getLast7DaysInsights();
        List<Map<String, Object>> last7DaysSeries = new ArrayList<>();
        for (Object[] row : last7) {
            // [0]=date, [1]=count, [2]=revenue
            last7DaysSeries.add(Map.of(
                    "date", row[0],
                    "txCount", row[1],
                    "revenue", row[2]
            ));
        }

        List<Object[]> paymentBreakdownRows = transactionRepository.getTodayPaymentMethodBreakdown();
        List<Map<String, Object>> paymentBreakdown = new ArrayList<>();
        for (Object[] row : paymentBreakdownRows) {
            // [0]=method, [1]=count, [2]=revenue
            paymentBreakdown.add(Map.of(
                    "method", row[0],
                    "txCount", row[1],
                    "revenue", row[2]
            ));
        }

        List<Object[]> topCustomersRows = transactionRepository.getTopCustomersToday();
        List<Map<String, Object>> topCustomers = new ArrayList<>();
        for (Object[] row : topCustomersRows) {
            // [0]=customerName, [1]=txCount, [2]=revenue
            topCustomers.add(Map.of(
                    "customerName", row[0],
                    "txCount", row[1],
                    "revenue", row[2]
            ));
        }

        model.addAttribute("totalTransactions", todayTx);
        model.addAttribute("totalRevenue", todayRevenue);
        model.addAttribute("todayAvgBill", todayAvgBill);

        model.addAttribute("yesterdayTransactions", yesterdayTx);
        model.addAttribute("yesterdayRevenue", yesterdayRevenue);

        model.addAttribute("txDeltaPct", txDeltaPct);
        model.addAttribute("revenueDeltaPct", revenueDeltaPct);

        model.addAttribute("last7DaysSeries", last7DaysSeries);
        model.addAttribute("paymentBreakdown", paymentBreakdown);
        model.addAttribute("topCustomers", topCustomers);

        return "dashboard";
    }

    private double safePctChange(Number today, Number yesterday) {
        if (yesterday == null || yesterday.doubleValue() == 0.0) return 0.0;
        if (today == null) return 0.0;
        return ((today.doubleValue() - yesterday.doubleValue()) / yesterday.doubleValue()) * 100.0;
    }
}

