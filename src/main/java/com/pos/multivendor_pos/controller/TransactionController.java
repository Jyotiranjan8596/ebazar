package com.pos.multivendor_pos.controller;

import com.pos.multivendor_pos.entity.Customer;
import com.pos.multivendor_pos.entity.Transaction;
import com.pos.multivendor_pos.repository.CustomerRepository;
import com.pos.multivendor_pos.repository.TransactionRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
public class TransactionController {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @GetMapping("/new-transaction")
    public String newTransaction() {
        return "new-transaction";
    }

        @GetMapping("/transactions")
        public String transactions(

                @RequestParam(required = false)
                String phone,

                @RequestParam(required = false)
                String date,

                Model model) {

        if(phone != null && !phone.isEmpty()) {

                model.addAttribute(
                        "transactions",
                        transactionRepository.searchByPhone(phone)
                );

        } else if(date != null && !date.isEmpty()) {

                model.addAttribute(
                        "transactions",
                        transactionRepository.filterByDate(date)
                );

        } else {

                model.addAttribute(
                        "transactions",
                        transactionRepository.getTransactionHistory()
                );
        }

        return "transactions";
        }

    @PostMapping("/save-transaction")
    public String saveTransaction(

            @RequestParam String customerName,
            @RequestParam String phoneNumber,
            @RequestParam String address,
            @RequestParam Double billAmount,
            @RequestParam String paymentMethod,

            Model model) {

        Customer customer = new Customer();

        customer.setCustomer_name(customerName);
        customer.setPhone_number(phoneNumber);
        customer.setAddress(address);

        customerRepository.save(customer);

        Transaction transaction =
                new Transaction();

        transaction.setCustomer_id(
                customer.getCustomer_id()
        );

        transaction.setUser_id(1);

        transaction.setBill_amount(
                billAmount
        );

        transaction.setPayment_method(
                paymentMethod
        );

        transaction.setTransaction_date(
                LocalDateTime.now()
        );

        transactionRepository.save(
                transaction
        );

        return "redirect:/dashboard";
    }
    @GetMapping("/delete-transaction/{id}")
        public String deleteTransaction(
                @PathVariable Integer id) {

        if(transactionRepository.existsById(id)) {

                transactionRepository.deleteById(id);
        }
        return "redirect:/transactions";
        }
}