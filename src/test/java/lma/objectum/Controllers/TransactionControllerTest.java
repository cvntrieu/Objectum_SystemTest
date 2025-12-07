package lma.objectum.Controllers;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import lma.objectum.Models.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.testfx.framework.junit5.ApplicationTest;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(org.testfx.framework.junit5.ApplicationExtension.class) // Hoc cong cu testfx & chay mockqito
class TransactionControllerTest extends ApplicationTest { // extends ApplicationTest de chay ca UI. Test Borrow and Return

    private TransactionController transactionController;

    @BeforeEach
    void setUp() {
        transactionController = new TransactionController();

        transactionController.setISBN13_borrow(new TextField());
        transactionController.setISBN13_return(new TextField());
        transactionController.setBorrowButton(new Button());
        transactionController.setReturnButton(new Button());
        transactionController.setQrImageView(new ImageView());
    }

    @Test
    void testPrefillData() { // Test xem co gan dc isbn13 vao textfield ko?
        long isbn13 = 1234567890123L;
        transactionController.prefillData(isbn13); // setText cho TextField Isbn13_borrow
        assertEquals(String.valueOf(isbn13), transactionController.getISBN13_borrow().getText());
    }

    @Test
    void testBorrowBookwithEmptyISBN13() throws Exception {
        Platform.runLater(() -> { // phai runLater neu ko se loi java.lang.IllegalStateException: Not on FX application thread; currentThread = main
            transactionController.getISBN13_borrow().setText(""); // borrow nhung ko dien isbn13 (empty isbn13)
            // spy(object) chay code that, nhung Tao ra ban sao giam sat cua doi tuong that transactionController de theo doi method nao dc goi, va verify method
            // spy object chay that borrowBook ktra logic borrow, nhung bo qua cac ham co truy van Database, van theo doi dc showCustomAlert
            TransactionController spyController = Mockito.spy(transactionController); // transactionController phu thuoc db,
            spyController.borrowBook(); // test borrow
            // verify chi chay voi spy object: cho phep kiem tra ham showCustomAlert dc goi chua va dung tham so hay ko, eq(param) la tham so truyen vao phai dung la param
            verify(spyController).showCustomAlert(eq("Error"), // eq("Error"), neu khac "Error" thi failed test
                    eq("Please enter a valid ISBN13."), eq(false)); // TransactionController.showCustomAlert(title, message, isSuccess)
        }); // "Please enter a valid ISBN13." -> message is isbn13 empty trong TransactionController.java

        Thread.sleep(1000); // cho hien thi UI
    }

    @Test
    void testBorrowBookwithInvalidISBN13() throws Exception {
        Platform.runLater(() -> {
            transactionController.getISBN13_borrow().setText("INVALID_ISBN");
            TransactionController spyController = Mockito.spy(transactionController);
            spyController.borrowBook();
            verify(spyController).showCustomAlert(eq("Error"),
                    eq("Invalid ISBN13 format."), eq(false));
        });

        Thread.sleep(1000);
    }

    @Test
    void testScanQRCodewithValidBook() throws Exception {
        Book book = new Book();
        book.setIsbn("1234567890123");
        book.setIsbn_13(Long.valueOf("1234567890123"));
        book.setTitle("Test Book");
        book.setAuthors("Test Author");
        book.setRating(4.5);
        book.setDate("2010-01-01");
        book.setPublisher("Test Publisher");

        TransactionController spyController = Mockito.spy(transactionController);
        ImageView imageView = spyController.getQrImageView(); // Lay ra doi tuong imageView da setUp() cho transactionController o tren
        spyController.setQrImageView(imageView); // va gan lai cho imageView cua spyController
        spyController.scanQRCode(book);
        assertNotNull(spyController.getQrImageView().getImage());
    }

    @Test
    void testReturnBookwithEmptyISBN13() throws Exception {
        Platform.runLater(() -> {
            transactionController.getISBN13_return().setText("");
            TransactionController spyController = Mockito.spy(transactionController);
            spyController.returnBook();
            verify(spyController).showCustomAlert(eq("Error"),
                    eq("Please enter a valid ISBN13."), eq(false));
        });

        Thread.sleep(1000);
    }

    @Test
    void testReturnBookwithInvalidISBN13() throws Exception {
        Platform.runLater(() -> {
            transactionController.getISBN13_return().setText("INVALID_ISBN");
            TransactionController spyController = Mockito.spy(transactionController);
            spyController.returnBook();
            verify(spyController).showCustomAlert(eq("Error"),
                    eq("Invalid ISBN13 format."), eq(false));
        });

        Thread.sleep(1000);
    }

    @Test
    void testReturnBookwithValidISBN13() throws Exception {
        Platform.runLater(() -> {
            transactionController.getISBN13_return().setText("1234567890123"); // valid isbn13 vua tao o tren
            SessionManager sessionManager = Mockito.mock(SessionManager.class);
            // mock: ko chay code/logic that cua lop phu thuoc he thong ngoai xac thuc SessionManager, chi can 1 sessionManager (tao 1 userID gia) tra ve de test logic cho lop transactionController:
            // (spy() - dung cho object chinh, chay code that dung de theo doi, verify method).
            when(sessionManager.getCurrentUserId()).thenReturn(1);

            TransactionController spyController = Mockito.spy(transactionController);
            try {
                // Moi khi spyController goi getTransactionId voi bat ki gia tri nao (de test ngau nhien) cho 2 tham so isbn13 va userId thi deu return TransactionID la 1
                // tuc la spyController dc thiet lap transactionId luon la 1
                doReturn(1).when(spyController).getTransactionId(anyLong(), anyInt());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            try {
                doReturn(new java.sql.Date(System.currentTimeMillis())).when(spyController).getDueDate(anyInt());
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
            spyController.returnBook(); // tao du du kien nhu tren (co id, co due date) thi coi nhu Success (chi can title = 'Success', con message thi anyString() cung dc):
        // transactionID va dueDate co de returnBook() hop le, success, chu ko them vao database
            verify(spyController).showCustomAlert(eq("Success"), anyString(), eq(true)); // anyString(): Ko quan tam message (trả muộn thì còn hiển thị thêm tiền phạt), chỉ cần title Success là đc
        });

        Thread.sleep(1000);
    }
}
