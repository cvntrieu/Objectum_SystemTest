package lma.objectum.Controllers;

import lma.objectum.Database.DatabaseConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class)
class RemoveMembersTest {

    private RemoveMembers controller;

    private Connection mockConnection;
    private PreparedStatement mockCheckUserStatement;
    private PreparedStatement mockDeleteUserStatement;
    private ResultSet mockUserResult;

    @BeforeEach
    void setup() throws Exception {

        controller = new RemoveMembers();

        controller.deleteTextField = new TextField();
        controller.deleteMemberMessageLabel = new Label();

        mockConnection = mock(Connection.class);
        mockCheckUserStatement = mock(PreparedStatement.class);
        mockDeleteUserStatement = mock(PreparedStatement.class);
        mockUserResult = mock(ResultSet.class);

        Constructor<?> ctor = DatabaseConnection.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object testInstance = ctor.newInstance();
        Field linkField = DatabaseConnection.class.getDeclaredField("databaseLink");
        linkField.setAccessible(true);
        linkField.set(testInstance, mockConnection);
        Field instField = DatabaseConnection.class.getDeclaredField("instance");
        instField.setAccessible(true);
        instField.set(null, testInstance);
    }

    @Test
    void testRemoveMember() throws Exception {

        when(mockConnection.prepareStatement("SELECT * FROM useraccount WHERE username = ?")).thenReturn(mockCheckUserStatement);
        when(mockCheckUserStatement.executeQuery()).thenReturn(mockUserResult);
        when(mockUserResult.next()).thenReturn(true);
        when(mockUserResult.getString("role")).thenReturn("member");
        when(mockUserResult.getInt("account_id")).thenReturn(1);
        when(mockConnection.prepareStatement("DELETE FROM useraccount WHERE username = ?")).thenReturn(mockDeleteUserStatement);
        when(mockDeleteUserStatement.executeUpdate()).thenReturn(1);

        Platform.runLater(() -> {
            try {
                controller.deleteTextField.setText("usernameToDelete");
                controller.deleteButtonOnAction();
                assertEquals("Member deleted successfully!", controller.deleteMemberMessageLabel.getText());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        Thread.sleep(1000);
    }
}
