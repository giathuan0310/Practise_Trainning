package vn.longvan.tranning.spring.user.datafetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsMutation;
import com.netflix.graphql.dgs.InputArgument;
import org.springframework.beans.factory.annotation.Autowired;
import vn.longvan.tranning.spring.user.exception.UserAlreadyExistException;
import vn.longvan.tranning.spring.user.exception.UserNotExistException;
import vn.longvan.tranning.spring.user.manager.UserManager;
import vn.longvan.tranning.spring.user.model.User;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Map;

@DgsComponent
public class UserMutation {

    @Autowired
    private UserManager userManager;

    /**
     * Tương ứng với Mutation: createUser(user: UserInput!)
     */
    @DgsMutation
    public User createUser(@InputArgument("user") Map<String, Object> userInput) {
        try {
            User user = new User();
            user.setId((String) userInput.get("id"));
            user.setName((String) userInput.get("name"));

            // Parse birthDay thủ công nếu có
            Object birthDayObj = userInput.get("birthDay");
            if (birthDayObj != null) {
                String birthStr = birthDayObj.toString();
                try {
                    LocalDate localDate = LocalDate.parse(birthStr);
                    Date birthDate = Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
                    user.setBirthDay(birthDate);
                } catch (Exception e) {
                    throw new RuntimeException("Định dạng ngày sinh không hợp lệ. Dạng hợp lệ: yyyy-MM-dd");
                }
            }

            // UserManager sẽ tự động tạo ID nếu nó là null/empty
            userManager.createUser(user);
            // Trả về đối tượng User sau khi tạo (đã có Created/Updated date và ID chính thức)
            return userManager.getUser(user.getId());
        } catch (UserAlreadyExistException e) {
            // Ném ra RuntimeException để GraphQL client nhận diện là lỗi
            throw new RuntimeException("Lỗi Tạo User: User với ID " + userInput.get("id") + " đã tồn tại.", e);
        }
    }

    /**
     * Tương ứng với Mutation: changeUserName(id: ID!, newName: String!)
     */
    @DgsMutation
    public Boolean changeUserName(@InputArgument String id, @InputArgument String newName) {
        try {
            userManager.changeUserName(id, newName);
            return true; // Thành công
        } catch (UserNotExistException e) {
            throw new RuntimeException("Lỗi Cập Nhật User: User với ID " + id + " không tồn tại.", e);
        }
    }

    /**
     * Tương ứng với Mutation: deleteUser(id: ID!)
     */
    @DgsMutation
    public Boolean deleteUser(@InputArgument String id) {
        try {
            userManager.deleteUser(id);
            return true; // Thành công
        } catch (UserNotExistException e) {
            throw new RuntimeException("Lỗi Xóa User: User với ID " + id + " không tồn tại.", e);
        }
    }
}