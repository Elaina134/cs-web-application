package com.xingcha.mall.mail.mapper;

import com.xingcha.mall.mail.entity.EmailLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 邮件记录数据访问。
 */
@Mapper
public interface EmailLogMapper {

    int insertIgnore(EmailLog log);

    EmailLog findById(@Param("id") Long id);

    int markSent(@Param("id") Long id, @Param("sentAt") LocalDateTime sentAt);

    int markFailed(@Param("id") Long id, @Param("errorMessage") String errorMessage);

    List<EmailLog> findRetryable(@Param("limit") int limit);
}
