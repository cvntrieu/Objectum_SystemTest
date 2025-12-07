package lma.objectum.Controllers;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import lma.objectum.Database.DatabaseConnection;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(ApplicationExtension.class)

class EditMembersTest extends ApplicationTest {

    private EditMembers controller;

    private Connection mockConnection;
    private PreparedStatement mockSelectStatement;
    private PreparedStatement mockUpdateStatement;
    private ResultSet mockResult;

    @BeforeEach
    void setup() throws Exception {

        controller = new EditMembers();

        controller.editTextField = new TextField(); // ko khoi tao thi loi this.controller.editTextField" is null
        controller.editMessageLabel = new Label();

        mockConnection = mock(Connection.class);
        mockSelectStatement = mock(PreparedStatement.class);
        mockUpdateStatement = mock(PreparedStatement.class);
        mockResult = mock(ResultSet.class);

        String query = "SELECT role FROM useraccount WHERE username = ?";
        String updateQuery = "UPDATE useraccount SET role = 'admin' WHERE username = ?";

        when(mockConnection.prepareStatement(query)).thenReturn(mockSelectStatement);
        when(mockSelectStatement.executeQuery()).thenReturn(mockResult);
        when(mockConnection.prepareStatement(updateQuery)).thenReturn(mockUpdateStatement);
        when(mockUpdateStatement.executeUpdate()).thenReturn(1);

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
    void testMemberToAdmin() throws Exception {

        when(mockResult.next()).thenReturn(true); // gia lap dtb co ton tai dong du lieu cua user can edit role
        when(mockResult.getString("role")).thenReturn("member"); // gia lap user co role = 'member'
        Platform.runLater(() -> {
            controller.editTextField.setText("trieucvn"); // member trieucvn
            try { controller.toAdminButtonOnAction(); } catch (Exception ignored) {}
            assertEquals("Role updated to Admin successfully!", controller.editMessageLabel.getText());
        });

        Thread.sleep(1000);
    }
}
