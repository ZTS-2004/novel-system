package com.novel.service;

import com.novel.entity.VipMember;
import com.novel.entity.VipPackage;
import com.novel.dto.VipPurchaseDTO;
import java.util.List;

public interface VipService {
    List<VipPackage> getAvailablePackages();
    VipMember getMemberStatus(Long userId);
    VipMember activateVip(Long userId, VipPurchaseDTO dto);
    boolean isVipActive(Long userId);
    VipPackage getCurrentPackage(Long userId);
}
