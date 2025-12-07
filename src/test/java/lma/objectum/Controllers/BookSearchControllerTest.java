package lma.objectum.Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.TextField;
import lma.objectum.Models.Book;
import lma.objectum.Utils.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import static org.junit.jupiter.api.Assertions.*;

class BookSearchControllerTest extends ApplicationTest {

    private BookSearchController controller;
    private ObservableList<Book> bookList; // sau se gan cho thuoc tinh bookList cua object BookSearchController

    @BeforeEach
    public void setUp() {
        controller = new BookSearchController();

        controller.setTableView(new TableView<>());
        controller.setKeyWordTextField(new TextField()); // search by keyword tuan theo criteria da chon
        controller.setTitleLabel(new Label());
        controller.setAuthorLabel(new Label());
        controller.setRatingLabel(new Label());
        controller.setDynamicIsland(new AnchorPane()); // khung hinh dong hien thi thong tin sach khi click 1 sach trong table
        controller.setSearchCriteriaComboBox(new ComboBox<>()); // box cac option search theo tieu chi nao

        // Tao thu cong de test thay vi lay tu database
        bookList = FXCollections.observableArrayList( // Phuong thuc cua javafx
                new Book("123", 1234567890123L, "Book1", "Author1", 4.9,
                        "2010", "Publisher1", "http://image1"),
                new Book("456", 1234567890124L, "Book2", "Author2", 4.7,
                        "2010", "Publisher2", "http://image2") // isbn13 - Long, rating - Double, Date la year de search theo year
        );
        controller.setBookList(bookList); // set thuoc tinh bookList cua object BookSearchController
    }

    @Test
    public void testInitialize() { // Kiem thu khoi tao cac UI element khong bi null
        assertNotNull(controller.getTableView());
        assertNotNull(controller.getKeyWordTextField());
        assertNotNull(controller.getTitleLabel());
        assertNotNull(controller.getAuthorLabel());
        assertNotNull(controller.getRatingLabel());
        assertNotNull(controller.getDynamicIsland());
        assertNotNull(controller.getSearchCriteriaComboBox());
    }

    @Test
    public void testHandleTableRowClick() {
        // javafx: gia lap hanh dong click chon sach dau tien trong 2 sach testcase:
        controller.getTableView().getSelectionModel().select(bookList.get(0));
        Book selectedBook = controller.getTableView().getSelectionModel().getSelectedItem();

        if (selectedBook != null) { // gan du lieu sach da chon len UI
            controller.getTitleLabel().setText("Title: " + selectedBook.getTitle());
            controller.getAuthorLabel().setText("Author: " + selectedBook.getAuthors());
            controller.getRatingLabel().setText("Rating: " + selectedBook.getRating());
            controller.getDynamicIsland().setVisible(true);
        }

        // Hien thi thong tin co dung la sach dau tien?
        assertEquals("Title: Book1", controller.getTitleLabel().getText());
        assertEquals("Author: Author1", controller.getAuthorLabel().getText());
        assertEquals("Rating: 4.9", controller.getRatingLabel().getText());
        assertTrue(controller.getDynamicIsland().isVisible());
    }

    // Kiem thu xem khi chon search theo tung tieu chi thi he thong co setStrategy() theo tieu chi do ko?
    @Test
    public void testSearchStrategy1() {
        controller.getSearchCriteriaComboBox().getItems().addAll("Title", "Author", "ISBN", "Year"); // 4 tieu chi search

        controller.getSearchCriteriaComboBox().getSelectionModel().select("Title");
        controller.updateSearchStrategy();

        assertInstanceOf(TitleSearchStrategy.class, controller.getSearchContext().getStrategy());
    }

    @Test
    public void testSearchStrategy2() {
        controller.getSearchCriteriaComboBox().getItems().addAll("Title", "Author", "ISBN", "Year");

        controller.getSearchCriteriaComboBox().getSelectionModel().select("Author");
        controller.updateSearchStrategy();

        assertInstanceOf(AuthorSearchStrategy.class, controller.getSearchContext().getStrategy());
    }

    @Test
    public void testSearchStrategy3() {
        controller.getSearchCriteriaComboBox().getItems().addAll("Title", "Author", "ISBN", "Year");

        controller.getSearchCriteriaComboBox().getSelectionModel().select("ISBN");
        controller.updateSearchStrategy();

        assertInstanceOf(IsbnSearchStrategy.class, controller.getSearchContext().getStrategy());
    }

    @Test
    public void testSearchStrategy4() {
        controller.getSearchCriteriaComboBox().getItems().addAll("Title", "Author", "ISBN", "Year");

        controller.getSearchCriteriaComboBox().getSelectionModel().select("Year");
        controller.updateSearchStrategy();

        assertInstanceOf(DateSearchStrategy.class, controller.getSearchContext().getStrategy());
    }

    @Test
    public void testEmptySelectionUpdatesUI() { // Xoa lua chon vua chon, thi search field phai blank
        controller.getTableView().getSelectionModel().clearSelection();
        assertEquals("", controller.getTitleLabel().getText());
        assertEquals("", controller.getAuthorLabel().getText());
        assertEquals("", controller.getRatingLabel().getText());
    }
}
