package org.knnk.pos.store.repo;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.knnk.pos.store.domain.Employee;
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    List<Employee> findByStoreId(UUID storeId);
}
