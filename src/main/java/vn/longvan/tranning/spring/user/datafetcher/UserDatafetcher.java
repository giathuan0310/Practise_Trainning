package vn.longvan.tranning.spring.user.datafetcher;

import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import com.netflix.graphql.dgs.InputArgument;
import org.springframework.beans.factory.annotation.Autowired;
import vn.longvan.tranning.spring.user.manager.UserManager;
import vn.longvan.tranning.spring.user.model.User;

import java.util.List;

@DgsComponent
public class UserDatafetcher {
    @Autowired
    private UserManager userManager;

    /**
     * Tương ứng với Query: allUsers
     */
    @DgsQuery
    public List<User> allUsers() {
        return userManager.getAllUser();
    }

    /**
     * Tương ứng với Query: user(id: ID!)
     */
    @DgsQuery
    public User user(@InputArgument String id) {
        return userManager.getUser(id);
    }

    /**
     * Tương ứng với Query: usersByName(name: String!)
     */
    @DgsQuery
    public List<User> usersByName(@InputArgument String name) {
        return userManager.findByName(name);
    }
}
