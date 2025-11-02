package vn.longvan.tranning.spring.user.bean;

import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import vn.longvan.tranning.spring.user.controller.UserController;
import vn.longvan.tranning.spring.user.model.User;

import java.util.List;
import java.util.Map;

public class LazyUserDataModel extends LazyDataModel<User> {

    private final UserController userController;

    public LazyUserDataModel(UserController userController) {
        this.userController = userController;
    }


    /**
     * Phương thức BẮT BUỘC mới để đếm tổng số lượng bản ghi (có kèm filter)
     */
    @Override
    public int count(Map<String, FilterMeta> filters) {
        return (int) userController.countUsers(filters);
    }


    @Override
    public List<User> load(int first, int pageSize, Map<String, SortMeta> sortMeta, Map<String, FilterMeta> filters) {
        // Xử lý Sắp xếp
        String sortField = null;
        int sortOrder = 0; // 1: ASC, -1: DESC

        // Lấy thông tin sắp xếp đầu tiên
        if (sortMeta != null && !sortMeta.isEmpty()) {
            SortMeta meta = sortMeta.values().iterator().next();
            sortField = meta.getField();
            sortOrder = meta.getOrder().isAscending() ? 1 : -1;
        }

        // 1. Lấy dữ liệu từ Controller/Manager (đã có phân trang và sắp xếp)
        List<User> users = userController.getUsersLazy(first, pageSize, sortField, sortOrder, filters);

        // 2. Cập nhật tổng số dòng
        setRowCount(count(filters));
        setPageSize(pageSize);
        return users;
    }

    // Giữ nguyên logic này cho việc lấy lại User khi có tương tác 
    @Override
    public User getRowData(String rowKey) {
        return userController.getUserById(rowKey);
    }

    @Override
    public String getRowKey(User user) {
        return user != null ? user.getId() : null;
    }
}