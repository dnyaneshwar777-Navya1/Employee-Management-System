package com.employee.dto;

public class LeaveBalanceDTO {

    private Long employeeId;
    private String employeeName;

    private int casualTotal;
    private int casualUsed;
    private int casualRemaining;

    private int sickTotal;
    private int sickUsed;
    private int sickRemaining;

    private int earnedTotal;
    private int earnedUsed;
    private int earnedRemaining;

    private String unpaidBalance;

    public LeaveBalanceDTO() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public int getCasualTotal() {
        return casualTotal;
    }

    public void setCasualTotal(int casualTotal) {
        this.casualTotal = casualTotal;
    }

    public int getCasualUsed() {
        return casualUsed;
    }

    public void setCasualUsed(int casualUsed) {
        this.casualUsed = casualUsed;
    }

    public int getCasualRemaining() {
        return casualRemaining;
    }

    public void setCasualRemaining(int casualRemaining) {
        this.casualRemaining = casualRemaining;
    }

    public int getSickTotal() {
        return sickTotal;
    }

    public void setSickTotal(int sickTotal) {
        this.sickTotal = sickTotal;
    }

    public int getSickUsed() {
        return sickUsed;
    }

    public void setSickUsed(int sickUsed) {
        this.sickUsed = sickUsed;
    }

    public int getSickRemaining() {
        return sickRemaining;
    }

    public void setSickRemaining(int sickRemaining) {
        this.sickRemaining = sickRemaining;
    }

    public int getEarnedTotal() {
        return earnedTotal;
    }

    public void setEarnedTotal(int earnedTotal) {
        this.earnedTotal = earnedTotal;
    }

    public int getEarnedUsed() {
        return earnedUsed;
    }

    public void setEarnedUsed(int earnedUsed) {
        this.earnedUsed = earnedUsed;
    }

    public int getEarnedRemaining() {
        return earnedRemaining;
    }

    public void setEarnedRemaining(int earnedRemaining) {
        this.earnedRemaining = earnedRemaining;
    }

    public String getUnpaidBalance() {
        return unpaidBalance;
    }

    public void setUnpaidBalance(String unpaidBalance) {
        this.unpaidBalance = unpaidBalance;
    }
}