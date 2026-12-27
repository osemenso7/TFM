package com.finantialWeb.FinantialWeb.module_dashboard.service;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finantialWeb.FinantialWeb.module_dashboard.data.UserDashboardImportJpaRepository;
import com.finantialWeb.FinantialWeb.module_dashboard.data.model.UserDashboardImport;
import com.finantialWeb.FinantialWeb.module_dashboard.utils.Consts;
import com.finantialWeb.FinantialWeb.module_dashboard.utils.exceptions.ExceptionsDashboard;
import com.finantialWeb.FinantialWeb.module_dashboard.utils.exceptions.InvalidDashboardException;
import com.finantialWeb.FinantialWeb.module_imports.data.ImportJpaRepository;
import com.finantialWeb.FinantialWeb.module_imports.data.model.Import;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.ExceptionsImports;
import com.finantialWeb.FinantialWeb.module_imports.utils.exceptions.InvalidImportException;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.service.UsersService;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.ExceptionsUsers;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.UserNotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UsersService usersService;
    private final ImportJpaRepository importRepository;
    private final UserDashboardImportJpaRepository userDashboardImportRepository;

    @Transactional(readOnly = true)
    public List<Long> getSelectedImports() {
        Long userId = getAuthenticatedUser().getId();

        return userDashboardImportRepository.findById_UserIdOrderByPositionAsc(userId)
                                                .stream()
                                                .map(dashboardImport -> dashboardImport.getId().getImportId())
                                                .toList();
    }

    @Transactional
    public void saveSelectedImports(List<Long> importIds) {
        Long userId = getAuthenticatedUser().getId();

        validateSelectedImports(importIds, userId);

        List<UserDashboardImport> previousImports = userDashboardImportRepository.findById_UserIdOrderByPositionAsc(userId);
        Set<Long> selectedImportIds = new HashSet<>(importIds);
        Map<Long, UserDashboardImport> currentImports = previousImports.stream()
                                                                        .collect(Collectors.toMap(
                                                                            dashboardImport -> dashboardImport.getId().getImportId(),
                                                                            dashboardImport -> dashboardImport
                                                                        ));
        List<UserDashboardImport> importsToDelete = previousImports.stream()
                                                                    .filter(dashboardImport -> !selectedImportIds.contains(dashboardImport.getId().getImportId()))
                                                                    .toList();
        List<UserDashboardImport> importsToSave = new ArrayList<>();

        for (int position = 0; position < importIds.size(); position++) {
            Long importId = importIds.get(position);
            UserDashboardImport dashboardImport = currentImports.get(importId);

            if (dashboardImport == null) {
                dashboardImport = UserDashboardImport.createUserDashboardImport(userId, importId, position);
            } else {
                dashboardImport.setPosition(position);
            }

            importsToSave.add(dashboardImport);
        }

        userDashboardImportRepository.deleteAll(importsToDelete);
        userDashboardImportRepository.saveAll(importsToSave);
    }

    @SuppressWarnings("null")
    private void validateSelectedImports(List<Long> importIds, Long userId) {
        if (importIds == null || importIds.stream().anyMatch(importId -> importId == null)) {
            throw new InvalidDashboardException(ExceptionsDashboard.INVALID_IMPORT_SELECTION);
        }

        if (importIds.size() > Consts.MAX_SELECTED_IMPORTS) {
            throw new InvalidDashboardException(ExceptionsDashboard.MAX_IMPORTS_EXCEEDED);
        }

        Set<Long> selectedImportIds = new HashSet<>(importIds);

        if (selectedImportIds.size() != importIds.size()) {
            throw new InvalidDashboardException(ExceptionsDashboard.INVALID_IMPORT_SELECTION);
        }

        if (selectedImportIds.isEmpty()) {
            return;
        }

        Set<Long> availableImportIds = importRepository.findByUser_IdOrderByImportedAtDescIdDesc(userId)
                                                        .stream()
                                                        .map(Import::getId)
                                                        .collect(Collectors.toSet());

        if (!availableImportIds.containsAll(selectedImportIds)) {
            throw new InvalidImportException(ExceptionsImports.IMPORT_NOT_FOUND);
        }
    }

    private User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return usersService.findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));
    }
}
