package com.xingcha.mall.wallet.mapper;

import com.xingcha.mall.wallet.entity.Wallet;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 钱包表访问。
 */
@Mapper
public interface WalletMapper {

    Wallet findByUserId(@Param("userId") Long userId);

    Wallet findByUserIdForUpdate(@Param("userId") Long userId);

    int insert(Wallet wallet);

    int updatePayPassword(@Param("userId") Long userId,
                          @Param("payPasswordHash") String payPasswordHash);

    int deductBalance(@Param("userId") Long userId, @Param("amount") java.math.BigDecimal amount);
}
