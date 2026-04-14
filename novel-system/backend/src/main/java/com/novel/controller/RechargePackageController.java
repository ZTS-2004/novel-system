package com.novel.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.entity.RechargePackage;
import com.novel.service.RechargePackageService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 充值套餐管理控制器
 * 
 * @author AI Architect
 * @since 2026-04-14
 */
@RestController
@RequestMapping("/admin/recharge-packages")
public class RechargePackageController {
    
    private static final Logger log = LoggerFactory.getLogger(RechargePackageController.class);
    
    @Autowired
    private RechargePackageService rechargePackageService;
    
    /**
     * 分页查询套餐列表
     */
    @GetMapping
    public Result<PageResult<RechargePackage>> getPackageList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isRecommended,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "sortOrder") String sort,
            @RequestParam(defaultValue = "asc") String order) {
        
        log.info("查询充值套餐列表：page={}, size={}, status={}, keyword={}", 
                page, size, status, keyword);
        
        Page<RechargePackage> pageResult = rechargePackageService.getPackageList(
                page, size, status, isRecommended, keyword, sort, order);
        
        PageResult<RechargePackage> result = PageResult.of(
                pageResult.getRecords(),
                pageResult.getTotal(),
                (int) pageResult.getCurrent(),
                (int) pageResult.getSize()
        );
        
        return Result.success(result);
    }
    
    /**
     * 获取套餐详情
     */
    @GetMapping("/{id}")
    public Result<RechargePackage> getPackageDetail(@PathVariable Long id) {
        log.info("查询套餐详情：id={}", id);
        
        RechargePackage pkg = rechargePackageService.getPackageDetail(id);
        if (pkg == null) {
            return Result.error("套餐不存在");
        }
        
        return Result.success(pkg);
    }
    
    /**
     * 创建套餐
     */
    @PostMapping
    public Result<RechargePackage> createPackage(@Valid @RequestBody RechargePackage pkg) {
        log.info("创建充值套餐：{}", pkg.getPackageName());
        
        try {
            RechargePackage created = rechargePackageService.createPackage(pkg);
            log.info("创建套餐成功：id={}", created.getId());
            return Result.created(created);
        } catch (IllegalArgumentException e) {
            log.warn("创建套餐失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("创建套餐失败", e);
            return Result.error("创建失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新套餐
     */
    @PutMapping("/{id}")
    public Result<RechargePackage> updatePackage(
            @PathVariable Long id,
            @RequestBody RechargePackage pkg) {
        log.info("更新充值套餐：id={}", id);
        
        try {
            RechargePackage updated = rechargePackageService.updatePackage(id, pkg);
            log.info("更新套餐成功：id={}", id);
            return Result.success(updated);
        } catch (IllegalArgumentException e) {
            log.warn("更新套餐失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("更新套餐失败", e);
            return Result.error("更新失败：" + e.getMessage());
        }
    }
    
    /**
     * 删除套餐
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePackage(@PathVariable Long id) {
        log.info("删除充值套餐：id={}", id);
        
        try {
            rechargePackageService.deletePackage(id);
            log.info("删除套餐成功：id={}", id);
            return Result.noContent();
        } catch (IllegalArgumentException e) {
            log.warn("删除套餐失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("删除套餐失败", e);
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 批量删除套餐
     */
    @DeleteMapping
    public Result<Void> batchDeletePackages(@RequestBody List<Long> ids) {
        log.info("批量删除充值套餐：ids={}", ids);
        
        try {
            rechargePackageService.batchDeletePackages(ids);
            log.info("批量删除套餐成功：{}个", ids.size());
            return Result.noContent();
        } catch (IllegalArgumentException e) {
            log.warn("批量删除套餐失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("批量删除套餐失败", e);
            return Result.error("批量删除失败：" + e.getMessage());
        }
    }
    
    /**
     * 更新套餐状态（上下架）
     */
    @PatchMapping("/{id}/status")
    public Result<Void> updatePackageStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        log.info("更新套餐状态：id={}, status={}", id, body.get("status"));
        
        Integer status = body.get("status");
        if (status == null) {
            return Result.badRequest("状态参数不能为空");
        }
        
        try {
            rechargePackageService.updatePackageStatus(id, status);
            log.info("更新套餐状态成功：id={}, status={}", id, status);
            return Result.success(null);
        } catch (IllegalArgumentException e) {
            log.warn("更新套餐状态失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("更新套餐状态失败", e);
            return Result.error("更新状态失败：" + e.getMessage());
        }
    }
    
    /**
     * 设置推荐套餐
     */
    @PostMapping("/{id}/recommend")
    public Result<Void> setRecommended(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> body) {
        log.info("设置推荐套餐：id={}, isRecommended={}", id, body.get("isRecommended"));
        
        Boolean isRecommended = body.get("isRecommended");
        if (isRecommended == null) {
            return Result.badRequest("推荐状态参数不能为空");
        }
        
        try {
            rechargePackageService.setRecommended(id, isRecommended);
            log.info("设置推荐套餐成功：id={}", id);
            return Result.success(null);
        } catch (IllegalArgumentException e) {
            log.warn("设置推荐套餐失败：{}", e.getMessage());
            return Result.badRequest(e.getMessage());
        } catch (Exception e) {
            log.error("设置推荐套餐失败", e);
            return Result.error("设置推荐失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取所有上架套餐（供前台使用）
     */
    @GetMapping("/active")
    public Result<List<RechargePackage>> getActivePackages() {
        log.info("查询所有上架套餐");
        
        List<RechargePackage> packages = rechargePackageService.getActivePackages();
        return Result.success(packages);
    }
    
    /**
     * 获取推荐套餐（供前台使用）
     */
    @GetMapping("/recommended")
    public Result<List<RechargePackage>> getRecommendedPackages() {
        log.info("查询推荐套餐");
        
        List<RechargePackage> packages = rechargePackageService.getRecommendedPackages();
        return Result.success(packages);
    }
    
    /**
     * 检查套餐名称是否重复
     */
    @GetMapping("/check-name")
    public Result<Map<String, Boolean>> checkPackageName(
            @RequestParam(required = false) Long id,
            @RequestParam String packageName) {
        log.info("检查套餐名称：packageName={}", packageName);
        
        boolean isUnique = rechargePackageService.checkPackageNameUnique(id, packageName);
        
        Map<String, Boolean> result = new HashMap<>();
        result.put("unique", isUnique);
        
        return Result.success(result);
    }
}
