package com.catmall.common.constant;

public class OrderStatusEnum {
    public static final int PENDING_PAY = 1;
    public static final int PENDING_DELIVER = 2;
    public static final int PENDING_RECEIVE = 3;
    public static final int PENDING_COMMENT = 4;
    public static final int COMPLETED = 5;
    public static final int CANCELLED = 6;
    public static final int AFTER_SALE = 7;

    public static String getName(int status) {
        switch (status) {
            case PENDING_PAY: return "待付款";
            case PENDING_DELIVER: return "待发货";
            case PENDING_RECEIVE: return "待收货";
            case PENDING_COMMENT: return "待评价";
            case COMPLETED: return "已完成";
            case CANCELLED: return "已取消";
            case AFTER_SALE: return "售后";
            default: return "未知";
        }
    }
}
