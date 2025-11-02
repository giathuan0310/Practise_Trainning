package vn.longvan.tranning.spring.user.bean;

import org.primefaces.model.LazyDataModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import vn.longvan.tranning.spring.user.controller.UserController;
import vn.longvan.tranning.spring.user.exception.UserAlreadyExistException;
import vn.longvan.tranning.spring.user.exception.UserNotExistException;
import vn.longvan.tranning.spring.user.model.User;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import java.io.Serializable;
import java.util.List;


@Component("userBean") // ✅ Spring quản lý
@Scope("session")      // ✅ Tương đương @SessionScoped
public class UserBean implements Serializable {

    @Autowired
    private UserController userController;

    private LazyDataModel<User> lazyModel;
    private User newUser = new User();
    private User selectedUser;

    @PostConstruct
    public void init() {
        System.out.println("✅ Spring đã khởi tạo UserBean!");
        // KHỞI TẠO LAZYDATAMODEL MỚI
        this.lazyModel = new LazyUserDataModel(userController);
    }


    public void saveUser() {
        try {
            userController.createUser(newUser);
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Thành công", "Thêm người dùng thành công!"));
            newUser = new User(); // Reset form
            lazyModel.setRowCount(-1);
        } catch (UserAlreadyExistException e) {
            FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Lỗi", e.getMessage()));
        }
    }

    /**
     * Phương thức mới để cập nhật chi tiết User (Tên và Ngày sinh) từ component/dialog chung
     */
    public void updateUserDetail() {
        if (selectedUser != null) {
            try {
                // Gọi phương thức cập nhật mới trong Controller
                userController.updateUserDetail(selectedUser);
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Thành công", "Cập nhật chi tiết người dùng thành công!"));


            } catch (UserNotExistException e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Lỗi", e.getMessage()));
            }
        }
    }

    public void deleteUser() {
        if (selectedUser != null) {
            try {
                userController.deleteUser(selectedUser.getId());
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_INFO, "Thành công", "Xóa người dùng thành công!"));
                selectedUser = null;
                lazyModel.setRowCount(-1);
            } catch (UserNotExistException e) {
                FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Lỗi", e.getMessage()));
            }
        }
    }


    public void onRowSelect() {
        System.out.println("Selected: " + (selectedUser != null ? selectedUser.getId() : "null"));
    }

// --- Getters và Setters cho các thuộc tính (cần thiết cho JSF) ---

    public LazyDataModel<User> getLazyModel() {
        return lazyModel;
    }

    public User getNewUser() {
        return newUser;
    }

    public void setNewUser(User newUser) {
        this.newUser = newUser;
    }

    public User getSelectedUser() {
        return selectedUser;
    }

    public void setSelectedUser(User selectedUser) {
        this.selectedUser = selectedUser;
    }

}
