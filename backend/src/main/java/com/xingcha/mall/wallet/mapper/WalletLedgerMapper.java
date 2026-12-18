package com.xingcha.mall.wallet.mapper;

import com.xingcha.mall.wallet.entity.WalletLedger;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 钱包流水访问。
 */
@Mapper
public interface WalletLedgerMapper {

    int insert(WalletLedger ledger);

    long countByUserId(@Param("userId") Long userId);

    List<WalletLedger> findPageByUserId(@Param("userId") Long userId,
                                        @Param("offset") int offset,
                                        @Param("limit") int limit);
}
