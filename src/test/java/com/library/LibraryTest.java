package com.library;

import org.junit.jupiter.api.Test;
import org.testng.annotations.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.testng.Assert.*;

import java.time.LocalDate;

public class LibraryTest {

    @org.testng.annotations.Test
    public void testFineCalculation() {
        // 1. Створюємо книгу
        Book book = new Book("123", "Java for Beginners", "Author X");

        // 2. Імітуємо ситуацію:
        // Книгу видали 20 днів тому, термін був 14 днів.
        // Отже, прострочення = 6 днів.
        LocalDate issueDate = LocalDate.now().minusDays(20);
        Loan loan = new Loan("L1", book, issueDate, 14);

        // 3. Перевіряємо, чи є прострочення сьогодні
        assertTrue(loan.isOverdue(LocalDate.now()), "Книга має бути прострочена!");

        // 4. Рахуємо штраф (6 днів * 5 грн = 30 грн)
        double fine = loan.calculateFine(LocalDate.now());

        // 5. Перевіряємо результат
        assertEquals(30.0, fine, "Штраф має бути 30 грн");
        System.out.println("Тест на штраф пройдено! Нараховано: " + fine);
    }

    @org.junit.Test
    public void testReaderLimit() {
        // 1. Створюємо читача
        Reader reader = new Reader("1", "Vika", "vika@test.com");
        Book book = new Book("111", "Test Book", "Author");

        // 2. Видаємо йому 5 книг (це максимум)
        for (int i = 0; i < 5; i++) {
            reader.addLoan(new Loan("id" + i, book, LocalDate.now(), 14));
        }

        // 3. Перевіряємо: чи може він взяти 6-ту книгу? (Має бути false)
        assertFalse(reader.canCheckoutBook(), "Читач не повинен могти взяти 6-ту книгу");
        System.out.println("Тест на ліміт книг пройдено!");
    }
}