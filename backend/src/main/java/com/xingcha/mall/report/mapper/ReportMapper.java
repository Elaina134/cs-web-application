package com.xingcha.mall.report.mapper;

import com.xingcha.mall.report.vo.CategorySalesView;
import com.xingcha.mall.report.vo.DailySalesView;
import com.xingcha.mall.report.vo.SalesMetricsView;
import com.xingcha.mall.report.vo.TopProductView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 销售报表数据访问。
 */
@Mapper
public interface ReportMapper {

    SalesMetricsView selectMetrics(@Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    List<DailySalesView> selectDailySales(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);

    List<CategorySalesView> selectCategorySales(@Param("startTime") LocalDateTime startTime,
                                                 @Param("endTime") LocalDateTime endTime);

    List<TopProductView> selectTopProducts(@Param("startTime") LocalDateTime startTime,
                                           @Param("endTime") LocalDateTime endTime);
}
