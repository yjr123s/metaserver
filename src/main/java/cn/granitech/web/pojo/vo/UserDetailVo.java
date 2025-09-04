package cn.granitech.web.pojo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Date;

public class UserDetailVo {
    private String user_detailsId; //id
    private String user_name; //姓名
    private int gender; //性别
    private String identity_card; //身份证
    private int clothing_classification;//服装分类
    private int police_rank_level;//警衔等级
    private String police_number;//警号
    private String first_release_date;//首发日期
    private int zhiwu;//职务
    private int police_source;//警源
    private int funds_establishment;//经费编制
    private String award_date;//奖励日期
    private String first_promotion_year;//首次升职年份
    private String phone;//电话号码
    private String phone_number;//手机号码
    private int staff_sort;//员工排序
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date increase_date;//增加日期
    private String remark;//备注

    public String getUser_detailsId() {
        return user_detailsId;
    }

    public void setUser_detailsId(String user_detailsId) {
        this.user_detailsId = user_detailsId;
    }

    public String getUser_name() {



        return user_name;
    }

    public void setUser_name(String user_name) {
        this.user_name = user_name;
    }

    public int getGender() {
        return gender;
    }

    public void setGender(int gender) {
        this.gender = gender;
    }

    public String getIdentity_card() {
        return identity_card;
    }

    public void setIdentity_card(String identity_card) {
        this.identity_card = identity_card;
    }

    public int getClothing_classification() {
        return clothing_classification;
    }

    public void setClothing_classification(int clothing_classification) {
        this.clothing_classification = clothing_classification;
    }

    public int getPolice_rank_level() {
        return police_rank_level;
    }

    public void setPolice_rank_level(int police_rank_level) {
        this.police_rank_level = police_rank_level;
    }

    public String getPolice_number() {
        return police_number;
    }

    public void setPolice_number(String police_number) {
        this.police_number = police_number;
    }

    public String getFirst_release_date() {
        return first_release_date;
    }

    public void setFirst_release_date(String first_release_date) {
        this.first_release_date = first_release_date;
    }

    public int getZhiwu() {
        return zhiwu;
    }

    public void setZhiwu(int zhiwu) {
        this.zhiwu = zhiwu;
    }

    public int getPolice_source() {
        return police_source;
    }

    public void setPolice_source(int police_source) {
        this.police_source = police_source;
    }

    public int getFunds_establishment() {
        return funds_establishment;
    }

    public void setFunds_establishment(int funds_establishment) {
        this.funds_establishment = funds_establishment;
    }

    public String getAward_date() {
        return award_date;
    }

    public void setAward_date(String award_date) {
        this.award_date = award_date;
    }

    public String getFirst_promotion_year() {
        return first_promotion_year;
    }

    public void setFirst_promotion_year(String first_promotion_year) {
        this.first_promotion_year = first_promotion_year;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhone_number() {
        return phone_number;
    }

    public void setPhone_number(String phone_number) {
        this.phone_number = phone_number;
    }

    public int getStaff_sort() {
        return staff_sort;
    }

    public void setStaff_sort(int staff_sort) {
        this.staff_sort = staff_sort;
    }

    public Date getIncrease_date() {
        return increase_date;
    }

    public void setIncrease_date(Date increase_date) {
        this.increase_date = increase_date;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
