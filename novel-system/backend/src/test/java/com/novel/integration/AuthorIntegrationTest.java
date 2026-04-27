package com.novel.integration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.novel.common.Constants;
import com.novel.common.enums.ErrorCode;
import com.novel.common.enums.RoleEnum;
import com.novel.common.enums.StatusEnum;
import com.novel.dto.CreateChapterDTO;
import com.novel.dto.CreateNovelDTO;
import com.novel.entity.*;
import com.novel.exception.BizException;
import com.novel.mapper.*;
import com.novel.service.AuthorService;
import com.novel.service.NovelService;
import com.novel.vo.AuthorApplyVO;
import com.novel.vo.ChapterVO;
import com.novel.vo.NovelVO;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("作者模块集成测试 - 验证作者创作收益闭环")
class AuthorIntegrationTest {

    @Autowired
    private AuthorService authorService;

    @Autowired
    private NovelService novelService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private NovelMapper novelMapper;

    @Autowired
    private ChapterMapper chapterMapper;

    @Autowired
    private AuthorApplyMapper authorApplyMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    private User testUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("test_author_" + System.currentTimeMillis());
        testUser.setPassword("$2a$10$xxx");
        testUser.setRole(RoleEnum.USER.getValue());
        testUser.setStatus(StatusEnum.NORMAL);
        testUser.setRechargeBalance(BigDecimal.ZERO);
        testUser.setGiftBalance(BigDecimal.ZERO);
        userMapper.insert(testUser);

        adminUser = new User();
        adminUser.setUsername("test_admin_" + System.currentTimeMillis());
        adminUser.setPassword("$2a$10$xxx");
        adminUser.setRole(RoleEnum.ADMIN.getValue());
        adminUser.setStatus(StatusEnum.NORMAL);
        userMapper.insert(adminUser);
    }

    @AfterEach
    void tearDown() {
        if (testUser != null && testUser.getId() != null) {
            userMapper.deleteById(testUser.getId());
        }
        if (adminUser != null && adminUser.getId() != null) {
            userMapper.deleteById(adminUser.getId());
        }
    }

    @Test
    @DisplayName("测试4.1: 用户申请成为作者-验证申请流程")
    void testApplyAuthor_Success() {
        String penName = "测试作者";
        String reason = "热爱创作";

        authorService.applyAuthor(testUser.getId(), penName, reason);

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, testUser.getId());
        AuthorApply apply = authorApplyMapper.selectOne(wrapper);

        assertNotNull(apply);
        assertEquals(penName, apply.getPenName());
        assertEquals(reason, apply.getReason());
        assertEquals(StatusEnum.APPLY_PENDING, apply.getStatus().intValue());
    }

    @Test
    @DisplayName("测试4.2: 用户申请成为作者-笔名为空时抛出异常")
    void testApplyAuthor_EmptyPenName_ThrowsException() {
        BizException exception = assertThrows(BizException.class, () -> {
            authorService.applyAuthor(testUser.getId(), "", "热爱创作");
        });

        assertEquals(ErrorCode.PEN_NAME_REQUIRED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试4.3: 用户申请成为作者-笔名长度不符合要求时抛出异常")
    void testApplyAuthor_PenNameLengthInvalid_ThrowsException() {
        BizException exception = assertThrows(BizException.class, () -> {
            authorService.applyAuthor(testUser.getId(), "A", "热爱创作");
        });

        assertEquals(ErrorCode.PEN_NAME_LENGTH_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试4.4: 用户申请成为作者-已存在的申请会更新状态")
    void testApplyAuthor_ExistingApplication_UpdatesStatus() {
        String penName1 = "作者甲";
        String penName2 = "作者乙";

        authorService.applyAuthor(testUser.getId(), penName1, "理由1");
        authorService.applyAuthor(testUser.getId(), penName2, "理由2");

        LambdaQueryWrapper<AuthorApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuthorApply::getUserId, testUser.getId());
        AuthorApply apply = authorApplyMapper.selectOne(wrapper);

        assertNotNull(apply);
        assertEquals(penName2, apply.getPenName());
    }

    @Test
    @DisplayName("测试4.5: 获取作者申请状态-待审核状态")
    void testGetApplyStatus_PendingStatus() {
        authorService.applyAuthor(testUser.getId(), "测试作者", "测试理由");

        AuthorApplyVO status = authorService.getApplyStatus(testUser.getId());

        assertNotNull(status);
        assertEquals(0, status.getStatus());
        assertEquals("待审核", status.getStatusText());
    }

    @Test
    @DisplayName("测试4.6: 作者创建小说-小说状态为待审核")
    void testCreateNovel_StatusIsPending() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        CreateNovelDTO dto = new CreateNovelDTO();
        dto.setTitle("测试小说");
        dto.setCategory("玄幻");
        dto.setIntro("这是一本测试小说");
        dto.setPrice(new BigDecimal("10.00"));

        NovelVO novel = authorService.createNovel(testUser.getId(), dto);

        assertNotNull(novel);
        assertEquals("测试小说", novel.getTitle());
        assertEquals(StatusEnum.NOVEL_PENDING, novel.getStatus());
    }

    @Test
    @DisplayName("测试4.7: 非作者用户创建小说-抛出权限异常")
    void testCreateNovel_NonAuthor_ThrowsException() {
        CreateNovelDTO dto = new CreateNovelDTO();
        dto.setTitle("测试小说");
        dto.setCategory("玄幻");

        BizException exception = assertThrows(BizException.class, () -> {
            authorService.createNovel(testUser.getId(), dto);
        });

        assertEquals(ErrorCode.AUTHOR_NOT_APPROVED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试4.8: 作者创建章节-章节创建成功")
    void testCreateChapter_Success() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        Novel novel = new Novel();
        novel.setTitle("测试小说");
        novel.setAuthorId(testUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0L);
        novel.setCreateTime(java.time.LocalDateTime.now());
        novel.setUpdateTime(java.time.LocalDateTime.now());
        novelMapper.insert(novel);

        CreateChapterDTO dto = new CreateChapterDTO();
        dto.setNovelId(novel.getId());
        dto.setTitle("第一章 测试章节");
        dto.setContent("章节内容正文");
        dto.setPrice(new BigDecimal("0.10"));

        ChapterVO chapter = authorService.createChapter(testUser.getId(), dto);

        assertNotNull(chapter);
        assertEquals("第一章 测试章节", chapter.getTitle());
        assertEquals(1, chapter.getChapterOrder());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试4.9: 作者删除自己的小说-成功删除")
    void testDeleteNovel_ByOwner_Success() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        Novel novel = new Novel();
        novel.setTitle("待删除小说");
        novel.setAuthorId(testUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0L);
        novel.setCreateTime(java.time.LocalDateTime.now());
        novel.setUpdateTime(java.time.LocalDateTime.now());
        novelMapper.insert(novel);

        assertDoesNotThrow(() -> {
            authorService.deleteNovel(testUser.getId(), novel.getId());
        });

        Novel deleted = novelMapper.selectById(novel.getId());
        assertNull(deleted);
    }

    @Test
    @DisplayName("测试4.10: 作者删除他人的小说-抛出无权异常")
    void testDeleteNovel_NotOwner_ThrowsException() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        User otherAuthor = new User();
        otherAuthor.setUsername("other_author_" + System.currentTimeMillis());
        otherAuthor.setPassword("$2a$10$xxx");
        otherAuthor.setRole(RoleEnum.AUTHOR.getValue());
        otherAuthor.setStatus(StatusEnum.NORMAL);
        userMapper.insert(otherAuthor);

        Novel novel = new Novel();
        novel.setTitle("他人小说");
        novel.setAuthorId(otherAuthor.getId());
        novel.setAuthorName("其他作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_PENDING);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0L);
        novel.setCreateTime(java.time.LocalDateTime.now());
        novel.setUpdateTime(java.time.LocalDateTime.now());
        novelMapper.insert(novel);

        BizException exception = assertThrows(BizException.class, () -> {
            authorService.deleteNovel(testUser.getId(), novel.getId());
        });

        assertEquals(ErrorCode.NOVEL_NOT_BELONG_TO_AUTHOR.getCode(), exception.getCode());

        novelMapper.deleteById(novel.getId());
        userMapper.deleteById(otherAuthor.getId());
    }

    @Test
    @DisplayName("测试4.11: 作者获取自己的小说列表-返回自己的小说")
    void testGetMyNovels_ReturnsOwnNovelsOnly() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        for (int i = 0; i < 3; i++) {
            Novel novel = new Novel();
            novel.setTitle("我的小说" + i);
            novel.setAuthorId(testUser.getId());
            novel.setAuthorName("测试作者");
            novel.setCategory("玄幻");
            novel.setStatus(StatusEnum.NOVEL_ONLINE);
            novel.setPrice(new BigDecimal("10.00"));
            novel.setReadCount(0L);
            novel.setCreateTime(java.time.LocalDateTime.now());
            novel.setUpdateTime(java.time.LocalDateTime.now());
            novelMapper.insert(novel);
        }

        var result = authorService.getMyNovels(testUser.getId(), 1, 10, null);

        assertNotNull(result);
        assertEquals(3, result.getRecords().size());

        novelMapper.delete(new LambdaQueryWrapper<Novel>().eq(Novel::getAuthorId, testUser.getId()));
    }

    @Test
    @DisplayName("测试4.12: 修改笔名-同时更新小说作者名")
    void testUpdatePenName_UpdatesNovelAuthorName() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        testUser.setPenName("旧笔名");
        userMapper.updateById(testUser);

        Novel novel = new Novel();
        novel.setTitle("测试小说");
        novel.setAuthorId(testUser.getId());
        novel.setAuthorName("旧笔名");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0L);
        novel.setCreateTime(java.time.LocalDateTime.now());
        novel.setUpdateTime(java.time.LocalDateTime.now());
        novelMapper.insert(novel);

        String newPenName = "新笔名";
        authorService.updatePenName(testUser.getId(), newPenName);

        Novel updatedNovel = novelMapper.selectById(novel.getId());
        assertEquals(newPenName, updatedNovel.getAuthorName());

        novelMapper.deleteById(novel.getId());
    }

    @Test
    @DisplayName("测试4.13: 作者修改小说信息-成功修改")
    void testUpdateNovel_Success() {
        testUser.setRole(RoleEnum.AUTHOR.getValue());
        userMapper.updateById(testUser);

        Novel novel = new Novel();
        novel.setTitle("原标题");
        novel.setAuthorId(testUser.getId());
        novel.setAuthorName("测试作者");
        novel.setCategory("玄幻");
        novel.setStatus(StatusEnum.NOVEL_ONLINE);
        novel.setPrice(new BigDecimal("10.00"));
        novel.setReadCount(0L);
        novel.setCreateTime(java.time.LocalDateTime.now());
        novel.setUpdateTime(java.time.LocalDateTime.now());
        novelMapper.insert(novel);

        com.novel.dto.UpdateNovelDTO dto = new com.novel.dto.UpdateNovelDTO();
        dto.setTitle("新标题");
        dto.setCategory("都市");

        NovelVO updated = authorService.updateNovel(testUser.getId(), novel.getId(), dto);

        assertNotNull(updated);
        assertEquals("新标题", updated.getTitle());
        assertEquals("都市", updated.getCategory());

        novelMapper.deleteById(novel.getId());
    }
}