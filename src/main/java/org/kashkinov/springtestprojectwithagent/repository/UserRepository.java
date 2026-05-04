package org.kashkinov.springtestprojectwithagent.repository;

import org.kashkinov.springtestprojectwithagent.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
