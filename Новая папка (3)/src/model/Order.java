package model;

import java.time.LocalDateTime;

public class Order {

    private int id;
    private int userId;
    private int productId;
    private double framePrice;
    private double coatingPrice;
    private double lensPrice;
    private double masterServicePrice;
    private double totalPrice;
    private String userFullname;
    private String productName;
    private LocalDateTime createdAt;
    private String status;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerAddress;
    private String customerComment;
    private String paymentMethod;

    public Order() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public double getFramePrice() {
        return framePrice;
    }

    public void setFramePrice(double framePrice) {
        this.framePrice = framePrice;
    }

    public double getCoatingPrice() {
        return coatingPrice;
    }

    public void setCoatingPrice(double coatingPrice) {
        this.coatingPrice = coatingPrice;
    }

    public double getLensPrice() {
        return lensPrice;
    }

    public void setLensPrice(double lensPrice) {
        this.lensPrice = lensPrice;
    }

    public double getMasterServicePrice() {
        return masterServicePrice;
    }

    public void setMasterServicePrice(double masterServicePrice) {
        this.masterServicePrice = masterServicePrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getUserFullname() {
        return userFullname;
    }

    public void setUserFullname(String userFullname) {
        this.userFullname = userFullname;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getCustomerComment() {
        return customerComment;
    }

    public void setCustomerComment(String customerComment) {
        this.customerComment = customerComment;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }
}
