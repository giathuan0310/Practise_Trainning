package vn.longvan.tranning.spring.user.controller;

import org.primefaces.model.FilterMeta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import vn.longvan.tranning.spring.user.exception.UserAlreadyExistException;
import vn.longvan.tranning.spring.user.exception.UserNotExistException;
import vn.longvan.tranning.spring.user.manager.UserManager;
import vn.longvan.tranning.spring.user.model.User;

import java.util.List;
import java.util.Map;

@Component
public class UserController {

    @Autowired
    private UserManager userManager;

    public void createUser(User user) throws UserAlreadyExistException {
        userManager.createUser(user);
    }

//    public List<User> getAllUsers() {
//        return userManager.getAllUser();
//    }

    public User getUserById(String id) {
        return userManager.getUser(id);
    }

    // Phương thức mới để cập nhật toàn bộ thông tin User từ dialog Chi Tiết
    public void updateUserDetail(User user) throws UserNotExistException {
        // Cần triển khai logic này trong UserManager (hoặc gọi changeUserName nếu chỉ cập nhật tên)
        // Nếu user thay đổi cả Tên và Ngày sinh, bạn cần một phương thức mới trong UserManager
        userManager.updateUser(user);
    }

    public void deleteUser(String userId) throws UserNotExistException {
        userManager.deleteUser(userId);
    }

    public List<User> getUsersLazy(int first, int pageSize, String sortField, int sortOrder, Map<String, FilterMeta> filters) {
        return userManager.getUsersLazy(first, pageSize, sortField, sortOrder, filters);
    }

    public long countUsers(Map<String, org.primefaces.model.FilterMeta> filters) {
        return userManager.countUsers(filters);
    }


}
