package com.library;

import java.util.List;

public interface ILendingService {
    // Метод: Видати книгу читачеві
    // Приймає ID читача та ISBN книги, повертає true, якщо все ок
    boolean checkoutBook(String readerId, String isbn);

    // Метод: Повернути книгу
    void returnBook(String loanId);

    // Метод: Отримати список книг, які зараз у читача
    List<BookDTO> getReaderLoans(String readerId);
}