package com.finantialWeb.FinantialWeb.module_dashboard.data;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.finantialWeb.FinantialWeb.module_dashboard.data.model.UserDashboardImport;
import com.finantialWeb.FinantialWeb.module_dashboard.data.model.UserDashboardImportId;

public interface UserDashboardImportJpaRepository extends JpaRepository<UserDashboardImport, UserDashboardImportId> {

    List<UserDashboardImport> findById_UserIdOrderByPositionAsc(Long userId);
}