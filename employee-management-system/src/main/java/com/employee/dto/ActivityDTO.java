package com.employee.dto;

public class ActivityDTO {

    private String icon;
    private String color;
    private String title;
    private String subtitle;
    private String time;

    public ActivityDTO() {
    }

    public ActivityDTO(String icon,
                       String color,
                       String title,
                       String subtitle,
                       String time) {
        this.icon = icon;
        this.color = color;
        this.title = title;
        this.subtitle = subtitle;
        this.time = time;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }
}