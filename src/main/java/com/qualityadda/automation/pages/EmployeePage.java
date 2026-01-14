package com.qualityadda.automation.pages;

import com.qualityadda.automation.utils.SeleniumUtils;
import lombok.extern.slf4j.Slf4j;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Employee Page - Page Object for Employee Management.
 * Contains locators and methods for employee CRUD operations.
 */
@Slf4j
public class EmployeePage extends BasePage {
    
    // ============================================
    // LOCATORS
    // ============================================
    
    // Page Container
    private final By employeeContainer = By.xpath("//h4[contains(text(), 'Employees')]");
    private final By pageTitle = By.xpath("//*[contains(text(), 'Search, filter, and export your directory without leaving the page.')]");
    
    // Employee List/Table
    private final By employeeTableContainer = By.cssSelector(".MuiTableContainer-root");
    private final By employeeTable = By.cssSelector("table.MuiTable-root, table, .employee-table, .data-table");
    private final By employeeRows = By.cssSelector("table.MuiTable-root tbody tr.MuiTableRow-root, table tbody tr, .employee-row, .employee-item");
    private final By employeeNameCell = By.cssSelector("td.MuiTableCell-body p.MuiTypography-body1");

    // Action Buttons (per employee row)
    private final By editBtn = By.cssSelector("a[href*='edit-employee'], a.MuiButton-outlinedPrimary");
    private final By deleteBtn = By.cssSelector("button.MuiButton-containedSecondary, span[aria-label*='permanently remove'] button");
    private final By emailActionBtn = By.cssSelector("span[aria-label='Email'] button");
    private final By copyEmailBtn = By.cssSelector("span[aria-label='Copy email'] button");

    // Add Employee Form
    private final By addEmployeeBtn = By.cssSelector(".add-employee, #addEmployee, button[data-action='add'], .btn-add");
    private final By employeeForm = By.cssSelector("form, .employee-form, #employeeForm");
    
    // Form Fields
    private final By nameInput = By.cssSelector("input[name='name'], input#name, input[placeholder*='name']");
    private final By emailInput = By.cssSelector("input[name='email'], input#email, input[type='email']");
    private final By departmentInput = By.cssSelector("input[name='department'], select[name='department'], #department");
    private final By departmentSelect = By.cssSelector("select[name='department'], select#department, .department-select");
    private final By ageInput = By.cssSelector("input[name='age'], input#age, input[type='number']");
    private final By salaryInput = By.cssSelector("input[name='salary'], input#salary");
    private final By phoneInput = By.cssSelector("input[name='phone'], input#phone, input[type='tel']");
    private final By addressInput = By.cssSelector("input[name='address'], textarea[name='address'], #address");
    
    // Form Buttons
    private final By submitBtn = By.cssSelector("button[type='submit'], input[type='submit'], .btn-submit, .save-btn");
    private final By cancelBtn = By.cssSelector("button[type='button'], .btn-cancel, .cancel-btn");

    // Search and Filter
    private final By searchInput = By.cssSelector("input.MuiOutlinedInput-input[type='text'], input[type='search'], .search-input, #search");
    private final By departmentFilter = By.cssSelector("[aria-labelledby='department-filter-label']");
    private final By ageFilter = By.cssSelector("[aria-labelledby='age-filter-label']");
    private final By sortByFilter = By.cssSelector("[aria-labelledby='sort-filter-label']");
    private final By resetFiltersBtn = By.xpath("//button[contains(text(), 'Reset')]");
    private final By compactRowsToggle = By.cssSelector("input.MuiSwitch-input[type='checkbox']");

    // Messages
    private final By successMessage = By.cssSelector(".success, .alert-success, .toast-success");
    private final By errorMessage = By.cssSelector(".error, .alert-danger, .toast-error");
    
    // Modal/Dialog
    private final By modalDialog = By.cssSelector(".modal, .dialog, [role='dialog']");
    private final By modalCloseBtn = By.cssSelector(".modal-close, .close-btn, button[data-dismiss='modal']");
    private final By confirmDeleteBtn = By.cssSelector(".confirm-delete, .btn-confirm, button[data-action='confirm']");
    
    // ============================================
    // METHODS
    // ============================================
    
    /**
     * Check if employee page is loaded.
     */
    public boolean isPageLoaded() {
        try {
            SeleniumUtils.waitForPageLoad();
            return isElementPresent(employeeContainer) || 
                   getCurrentUrl().contains("employee") ||
                   isElementPresent(addEmployeeBtn);
        } catch (Exception e) {
            log.warn("Could not verify employee page: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Click Add Employee button to open form.
     */
    public EmployeePage clickAddEmployee() {
        log.info("Clicking Add Employee button");
        try {
            click(addEmployeeBtn);
            waitSeconds(1); // Wait for form/modal to appear
        } catch (Exception e) {
            log.warn("Could not click Add Employee: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Fill employee name.
     */
    public EmployeePage enterName(String name) {
        log.info("Entering employee name: {}", name);
        try {
            enterText(nameInput, name);
        } catch (Exception e) {
            log.warn("Could not enter name: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Fill employee email.
     */
    public EmployeePage enterEmail(String email) {
        log.info("Entering employee email: {}", email);
        try {
            enterText(emailInput, email);
        } catch (Exception e) {
            log.warn("Could not enter email: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Select or enter department.
     */
    public EmployeePage selectDepartment(String department) {
        log.info("Selecting department: {}", department);
        try {
            // Try select dropdown first
            if (isElementPresent(departmentSelect)) {
                click(departmentSelect);
                By optionLocator = By.xpath("//option[contains(text(),'" + department + "')]");
                click(optionLocator);
            } else {
                enterText(departmentInput, department);
            }
        } catch (Exception e) {
            log.warn("Could not select department: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Fill employee age.
     */
    public EmployeePage enterAge(String age) {
        log.info("Entering employee age: {}", age);
        try {
            enterText(ageInput, age);
        } catch (Exception e) {
            log.warn("Could not enter age: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Fill employee salary.
     */
    public EmployeePage enterSalary(String salary) {
        log.info("Entering employee salary: {}", salary);
        try {
            enterText(salaryInput, salary);
        } catch (Exception e) {
            log.warn("Could not enter salary: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Fill all employee details and submit.
     */
    public EmployeePage addEmployee(String name, String email, String department, String age) {
        log.info("Adding new employee: {}", name);
        clickAddEmployee();
        enterName(name);
        enterEmail(email);
        selectDepartment(department);
        enterAge(age);
        clickSubmit();
        return this;
    }
    
    /**
     * Click submit button.
     */
    public EmployeePage clickSubmit() {
        log.info("Clicking submit button");
        try {
            click(submitBtn);
            waitSeconds(2); // Wait for submission
        } catch (Exception e) {
            log.warn("Could not click submit: {}", e.getMessage());
            // Try JavaScript click
            SeleniumUtils.executeScript("document.querySelector('button[type=\"submit\"]')?.click()");
        }
        return this;
    }
    
    /**
     * Click cancel button.
     */
    public EmployeePage clickCancel() {
        log.info("Clicking cancel button");
        try {
            click(cancelBtn);
        } catch (Exception e) {
            log.warn("Could not click cancel: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Search for employee.
     */
    public EmployeePage searchEmployee(String searchTerm) {
        log.info("Searching for employee: {}", searchTerm);
        try {
            enterText(searchInput, searchTerm);
            waitSeconds(1); // Wait for search results
        } catch (Exception e) {
            log.warn("Could not search: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Select department filter.
     * @param department The department to filter by (e.g., "Engineering", "All departments")
     */
    public EmployeePage filterByDepartment(String department) {
        log.info("Filtering by department: {}", department);
        try {
            click(departmentFilter);
            waitSeconds(1);
            By optionLocator = By.xpath("//li[contains(text(), '" + department + "')]");
            click(optionLocator);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not filter by department: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Select age filter.
     * @param ageRange The age range to filter by (e.g., "18-25", "All ranges")
     */
    public EmployeePage filterByAge(String ageRange) {
        log.info("Filtering by age: {}", ageRange);
        try {
            click(ageFilter);
            waitSeconds(1);
            By optionLocator = By.xpath("//li[contains(text(), '" + ageRange + "')]");
            click(optionLocator);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not filter by age: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Select sort by option.
     * @param sortOption The sort option (e.g., "Name", "Age", "Department")
     */
    public EmployeePage sortBy(String sortOption) {
        log.info("Sorting by: {}", sortOption);
        try {
            click(sortByFilter);
            waitSeconds(1);
            By optionLocator = By.xpath("//li[contains(text(), '" + sortOption + "')]");
            click(optionLocator);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not sort by: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Click Reset button to clear all filters.
     */
    public EmployeePage resetFilters() {
        log.info("Resetting all filters");
        try {
            click(resetFiltersBtn);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not reset filters: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Toggle compact rows view.
     */
    public EmployeePage toggleCompactRows() {
        log.info("Toggling compact rows");
        try {
            click(compactRowsToggle);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not toggle compact rows: {}", e.getMessage());
        }
        return this;
    }

    /**
     * Get count of employees in the table.
     */
    public int getEmployeeCount() {
        try {
            List<WebElement> rows = driver.findElements(employeeRows);
            int count = rows.size();
            log.info("Employee count: {}", count);
            return count;
        } catch (Exception e) {
            log.warn("Could not get employee count: {}", e.getMessage());
            return 0;
        }
    }

    /**
     * Get list of all employee names from the table.
     * @return List of employee names
     */
    public List<String> getEmployeeNames() {
        log.info("Getting all employee names from table");
        try {
            List<WebElement> nameElements = driver.findElements(employeeNameCell);
            return nameElements.stream()
                    .map(WebElement::getText)
                    .toList();
        } catch (Exception e) {
            log.warn("Could not get employee names: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * Check if an employee exists in the table.
     * @param employeeName The employee name to search for
     * @return true if employee is found
     */
    public boolean isEmployeeInTable(String employeeName) {
        log.info("Checking if employee '{}' is in the table", employeeName);
        try {
            List<String> names = getEmployeeNames();
            return names.stream().anyMatch(name -> name.contains(employeeName));
        } catch (Exception e) {
            log.warn("Could not check employee: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Click Edit button for a specific employee.
     * @param employeeName The name of the employee to edit
     */
    public EmployeePage clickEditForEmployee(String employeeName) {
        log.info("Clicking Edit for employee: {}", employeeName);
        try {
            By editBtnForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//a[contains(@href, 'edit-employee')]");
            click(editBtnForEmployee);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not click Edit for employee '{}': {}", employeeName, e.getMessage());
        }
        return this;
    }

    /**
     * Click Delete button for a specific employee.
     * @param employeeName The name of the employee to delete
     */
    public EmployeePage clickDeleteForEmployee(String employeeName) {
        log.info("Clicking Delete for employee: {}", employeeName);
        try {
            By deleteBtnForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//button[contains(text(), 'Delete')]");
            click(deleteBtnForEmployee);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not click Delete for employee '{}': {}", employeeName, e.getMessage());
        }
        return this;
    }

    /**
     * Click Email action button for a specific employee.
     * @param employeeName The name of the employee
     */
    public EmployeePage clickEmailActionForEmployee(String employeeName) {
        log.info("Clicking Email action for employee: {}", employeeName);
        try {
            By emailBtnForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//span[@aria-label='Email']//button");
            click(emailBtnForEmployee);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not click Email for employee '{}': {}", employeeName, e.getMessage());
        }
        return this;
    }

    /**
     * Click Copy Email button for a specific employee.
     * @param employeeName The name of the employee
     */
    public EmployeePage clickCopyEmailForEmployee(String employeeName) {
        log.info("Clicking Copy Email for employee: {}", employeeName);
        try {
            By copyBtnForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//span[@aria-label='Copy email']//button");
            click(copyBtnForEmployee);
            waitSeconds(1);
        } catch (Exception e) {
            log.warn("Could not click Copy Email for employee '{}': {}", employeeName, e.getMessage());
        }
        return this;
    }

    /**
     * Get the email of a specific employee from the table.
     * @param employeeName The name of the employee
     * @return The employee's email
     */
    public String getEmployeeEmail(String employeeName) {
        log.info("Getting email for employee: {}", employeeName);
        try {
            By emailCellForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//td[2]");
            return getText(emailCellForEmployee);
        } catch (Exception e) {
            log.warn("Could not get email for employee '{}': {}", employeeName, e.getMessage());
            return "";
        }
    }

    /**
     * Get the department of a specific employee from the table.
     * @param employeeName The name of the employee
     * @return The employee's department
     */
    public String getEmployeeDepartment(String employeeName) {
        log.info("Getting department for employee: {}", employeeName);
        try {
            By deptCellForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//td[3]");
            return getText(deptCellForEmployee);
        } catch (Exception e) {
            log.warn("Could not get department for employee '{}': {}", employeeName, e.getMessage());
            return "";
        }
    }

    /**
     * Get the age of a specific employee from the table.
     * @param employeeName The name of the employee
     * @return The employee's age
     */
    public String getEmployeeAge(String employeeName) {
        log.info("Getting age for employee: {}", employeeName);
        try {
            By ageCellForEmployee = By.xpath("//tr[.//p[contains(text(), '" + employeeName + "')]]//td[4]");
            return getText(ageCellForEmployee);
        } catch (Exception e) {
            log.warn("Could not get age for employee '{}': {}", employeeName, e.getMessage());
            return "";
        }
    }

    /**
     * Check if success message is displayed.
     */
    public boolean isSuccessMessageDisplayed() {
        try {
            boolean displayed = isElementPresent(successMessage);
            if (displayed) {
                log.info("Success message displayed: {}", getText(successMessage));
            }
            return displayed;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Check if error message is displayed.
     */
    public boolean isErrorMessageDisplayed() {
        try {
            boolean displayed = isElementPresent(errorMessage);
            if (displayed) {
                log.info("Error message displayed: {}", getText(errorMessage));
            }
            return displayed;
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * Close modal dialog if present.
     */
    public EmployeePage closeModal() {
        log.info("Closing modal dialog");
        try {
            if (isElementPresent(modalDialog)) {
                click(modalCloseBtn);
            }
        } catch (Exception e) {
            log.warn("Could not close modal: {}", e.getMessage());
        }
        return this;
    }
    
    /**
     * Log page information.
     */
    public void logPageInfo() {
        log.info("=== Employee Page Information ===");
        log.info("Title: {}", getPageTitle());
        log.info("URL: {}", getCurrentUrl());
        log.info("Employee Count: {}", getEmployeeCount());
        log.info("================================");
    }
}
