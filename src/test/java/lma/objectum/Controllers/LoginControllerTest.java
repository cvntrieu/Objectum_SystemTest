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
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.sql.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(ApplicationExtension.class) // Tranh loi Not On FX app thread
class LoginControllerTest extends ApplicationTest {

    private LoginController controller;

    private Connection mockConnection;
    private PreparedStatement mockStatement;
    private ResultSet mockResult;

    @BeforeEach
    void setup() throws Exception {

        // Testmode true de vo hieu hoa PauseTransition 3s trong LoginController, goi luon showHomePage() giup test chay nhanh
        // Neu ko, testfx ket thuc test truoc khi PauseTransition goi showHomePage() -> Luon fail test khi signIn admin va member
        LoginController.TEST_MODE = true;

        controller = Mockito.spy(new LoginController());

        controller.setUsernameTextField(new TextField());
        controller.setPasswordTextField(new PasswordField());
        controller.setLogInButton(new Button());
        controller.setRegisterButton(new Button());
        controller.setCancelButton(new Button());
        controller.setLoginMessageLabel(new Label());
        controller.setBrandingImageView(new ImageView());

        // Trong DatabaseConnection (singleton), constr tao databaseLink theo local Mysql, getInstance() & getConnection() dung databaseLink do
        // Mockito tao ra cac object gia rong:
        mockConnection = mock(Connection.class); // Fake connection tao bang Mockito thay vi ket noi sql that
        mockStatement = mock(PreparedStatement.class); // prepared ("Select ... from" - sql)
        mockResult = mock(ResultSet.class);
        // Ko dc chay truc tiep prepareStatement ma phai mock (mo phong gia vo co du lieu):
        when(mockConnection.prepareStatement(anyString())).thenReturn(mockStatement); // Bat chuoc mysql, nhung moi cau sql chay qua mockstatement - la PrepareStatement gia lap, SQL query chay dc ma ko can dtb
        when(mockStatement.executeQuery()).thenReturn(mockResult); // Thay vi truy van dtb that, tra ve mockResult - ResultSet gia lap

        // mock database connection - Ky thuat Reflection de goi private constructor, tao instance gia lap
        Class<?> dbClass = DatabaseConnection.class; // dung class<?> vi ko can qtam kieu, chi can vay de lay class object dai dien dtb, du dung cho reflection:
        // Lay private constructor (ko tham so) cua singleton database:
        // Constructor<?> la 1 object thuoc Java Reflection, dai dien cho 1 constr trong class (bat ki class nao)
        Constructor<?> ctor = dbClass.getDeclaredConstructor(); // getDeclaredConstr() lay dc private constr cua singleton (ko the lay truc tiep private constr ma phai nhu nay)
        ctor.setAccessible(true); // bo gioi han private de goi newInstance() tren constr:
        // Tao 1 instance gia lap de sau nay gan field private databaseLink thanh mockConnection:
        Object testInstance = ctor.newInstance(); // Uses the constructor represented by this Constructor object to initialize a new instance of the constructor's declaring class

        // A Field provides information about, and dynamic access to, a single field of a class or an interface. The reflected field may be a class (static) field or an instance field.
        Field linkField = dbClass.getDeclaredField("databaseLink"); // Lay private field - thuoc tinh databaseLink cua dtb
        linkField.setAccessible(true); // Cho phep truy cap databaseLink (binh thuong ko truy cap dc databaseLink vi private, ko co getter/setter):
        // Gan gia tri cho field databaseLink cua doi tuong testInstance:
        linkField.set(testInstance, mockConnection); // this.databaseLink = mockConnection ben trong testInstance => testInstance.getConnection() = mockConnection

        Field instField = dbClass.getDeclaredField("instance"); // Lay field static instance trong DtbConnection.java - la singleton instance ma app that dung trong getInstance()
        instField.setAccessible(true); // cho phep truy cap private static instance:
        instField.set(null, testInstance); // DtbConnection.instance = testInstance vua tao, ko pr singleton goc (tham so 1 (obj) la null vi field static thi ko thuoc obj cu the)

        // Phai vo hieu hoa viec mo UI, chi kiem logic, neu ko voi file nay khi chay test se bi loi java.util.concurrent.TimeoutException:
        // (mock void method, Mockito)
        doNothing().when(controller).showHomePage();
        doNothing().when(controller).showAdminHomePage();
    }

    @Test
    void testLoginEmptyFields() throws Exception { // ko throw Exception thi cau lenh sleep bao loi thieu handle exception :((
        // Platform.runLater() - dam bao chay trong thread JavaFX - ko co se bi loi Toolkit not initialized
        Platform.runLater(() -> {
            controller.getUsernameTextField().setText("");
            controller.getPasswordTextField().setText("");

            // Ko can truyen ActionEvent vao ma chi dang test logic dang nhap -> tham so event null:
            try {
                controller.loginButtonOnAction(null); // validateLogin() -> mock dtb (giong logic login) -> ko thay tai khoan
            }
            catch (Exception ignored) {}
            // neu LoginController throws exception, test co the bi fail ngay khi cac methods chua run test het -> try catch dam bao test ko dung dot ngot: ignore exception

            assertEquals("Please enter Username and Password!",
                    controller.getLoginMessageLabel().getText());
        });

        Thread.sleep(200); // ko hien thi UI nen de sleep ngan
    }

    @Test
    void testLoginUsernameNotFound() throws Exception {

        // Truoc do, mockResult = mock(ResultSet.class) - tao ra 1 ResultSet gia lap chu ko pr tu MySQL
        // Goi .next() thi tra ve false tuc la gia lap case 'username not found'
        when(mockResult.next()).thenReturn(false);

        Platform.runLater(() -> {
            controller.getUsernameTextField().setText("unknown");
            controller.getPasswordTextField().setText("123");

            try { controller.loginButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Username not found.", controller.getLoginMessageLabel().getText()); // message hien thi dung ko?
        });

        Thread.sleep(200);
    }

    @Test
    void testLoginWrongPassword() throws Exception {

        when(mockResult.next()).thenReturn(true); // case nay co username, chi la sai pass
        when(mockResult.getString("password"))
                .thenReturn("$2a$10$abcdefghijklmnopqrstuv1234567890wronghash"); // tao 1 hash sai
        when(mockResult.getString("role")).thenReturn("member");
        when(mockResult.getInt("id")).thenReturn(5);

        Platform.runLater(() -> {
            controller.getUsernameTextField().setText("user1");
            controller.getPasswordTextField().setText("wrongpass");

            try { controller.loginButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Invalid login. Please try again.",
                    controller.getLoginMessageLabel().getText());
        });

        Thread.sleep(200);
    }

    @Test
    void testLoginSuccessMember() throws Exception {

        String passwordHash = org.mindrot.jbcrypt.BCrypt.hashpw("trieucvn",
                org.mindrot.jbcrypt.BCrypt.gensalt()); // tao 1 pass dung va hash

        when(mockResult.next()).thenReturn(true);
        when(mockResult.getString("password")).thenReturn(passwordHash);
        when(mockResult.getString("role")).thenReturn("member");
        when(mockResult.getInt("id")).thenReturn(1); // Lay random cho co

        Platform.runLater(() -> {
            controller.getUsernameTextField().setText("trieucvn");
            controller.getPasswordTextField().setText("trieucvn"); // lay dung hash pass o tren

            try { controller.loginButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Login Member successful! Welcome!",
                    controller.getLoginMessageLabel().getText());

            try {
            // Kiem tra controller co goi showHomePage() it nhat 1 lan chua:
                verify(controller, atLeastOnce()).showHomePage();
            } catch (IOException e) { throw new RuntimeException(e); }
        });

        Thread.sleep(200);
    }

    @Test
    void testLoginSuccessAdmin() throws Exception {

        String passwordHash = org.mindrot.jbcrypt.BCrypt.hashpw("admin1",
                org.mindrot.jbcrypt.BCrypt.gensalt());

        when(mockResult.next()).thenReturn(true);
        when(mockResult.getString("password")).thenReturn(passwordHash);
        when(mockResult.getString("role")).thenReturn("admin");
        when(mockResult.getInt("id")).thenReturn(10);

        Platform.runLater(() -> {
            controller.getUsernameTextField().setText("admin1");
            controller.getPasswordTextField().setText("admin1");

            try { controller.loginButtonOnAction(null); } catch (Exception ignored) {}

            assertEquals("Login Admin successful! Welcome!",
                    controller.getLoginMessageLabel().getText());
            verify(controller, atLeastOnce()).showAdminHomePage();
        });

        Thread.sleep(200);
    }
}
