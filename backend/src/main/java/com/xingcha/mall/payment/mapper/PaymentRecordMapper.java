package com.xingcha.mall.payment.mapper;

import com.xingcha.mall.payment.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 支付记录数据访问。
 */
@Mapper
public interface PaymentRecordMapper {

    int insert(PaymentRecord record);

    PaymentRecord findByOrderNo(@Param("orderNo") String orderNo);
}
