package com.novel.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.RechargePackage;

import java.util.List;

/**
 * 充值套餐服务接口
 * 
 * @author AI Architect
 * @since 2026-04-14
 */
public interface RechargePackageService {
    
    /**
     * 分页查询套餐列表
     * 
     * @param page 页码
     * @param size 每页数量
     * @param status 状态筛选（可选）：0-下架 1-上架
     * @param isRecommended 推荐筛选（可选）
     * @param keyword 关键词搜索（可选）
     * @param sort 排序字段
     * @param order 排序方式：asc/desc
     * @return 分页结果
     */
    Page<RechargePackage> getPackageList(Integer page, Integer size, 
                                         Integer status, Boolean isRecommended, 
                                         String keyword, String sort, String order);
    
    /**
     * 获取套餐详情
     * 
     * @param id 套餐 ID
     * @return 套餐实体
     */
    RechargePackage getPackageDetail(Long id);
    
    /**
     * 创建套餐
     * 
     * @param pkg 套餐信息
     * @return 创建后的套餐
     */
    RechargePackage createPackage(RechargePackage pkg);
    
    /**
     * 更新套餐
     * 
     * @param id 套餐 ID
     * @param pkg 套餐信息
     * @return 更新后的套餐
     */
    RechargePackage updatePackage(Long id, RechargePackage pkg);
    
    /**
     * 删除套餐
     * 
     * @param id 套餐 ID
     */
    void deletePackage(Long id);
    
    /**
     * 批量删除套餐
     * 
     * @param ids 套餐 ID 列表
     */
    void batchDeletePackages(List<Long> ids);
    
    /**
     * 更新套餐状态
     * 
     * @param id 套餐 ID
     * @param status 状态：0-下架 1-上架
     */
    void updatePackageStatus(Long id, Integer status);
    
    /**
     * 设置推荐套餐
     * 
     * @param id 套餐 ID
     * @param isRecommended 是否推荐
     */
    void setRecommended(Long id, Boolean isRecommended);
    
    /**
     * 获取所有上架套餐（按排序）
     * 
     * @return 上架套餐列表
     */
    List<RechargePackage> getActivePackages();
    
    /**
     * 获取推荐套餐
     * 
     * @return 推荐套餐列表
     */
    List<RechargePackage> getRecommendedPackages();
    
    /**
     * 检查套餐名称是否重复
     * 
     * @param id 套餐 ID（排除自身）
     * @param packageName 套餐名称
     * @return true-不重复 false-重复
     */
    boolean checkPackageNameUnique(Long id, String packageName);
}
