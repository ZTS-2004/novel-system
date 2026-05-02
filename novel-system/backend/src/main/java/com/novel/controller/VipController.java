package com.novel.controller;

import com.novel.common.Result;
import com.novel.dto.VipPurchaseDTO;
import com.novel.entity.VipMember;
import com.novel.entity.VipPackage;
import com.novel.service.VipService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/vip")
public class VipController {

    @Autowired
    private VipService vipService;

    @GetMapping("/packages")
    public Result<List<VipPackage>> getPackages() {
        return Result.success(vipService.getAvailablePackages());
    }

    @GetMapping("/status")
    public Result<VipMember> getMemberStatus(@RequestAttribute("userId") Long userId) {
        VipMember member = vipService.getMemberStatus(userId);
        return Result.success(member);
    }

    @GetMapping("/info")
    public Result<VipPackage> getVipInfo(@RequestAttribute("userId") Long userId) {
        VipPackage pkg = vipService.getCurrentPackage(userId);
        return Result.success(pkg);
    }

    @PostMapping("/purchase")
    public Result<VipMember> purchase(@RequestBody VipPurchaseDTO dto, @RequestAttribute("userId") Long userId) {
        VipMember member = vipService.activateVip(userId, dto);
        return Result.success(member);
    }

    @GetMapping("/check")
    public Result<Boolean> checkVip(@RequestAttribute("userId") Long userId) {
        boolean isVip = vipService.isVipActive(userId);
        return Result.success(isVip);
    }
}
