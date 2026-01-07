package com.library;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class Reader {
    private String id;
    private String name;
    private String email;
    private List<Loan> activeLoans = new ArrayList<>();

    private static final int MAX_BOOKS_ALLOWED = 5;

    public Reader(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public boolean canCheckoutBook() {
        return activeLoans.size() < MAX_BOOKS_ALLOWED;
    }

    public void addLoan(Loan loan) {
        if (canCheckoutBook()) {
            activeLoans.add(loan);
        } else {
            throw new IllegalStateException("Ліміт книг перевищено!");
        }
    }

    public String getId() {
        return id;
    }

    public List<Loan> getActiveLoans() {
        return activeLoans;
    }

    @Test
    public void testCheckoutFail_LimitReached() {
        System.out.println("--- Тест: Перевищення ліміту книг через Сервіс ---");

        // 1. Створюємо сервіс (там всередині вже є читач з ID="1")
        LendingService service = new LendingService();

        // 2. Видаємо читачу 5 книг (це максимум)
        // Ми просто беремо одну й ту ж книгу 5 разів (для тесту це ок, ми перевіряємо лічильник)
        for (int i = 1; i <= 5; i++) {
            boolean success = service.checkoutBook("1", "111");
            assertTrue(success, "Книга " + i + " мала бути видана успішно");
        }

        System.out.println("Видано 5 книг. Пробуємо взяти 6-ту...");

        // 3. Пробуємо видати 6-ту книгу (іншу, "222")
        boolean result = service.checkoutBook("1", "222");

        // 4. Має бути відмова (FALSE), бо ліміт вичерпано
        assertFalse(result, "Помилка! Сервіс видав 6-ту книгу, а мав заборонити!");

        System.out.println("Тест пройдено: Система зупинила видачу на 6-й книзі.");
    }
}