package com.novel.controller;

import com.novel.common.PageResult;
import com.novel.common.Result;
import com.novel.dto.AuthorApplyDTO;
import com.novel.dto.AuthorApplyEnhancedDTO;
import com.novel.dto.AuthorPricingConfigDTO;
import com.novel.dto.CreateChapterDTO;
import com.novel.dto.CreateNovelDTO;
import com.novel.dto.UpdateChapterDTO;
import com.novel.dto.UpdateNovelDTO;
import com.novel.service.AuthorService;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.AuthorPerformanceVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelVO;
import com.novel.vo.StatsVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/authors")
public class AuthorController {

    @Autowired
    private AuthorService authorService;

    @Autowired
    private com.novel.mapper.UserMapper userMapper;

    @GetMapping("/me")
    public Result<java.util.Map<String, Object>> getAuthorInfo(@RequestAttribute("userId") Long userId) {
        com.novel.entity.User user = userMapper.selectById(userId);
        if (user == null) {
            throw new com.novel.exception.BizException(404, "用户不存在");
        }
        java.math.BigDecimal rechargeBalance = user.getRechargeBalance() != null ? user.getRechargeBalance() : java.math.BigDecimal.ZERO;
        java.math.BigDecimal giftBalance = user.getGiftBalance() != null ? user.getGiftBalance() : java.math.BigDecimal.ZERO;
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("id", user.getId());
        result.put("username", user.getUsername());
        result.put("penName", user.getPenName());
        result.put("role", user.getRole());
        result.put("avatar", user.getAvatar());
        result.put("balance", rechargeBalance.add(giftBalance));
        result.put("rechargeBalance", rechargeBalance);
        result.put("giftBalance", giftBalance);
        return Result.success(result);
    }

    @PostMapping("/apply")
    public Result<Void> applyAuthor(
            @RequestAttribute("userId") Long userId,
            @RequestBody AuthorApplyDTO dto) {
        authorService.applyAuthor(userId, dto.getPenName(), dto.getReason());
        return Result.created(null);
    }

    @GetMapping("/apply/status")
    public Result<AuthorApplyVO> getApplyStatus(@RequestAttribute("userId") Long userId) {
        return Result.success(authorService.getApplyStatus(userId));
    }

    @PostMapping("/novels")
    public Result<NovelVO> createNovel(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody CreateNovelDTO dto) {
        return Result.created(authorService.createNovel(userId, dto));
    }

    @GetMapping("/novels")
    public Result<PageResult<NovelVO>> getMyNovels(
            @RequestAttribute("userId") Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status) {
        return Result.success(authorService.getMyNovels(userId, page, size, status));
    }

    @GetMapping("/novels/{id}")
    public Result<NovelVO> getNovelDetail(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(authorService.getNovelDetail(userId, id));
    }

    @PutMapping("/novels/{id}")
    public Result<NovelVO> updateNovel(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateNovelDTO dto) {
        return Result.success(authorService.updateNovel(userId, id, dto));
    }

    @DeleteMapping("/novels/{id}")
    public Result<Void> deleteNovel(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        authorService.deleteNovel(userId, id);
        return Result.noContent();
    }

    @PostMapping("/novels/{novelId}/chapters")
    public Result<ChapterVO> createChapter(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId,
            @Valid @RequestBody CreateChapterDTO dto) {
        dto.setNovelId(novelId);
        return Result.created(authorService.createChapter(userId, dto));
    }

    @GetMapping("/novels/{novelId}/chapters")
    public Result<List<ChapterVO>> getMyChapters(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId) {
        return Result.success(authorService.getMyChapters(userId, novelId));
    }

    @GetMapping("/chapters/{id}")
    public Result<ChapterVO> getChapterDetail(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return Result.success(authorService.getChapterDetail(userId, id));
    }

    @PutMapping("/chapters/{id}")
    public Result<ChapterVO> updateChapter(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody UpdateChapterDTO dto) {
        return Result.success(authorService.updateChapter(userId, id, dto));
    }

    @DeleteMapping("/chapters/{id}")
    public Result<Void> deleteChapter(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        authorService.deleteChapter(userId, id);
        return Result.noContent();
    }

    @PutMapping("/novels/{novelId}/chapters/order")
    public Result<Void> updateChapterOrder(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId,
            @RequestBody List<Long> chapterIds) {
        authorService.updateChapterOrder(userId, novelId, chapterIds);
        return Result.noContent();
    }

    @GetMapping("/stats")
    public Result<StatsVO> getStats(@RequestAttribute("userId") Long userId) {
        return Result.success(authorService.getStats(userId));
    }

    @PutMapping("/novels/{novelId}/shelve")
    public Result<Void> shelveNovel(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId) {
        authorService.shelveNovel(userId, novelId);
        return Result.success(null);
    }

    @PutMapping("/novels/{novelId}/unshelve")
    public Result<Void> unshelveNovel(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId) {
        authorService.unshelveNovel(userId, novelId);
        return Result.success(null);
    }

    @PostMapping("/novels/{novelId}/resubmit")
    public Result<Void> resubmitNovel(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long novelId) {
        adminService.resubmitNovel(novelId, userId);
        return Result.success(null);
    }

    @PostMapping("/chapters/{chapterId}/resubmit")
    public Result<Void> resubmitChapter(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long chapterId) {
        adminService.resubmitChapter(chapterId, userId);
        return Result.success(null);
    }

    @Autowired
    private com.novel.service.AdminService adminService;

    @PostMapping("/apply-enhanced")
    public Result<Void> applyAuthorEnhanced(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody AuthorApplyEnhancedDTO dto) {
        authorService.applyAuthorEnhanced(userId, dto);
        return Result.created(null);
    }

    @GetMapping("/performance")
    public Result<AuthorPerformanceVO> getMyPerformance(@RequestAttribute("userId") Long userId) {
        return Result.success(authorService.getAuthorPerformance(userId));
    }

    @GetMapping("/performance/{authorId}")
    public Result<AuthorPerformanceVO> getAuthorPerformance(@PathVariable Long authorId) {
        return Result.success(authorService.getAuthorPerformance(authorId));
    }

    @GetMapping("/ranking")
    public Result<List<AuthorPerformanceVO>> getAuthorRanking(
            @RequestParam(defaultValue = "readCount") String orderBy,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(authorService.getAuthorRanking(orderBy, limit));
    }

    @GetMapping("/pricing-config")
    public Result<AuthorPricingConfigDTO> getPricingConfig(@RequestAttribute("userId") Long userId) {
        return Result.success(authorService.getPricingConfig(userId));
    }

    @PutMapping("/pricing-config")
    public Result<Void> updatePricingConfig(
            @RequestAttribute("userId") Long userId,
            @Valid @RequestBody AuthorPricingConfigDTO dto) {
        authorService.updatePricingConfig(userId, dto);
        return Result.success(null);
    }
}
