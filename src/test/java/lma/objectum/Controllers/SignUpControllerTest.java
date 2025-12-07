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

class SignUpControllerTest extends ApplicationTest {

    private SignUpController controller;

    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResult;

    @BeforeEach
    void setUp() throws Exception {

        controller = Mockito.spy(new SignUpController());

        controller.registerButton = new Button(); // cac thuoc tinh protected, ko can getter/setter
        controller.backTologinButton = new Button();
        controller.usernameTextField = new TextField();
        controller.passwordTextField = new PasswordField();
        controller.firstnameTextField = new TextField();
        controller.lastnameTextField = new TextField();
        controller.registerMessageLabel = new Label();

        mockConnection = mock(Connection.class);
        mockStatement = mock(PreparedStatement.class);
        mockResult = mock(ResultSet.class);

        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement);
        when(mockStatement.executeUpdate()).thenReturn(1); // executeUpdate() tra ve so dong bi anh huong boi lenh SQL. o day tra ve 1 de gia lap da insert 1 user moi.
        when(mockStatement.executeQuery()).thenReturn(mockResult);

        // gia lap dtb Connection
        Class<?> dbClass = DatabaseConnection.class;
        Constructor<?> ctor = dbClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        Object instance = ctor.newInstance();

        Field linkField = dbClass.getDeclaredField("databaseLink");
        linkField.setAccessible(true);
        linkField.set(instance, mockConnection);

        Field instField = dbClass.getDeclaredField("instance");
        instField.setAccessible(true);
        instField.set(null, instance);
    }

    @Test
    void testRegisterEmptyFields() throws Exception {

        Platform.runLater(() -> {
            controller.usernameTextField.setText("");
            controller.passwordTextField.setText("");
            controller.firstnameTextField.setText("");
            controller.lastnameTextField.setText("");

            try { controller.registerButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Please enter full fields!", controller.registerMessageLabel.getText());
        });

        Thread.sleep(1000);
    }

    @Test
    void testRegisterUsernameExists() throws Exception {

        when(mockResult.next()).thenReturn(true); // username da ton tai

        Platform.runLater(() -> {
            controller.usernameTextField.setText("admin1");
            controller.passwordTextField.setText("password");
            controller.firstnameTextField.setText("Admin");
            controller.lastnameTextField.setText("Admin");

            try { controller.registerButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Username has already existed. Please choose a different username.",
                    controller.registerMessageLabel.getText());
        });

        Thread.sleep(1000);
    }

    @Test
    void testRegisterSuccess() throws Exception {

        when(mockResult.next()).thenReturn(false); // username chua ton tai, dang tao moi

        Platform.runLater(() -> {
            controller.usernameTextField.setText("user1");
            controller.passwordTextField.setText("user1");
            controller.firstnameTextField.setText("Trieu");
            controller.lastnameTextField.setText("Cvn");

            try { controller.registerButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Registered successfully!", controller.registerMessageLabel.getText());
        });

        Thread.sleep(1000);
    }
}
