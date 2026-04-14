package com.novel.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.entity.RechargePackage;
import com.novel.mapper.RechargePackageMapper;
import com.novel.service.RechargePackageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 充值套餐服务实现类
 * 
 * @author AI Architect
 * @since 2026-04-14
 */
@Service
public class RechargePackageServiceImpl implements RechargePackageService {
    
    private static final Logger log = LoggerFactory.getLogger(RechargePackageServiceImpl.class);
    
    @Autowired
    private RechargePackageMapper rechargePackageMapper;
    
    @Override
    public Page<RechargePackage> getPackageList(Integer page, Integer size, 
                                                 Integer status, Boolean isRecommended, 
                                                 String keyword, String sort, String order) {
        Page<RechargePackage> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        
        // 状态筛选
        if (status != null) {
            wrapper.eq(RechargePackage::getStatus, status);
        }
        
        // 推荐筛选
        if (isRecommended != null) {
            wrapper.eq(RechargePackage::getIsRecommended, isRecommended);
        }
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(RechargePackage::getPackageName, keyword)
                .or()
                .like(RechargePackage::getPrice, keyword)
            );
        }
        
        // 排序
        if (StringUtils.hasText(sort)) {
            if ("asc".equalsIgnoreCase(order)) {
                wrapper.orderByAsc(RechargePackage::getSortOrder);
            } else {
                wrapper.orderByDesc(RechargePackage::getSortOrder);
            }
        } else {
            wrapper.orderByAsc(RechargePackage::getSortOrder);
        }
        
        return rechargePackageMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public RechargePackage getPackageDetail(Long id) {
        return rechargePackageMapper.selectById(id);
    }
    
    @Override
    public RechargePackage createPackage(RechargePackage pkg) {
        // 校验名称唯一性
        if (!checkPackageNameUnique(null, pkg.getPackageName())) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        // 校验价格
        if (pkg.getPrice() == null || pkg.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("套餐价格必须大于 0");
        }
        
        // 校验书币数量
        if (pkg.getCoins() == null || pkg.getCoins() <= 0) {
            throw new IllegalArgumentException("书币数量必须大于 0");
        }
        
        // 设置默认值
        pkg.setBonusCoins(pkg.getBonusCoins() != null ? pkg.getBonusCoins() : 0);
        pkg.setSortOrder(pkg.getSortOrder() != null ? pkg.getSortOrder() : 0);
        pkg.setStatus(pkg.getStatus() != null ? pkg.getStatus() : 1);
        pkg.setIsRecommended(pkg.getIsRecommended() != null ? pkg.getIsRecommended() : false);
        pkg.setCreateTime(LocalDateTime.now());
        pkg.setUpdateTime(LocalDateTime.now());
        
        rechargePackageMapper.insert(pkg);
        
        log.info("创建充值套餐成功：id={}, 名称={}", pkg.getId(), pkg.getPackageName());
        return pkg;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public RechargePackage updatePackage(Long id, RechargePackage pkg) {
        RechargePackage existing = getPackageDetail(id);
        if (existing == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        // 校验名称唯一性
        if (!checkPackageNameUnique(id, pkg.getPackageName())) {
            throw new IllegalArgumentException("套餐名称已存在");
        }
        
        // 更新字段
        if (pkg.getPackageName() != null) {
            existing.setPackageName(pkg.getPackageName());
        }
        if (pkg.getPrice() != null) {
            if (pkg.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("套餐价格必须大于 0");
            }
            existing.setPrice(pkg.getPrice());
        }
        if (pkg.getCoins() != null) {
            if (pkg.getCoins() <= 0) {
                throw new IllegalArgumentException("书币数量必须大于 0");
            }
            existing.setCoins(pkg.getCoins());
        }
        if (pkg.getBonusCoins() != null) {
            if (pkg.getBonusCoins() < 0) {
                throw new IllegalArgumentException("赠送书币数量不能为负数");
            }
            existing.setBonusCoins(pkg.getBonusCoins());
        }
        if (pkg.getIsRecommended() != null) {
            existing.setIsRecommended(pkg.getIsRecommended());
        }
        if (pkg.getSortOrder() != null) {
            existing.setSortOrder(pkg.getSortOrder());
        }
        if (pkg.getStatus() != null) {
            existing.setStatus(pkg.getStatus());
        }
        existing.setUpdateTime(LocalDateTime.now());
        
        rechargePackageMapper.updateById(existing);
        
        log.info("更新充值套餐成功：id={}, 名称={}", id, existing.getPackageName());
        return existing;
    }
    
    @Override
    public void deletePackage(Long id) {
        RechargePackage pkg = getPackageDetail(id);
        if (pkg == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        rechargePackageMapper.deleteById(id);
        
        log.info("删除充值套餐成功：id={}, 名称={}", id, pkg.getPackageName());
    }
    
    @Override
    public void batchDeletePackages(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("删除的套餐 ID 列表不能为空");
        }
        
        for (Long id : ids) {
            deletePackage(id);
        }
        
        log.info("批量删除充值套餐成功：删除{}个套餐", ids.size());
    }
    
    @Override
    public void updatePackageStatus(Long id, Integer status) {
        RechargePackage pkg = getPackageDetail(id);
        if (pkg == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("状态参数错误，必须为 0 或 1");
        }
        
        pkg.setStatus(status);
        pkg.setUpdateTime(LocalDateTime.now());
        
        rechargePackageMapper.updateById(pkg);
        
        log.info("更新套餐状态成功：id={}, 状态={}", id, status == 1 ? "上架" : "下架");
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setRecommended(Long id, Boolean isRecommended) {
        RechargePackage pkg = getPackageDetail(id);
        if (pkg == null) {
            throw new IllegalArgumentException("套餐不存在");
        }
        
        if (Boolean.TRUE.equals(isRecommended)) {
            // 先取消所有套餐的推荐状态
            LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(RechargePackage::getIsRecommended, true);
            List<RechargePackage> recommendedPackages = rechargePackageMapper.selectList(wrapper);
            
            for (RechargePackage recommendedPkg : recommendedPackages) {
                recommendedPkg.setIsRecommended(false);
                recommendedPkg.setUpdateTime(LocalDateTime.now());
                rechargePackageMapper.updateById(recommendedPkg);
            }
            
            log.info("已取消{}个套餐的推荐状态", recommendedPackages.size());
        }
        
        // 设置当前套餐的推荐状态
        pkg.setIsRecommended(isRecommended);
        pkg.setUpdateTime(LocalDateTime.now());
        
        rechargePackageMapper.updateById(pkg);
        
        log.info("设置套餐推荐状态成功：id={}, 推荐={}", id, isRecommended);
    }
    
    @Override
    public List<RechargePackage> getActivePackages() {
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargePackage::getStatus, 1)
               .orderByAsc(RechargePackage::getSortOrder);
        return rechargePackageMapper.selectList(wrapper);
    }
    
    @Override
    public List<RechargePackage> getRecommendedPackages() {
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargePackage::getStatus, 1)
               .eq(RechargePackage::getIsRecommended, true)
               .orderByAsc(RechargePackage::getSortOrder)
               .last("LIMIT 3");
        return rechargePackageMapper.selectList(wrapper);
    }
    
    @Override
    public boolean checkPackageNameUnique(Long id, String packageName) {
        if (!StringUtils.hasText(packageName)) {
            return true;
        }
        
        LambdaQueryWrapper<RechargePackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargePackage::getPackageName, packageName);
        
        if (id != null) {
            wrapper.ne(RechargePackage::getId, id);
        }
        
        Long count = rechargePackageMapper.selectCount(wrapper);
        return count == 0;
    }
}
