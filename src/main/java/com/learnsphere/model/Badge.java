package com.learnsphere.model;

/**
 * Gamification achievement definition awarded automatically on learner milestones.
 */
public class Badge {

    private long id;
    private String code;
    private String name;
    private String description;
    private String iconClass;
    private String criteriaType;
    private int criteriaThreshold;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconClass() {
        return iconClass;
    }

    public void setIconClass(String iconClass) {
        this.iconClass = iconClass;
    }

    public String getCriteriaType() {
        return criteriaType;
    }

    public void setCriteriaType(String criteriaType) {
        this.criteriaType = criteriaType;
    }

    public int getCriteriaThreshold() {
        return criteriaThreshold;
    }

    public void setCriteriaThreshold(int criteriaThreshold) {
        this.criteriaThreshold = criteriaThreshold;
    }
}
