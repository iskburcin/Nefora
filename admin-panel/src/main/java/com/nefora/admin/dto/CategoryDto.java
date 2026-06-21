package com.nefora.admin.dto;

public class CategoryDto {
    private Long id;
    private String code;
    private String iconName;
    private Integer sortOrder;
    private Boolean isActive;
    private String nameEn;
    private String descEn;
    private String nameTr;
    private String descTr;

    public CategoryDto() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public String getNameEn() { return nameEn; }
    public void setNameEn(String nameEn) { this.nameEn = nameEn; }

    public String getDescEn() { return descEn; }
    public void setDescEn(String descEn) { this.descEn = descEn; }

    public String getNameTr() { return nameTr; }
    public void setNameTr(String nameTr) { this.nameTr = nameTr; }

    public String getDescTr() { return descTr; }
    public void setDescTr(String descTr) { this.descTr = descTr; }
}
