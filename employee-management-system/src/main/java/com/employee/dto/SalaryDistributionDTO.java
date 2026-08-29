package com.employee.dto;

public class SalaryDistributionDTO {

    private String range;
    private long count;

    public SalaryDistributionDTO() {
    }

    public SalaryDistributionDTO(String range, long count) {
        this.range = range;
        this.count = count;
    }

    public String getRange() {
        return range;
    }

    public void setRange(String range) {
        this.range = range;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}