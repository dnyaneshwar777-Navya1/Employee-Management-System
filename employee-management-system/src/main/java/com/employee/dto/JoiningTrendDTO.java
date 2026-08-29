package com.employee.dto;

public class JoiningTrendDTO {

    private String month;
    private Long count;

    public JoiningTrendDTO() {
    }

    public JoiningTrendDTO(String month, Long count) {
        this.month = month;
        this.count = count;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}