package vn.longvan.tranning.user.test;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.AutoConfigureDataMongo;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import vn.longvan.tranning.spring.user.exception.UserAlreadyExistException;
import vn.longvan.tranning.spring.user.exception.UserNotExistException;
import vn.longvan.tranning.spring.user.model.User;
import vn.longvan.tranning.spring.user.manager.UserManager;

import java.util.UUID;

// Loại bỏ import này để sử dụng Assertions tiêu chuẩn của JUnit 5
// import static org.springframework.test.util.AssertionErrors.assertEquals;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = SpringTrainingApplication.class)
@AutoConfigureDataMongo
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class TestUserManager {

    @Autowired
    UserManager userManager;

    User createUser;
    private final String initialName = "TestUserSetup";
    private final String updatedName = "TestUserUpdated";


    @Test
    @Order(1)
    public void setup() {
        createUser = new User();
        createUser.setId(UUID.randomUUID().toString());

        // SỬA LỖI: Sử dụng trường lớp (Field) initialName
        // Đã xóa khai báo String initialName = "TestUserSetup";
        createUser.setName(initialName);
    }

    @Test
    @Order(2)
    @DisplayName("Test Tạo/Lấy và Lỗi User đã tồn tại")
    public void testCreateUser() {
        // 1. **Create user.**
        assertDoesNotThrow(() -> userManager.createUser(createUser),
                "User phải được tạo thành công.");

        // 2. **Get user kiểm tra thông tin trả về.**
        User createdUser = userManager.getUser(createUser.getId());
        assertNotNull(createdUser, "User phải được tìm thấy sau khi tạo.");

        // SỬ DỤNG ASSERTION CỦA JUNIT 5
        assertEquals(initialName, createdUser.getName(), "Tên user phải khớp.");

        // 3. **Test tạo user đã tồn tại** (Kiểm tra UserAlreadyExistException)
        assertThrows(UserAlreadyExistException.class,
                () -> userManager.createUser(createUser),
                "Phải ném ra UserAlreadyExistException khi cố gắng tạo lại user đã tồn tại.");
    }

    @Test
    @Order(3)
    @DisplayName("Test Đổi tên và Lỗi User không tồn tại khi Update")
    public void testUpdateUserName() {
        // 1. **Change user name.**
        assertDoesNotThrow(() -> userManager.changeUserName(createUser.getId(), updatedName),
                "Tên user phải được cập nhật thành công.");

        // 2. **Get user kiểm tra tên user**
        User updatedUser = userManager.getUser(createUser.getId());
        assertNotNull(updatedUser, "User vẫn phải tồn tại sau khi cập nhật.");

        // SỬ DỤNG ASSERTION CỦA JUNIT 5
        assertEquals(updatedName, updatedUser.getName(), "Tên user phải là tên mới.");

        // Cập nhật lại đối tượng tạm
        createUser.setName(updatedName);

        // 3. **Change user name không tồn tại** (Kiểm tra UserNotExistException)
        String nonExistentId = UUID.randomUUID().toString();
        assertThrows(UserNotExistException.class,
                () -> userManager.changeUserName(nonExistentId, "NonExistentName"),
                "Phải ném ra UserNotExistException khi cập nhật user không tồn tại.");
    }

    @Test
    @Order(4)
    @DisplayName("Test Xóa và Lỗi User không tồn tại khi Delete")
    public void testDeleteUser() {
        // 1. **Thực hiện xóa user**
        assertDoesNotThrow(() -> userManager.deleteUser(createUser.getId()),
                "User phải được xóa thành công.");

        // 2. **Get user kiểm tra tên user có bằng null**
        User deletedUser = userManager.getUser(createUser.getId());
        assertNull(deletedUser, "User phải là NULL sau khi xóa.");

        // 3. **Xóa user không tồn tại** (Kiểm tra UserNotExistException)
        assertThrows(UserNotExistException.class,
                () -> userManager.deleteUser(createUser.getId()), // ID đã bị xóa
                "Phải ném ra UserNotExistException khi xóa lại user đã bị xóa.");
    }
}