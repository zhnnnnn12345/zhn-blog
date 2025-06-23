package com.zhn.zhnblog.repository.wrapper;

import com.zhn.zhnblog.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {

    User findByUsername(String username);

}
