package com.library;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.AssertJUnit.assertEquals;

// Цей клас виконує обіцянки, дані в інтерфейсі ILendingService
public class LendingService implements ILendingService {

    // Це наша "іграшкова" база даних (зберігаємо все в пам'яті)
    private List<Book> bookStorage = new ArrayList<>();
    private List<Reader> readerStorage = new ArrayList<>();

    // Конструктор: одразу наповнимо "базу" тестовими даними
    public LendingService() {
        bookStorage.add(new Book("111", "Java Basics", "Author A"));
        bookStorage.add(new Book("222", "Advanced Java", "Author B"));
        readerStorage.add(new Reader("1", "Vika", "vika@test.com"));
    }

    @Override
    public boolean checkoutBook(String readerId, String isbn) {
        // 1. Шукаємо книгу в "базі"
        Optional<Book> bookOpt = bookStorage.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst();

        // 2. Шукаємо читача
        Optional<Reader> readerOpt = readerStorage.stream()
                .filter(r -> r.getId().equals(readerId)) // Тут може бути помилка, якщо поле id приватне. Зараз виправимо.
                .findFirst();

        if (bookOpt.isPresent() && readerOpt.isPresent()) {
            Reader reader = readerOpt.get();
            Book book = bookOpt.get();

            // 3. Перевіряємо, чи може він взяти книгу (бізнес-логіка з Reader)
            if (reader.canCheckoutBook()) {
                Loan newLoan = new Loan("L" + System.currentTimeMillis(), book, LocalDate.now(), 14);
                reader.addLoan(newLoan);
                System.out.println("Успіх: Книгу видано читачеві " + readerId);
                return true;
            }
        }
        System.out.println("Помилка: Неможливо видати книгу (або не знайдено, або ліміт)");
        return false;
    }

    @Override
    public void returnBook(String loanId) {
        // Поки що залишимо пустим, для цієї лаби головне видача
        System.out.println("Книгу повернуто (імітація)");
    }

    @Override
    public List<BookDTO> getReaderLoans(String readerId) {
        // Знаходимо читача
        Optional<Reader> readerOpt = readerStorage.stream()
                .filter(r -> r.getId().equals(readerId)) // Увага на поле id
                .findFirst();

        List<BookDTO> result = new ArrayList<>();

        if (readerOpt.isPresent()) {
            Reader reader = readerOpt.get();
            // Перетворюємо складні Loan у прості BookDTO (як вимагає методичка)
            for (Loan loan : reader.getActiveLoans()) {
                Book b = loan.getBook();
                result.add(new BookDTO(b.getIsbn(), b.getTitle(), b.getAuthor()));
            }
        }
        return result;
    }

    @Test
    public void testCheckoutFail_BookNotFound() {
        System.out.println("--- Тест: Спроба взяти неіснуючу книгу ---");

        // 1. Створюємо сервіс
        LendingService service = new LendingService();

        // 2. Пробуємо видати книгу з вигаданим ISBN "99999", якої немає в базі
        boolean result = service.checkoutBook("1", "99999");

        // 3. Перевіряємо: результат має бути FALSE (бо книги немає)
        assertFalse(result, "Сервіс не повинен видати книгу, якої не існує!");

        System.out.println("Тест пройдено: Система правильно відмовила у видачі.");
    }
}

