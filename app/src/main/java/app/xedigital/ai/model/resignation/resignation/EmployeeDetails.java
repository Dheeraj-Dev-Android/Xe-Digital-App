package app.xedigital.ai.model.resignation.resignation;

import com.google.gson.annotations.SerializedName;

public class EmployeeDetails {

    @SerializedName("managerEmail")
    private String managerEmail;

    @SerializedName("phone")
    private String phone;

    @SerializedName("name")
    private String name;

    @SerializedName("designation")
    private String designation;

    @SerializedName("department")
    private String department;

    @SerializedName("managerName")
    private String managerName;

    @SerializedName("email")
    private String email;

    @SerializedName("employeeCode")
    private String employeeCode;

    public String getManagerEmail() {
        return managerEmail;
    }

    public String getPhone() {
        return phone;
    }

    public String getName() {
        return name;
    }

    public String getDesignation() {
        return designation;
    }

    public String getDepartment() {
        return department;
    }

    public String getManagerName() {
        return managerName;
    }

    public String getEmail() {
        return email;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }
}