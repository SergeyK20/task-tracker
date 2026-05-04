package org.kashkinov.springtestprojectwithagent.repository;

import org.kashkinov.springtestprojectwithagent.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}
