package vn.longvan.tranning.spring.user.manager;

import org.primefaces.model.FilterMeta;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import vn.longvan.tranning.spring.user.exception.UserAlreadyExistException;
import vn.longvan.tranning.spring.user.exception.UserNotExistException;
import vn.longvan.tranning.spring.user.model.User;

import java.util.*;
import java.util.regex.Pattern;

@Component
public class UserManager {
    @Autowired
    MongoTemplate mongoTemplate;

    public static String USER_EXIST = "User đã tồn tại";
    public static String USER_NOT_EXIST = "User không tồn tại";


    public List<User> getAllUser() {
        return mongoTemplate.findAll(User.class);
    }

    public List<User> findByName(String name) {
        return mongoTemplate.find(Query.query(Criteria.where("name").is(name)), User.class);
    }

    public User getUser(String id) {
        return mongoTemplate.findOne(Query.query(Criteria.where("id").is(id)), User.class);
    }

    public void createUser(User user) throws UserAlreadyExistException {
        // 1. Kiểm tra user tồn tại
        User existingUser = getUser(user.getId());
        if (existingUser != null) {
            throw new UserAlreadyExistException(USER_EXIST);
        }
        // 2.Thiết lập ngày tạo/cap nhat
        user.setCreated(new Date());
        user.setUpdated(new Date());

        // Nếu id chưa được set, tạo một id mới
        if (user.getId() == null || user.getId().isEmpty()) {
            user.setId(UUID.randomUUID().toString());
        }
        mongoTemplate.save(user);


    }

    public void changeUserName(String userId, String newName) throws UserNotExistException {
        // 1. Lấy thông tin User
        User user = getUser(userId);
        if (user == null) {
            throw new UserNotExistException(USER_NOT_EXIST + ": " + userId, userId);
        }

        // 2. Cập nhật tên và ngày cập nhật
        user.setName(newName);
        user.setUpdated(new Date());

        // 3. Lưu lại
        mongoTemplate.save(user);
    }

    /**
     * Hỗ trợ Cập nhật Chi tiết User (cho dialog update)
     */
    public void updateUser(User user) throws UserNotExistException {
        // 1. Kiểm tra User tồn tại
        User existingUser = getUser(user.getId());
        if (existingUser == null) {
            throw new UserNotExistException(USER_NOT_EXIST + ": " + user.getId(), user.getId());
        }

        // 2. Cập nhật các trường có thể thay đổi (Name, BirthDay)
        existingUser.setName(user.getName());
        existingUser.setBirthDay(user.getBirthDay());
        existingUser.setUpdated(new Date());

        // 3. Lưu lại
        mongoTemplate.save(existingUser);
    }

    public void deleteUser(String userId) throws UserNotExistException {

        // 1. Kiểm tra User tồn tại
        Query query = Query.query(Criteria.where("id").is(userId));
        User userToDelete = mongoTemplate.findOne(query, User.class);

        if (userToDelete == null) {
            throw new UserNotExistException(USER_NOT_EXIST + ": " + userId, userId);
        }

        // 2. Xóa user
        mongoTemplate.remove(userToDelete);
    }

    /**
     * Hỗ trợ Lazy Loading: Lấy danh sách user có phân trang, sắp xếp.
     */
    public List<User> getUsersLazy(int first, int pageSize, String sortField, int sortOrder, Map<String, FilterMeta> filters) {
        Query query = buildFilteredQuery(filters);

        if (sortField != null && !sortField.isEmpty()) {
            query.with(Sort.by(sortOrder == 1 ? Sort.Direction.ASC : Sort.Direction.DESC, sortField));
        }
        query.skip(first);
        query.limit(pageSize);

        return mongoTemplate.find(query, User.class);
    }

    /**
     * Hỗ trợ Lazy Loading: Lấy tổng số lượng user
     */
    public long countUsers(Map<String, FilterMeta> filters) {
        Query query = buildFilteredQuery(filters);
        return mongoTemplate.count(query, User.class);
    }

    private Query buildFilteredQuery(Map<String, FilterMeta> filters) {
        Query query = new Query();
        ArrayList<Criteria> ands = new ArrayList<>();

        if (filters != null) {
            // filter theo ID (contains)
            FilterMeta fId = filters.get("id");
            if (fId != null && fId.getFilterValue() != null && !fId.getFilterValue().toString().isEmpty()) {
                String val = Pattern.quote(fId.getFilterValue().toString());
                ands.add(Criteria.where("id").regex(Pattern.compile(val, Pattern.CASE_INSENSITIVE)));
            }
            // filter theo name (contains)
            FilterMeta fName = filters.get("name");
            if (fName != null && fName.getFilterValue() != null && !fName.getFilterValue().toString().isEmpty()) {
                String val = Pattern.quote(fName.getFilterValue().toString());
                ands.add(Criteria.where("name").regex(Pattern.compile(val, Pattern.CASE_INSENSITIVE)));
            }
        }

        if (!ands.isEmpty()) {
            query.addCriteria(new Criteria().andOperator(ands.toArray(new Criteria[0])));
        }
        return query;
    }


}
