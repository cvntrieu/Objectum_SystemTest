package lma.objectum.Controllers;

import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import lma.objectum.Database.DatabaseConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)

class EditBookControllerTest extends ApplicationTest {

    EditBookController controller;

    Connection mockConnection;
    PreparedStatement mockCheckStatement;
    PreparedStatement mockUpdateStatement;
    ResultSet mockResult;

    @BeforeEach
    void setup() throws Exception {

        controller = Mockito.spy(new EditBookController());

        controller.avataImage = new ImageView();
        controller.avataButton = new Button();
        controller.backButton = new Button();
        controller.imageTextField = new TextField();
        controller.editButton = new Button();
        controller.titleTextField = new TextField();
        controller.authorTextField = new TextField();
        controller.publicationYearTextField = new TextField();
        controller.publisherTextField = new TextField();
        controller.quantityTextField = new TextField();
        controller.ratingTextField = new TextField();
        controller.isbn13TextField = new TextField();
        controller.editBookMessageLabel = new Label();

        mockConnection = mock(Connection.class);
        // 2 statement ứng với 2 lệnh SQL Select & Update:
        mockCheckStatement = mock(PreparedStatement.class);
        mockUpdateStatement = mock(PreparedStatement.class);
        mockResult = mock(ResultSet.class);

        String checkBookQuery = "SELECT * FROM books WHERE ISBN13 = ?";
        String updateBookQuery = "UPDATE books SET Title = ?, Author = ?, PublicationYear = ?, Publisher = ?, Quantity = ?, Rating = ?, ImageUrlS = ? WHERE ISBN13 = ?";

        when(mockConnection.prepareStatement(checkBookQuery)).thenReturn(mockCheckStatement);
        when(mockConnection.prepareStatement(updateBookQuery)).thenReturn(mockUpdateStatement);
        when(mockCheckStatement.executeQuery()).thenReturn(mockResult);

        when(mockResult.next()).thenReturn(true);
        when(mockResult.getString("Title")).thenReturn("Old Title");
        when(mockResult.getString("Author")).thenReturn("Old Author");
        when(mockResult.getInt("PublicationYear")).thenReturn(2010);
        when(mockResult.getString("Publisher")).thenReturn("Old Publisher");
        when(mockResult.getInt("Quantity")).thenReturn(5);
        when(mockResult.getDouble("Rating")).thenReturn(3.5);
        when(mockResult.getString("ImageUrlS")).thenReturn("old.jpg");

        when(mockUpdateStatement.executeUpdate()).thenReturn(1); // Insert sach done

        Class<?> dbClass = DatabaseConnection.class;
        Constructor<?> ctor = dbClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object testInstance = ctor.newInstance();
        Field linkField = dbClass.getDeclaredField("databaseLink");
        linkField.setAccessible(true);
        linkField.set(testInstance, mockConnection);
        Field instField = dbClass.getDeclaredField("instance");
        instField.setAccessible(true);
        instField.set(null, testInstance);
    }

    @Test
    void testUpdateTitle() throws Exception {

        // Theo nhu EditBookController, khi edit title, can dien 2 field la isbn13 va new title
        controller.isbn13TextField.setText("1234567890123");
        controller.titleTextField.setText("New Title");

        Platform.runLater(() -> {
            controller.editButtonOnAction();
            assertEquals("Book updated successfully!", controller.editBookMessageLabel.getText());
            assertTrue(controller.editBookMessageLabel.getStyleClass().contains("success-label"));
            // Các fields dành cho việc update cần được clear sau khi update xong:
            assertEquals("", controller.titleTextField.getText());
            assertEquals("", controller.isbn13TextField.getText());
        });

        Thread.sleep(1000);
    }
}
