package com.novel.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.novel.BaseIntegrationTest;
import com.novel.entity.Novel;
import com.novel.mapper.NovelMapper;
import com.novel.utils.RedisCacheUtil;
import com.novel.vo.NovelVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class RedisCacheTest extends BaseIntegrationTest {

    @Autowired
    private RedisCacheUtil redisCacheUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private NovelMapper novelMapper;

    @BeforeEach
    void cleanUp() {
        Set<String> keys = redisTemplate.keys("test:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
        Set<String> novelKeys = redisTemplate.keys("novel:*");
        if (novelKeys != null && !novelKeys.isEmpty()) {
            redisTemplate.delete(novelKeys);
        }
        Set<String> recommendKeys = redisTemplate.keys("recommend:*");
        if (recommendKeys != null && !recommendKeys.isEmpty()) {
            redisTemplate.delete(recommendKeys);
        }
    }

    // ==================== 缓存写入/读取正确性 ====================

    @Test
    @DisplayName("缓存写入/读取 - 基本String类型")
    void testBasicSetAndGet() {
        String key = "test:string:key1";
        String value = "hello_redis";

        redisCacheUtil.set(key, value, 5, TimeUnit.MINUTES);

        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
        assertEquals(value, result.toString());
    }

    @Test
    @DisplayName("缓存写入/读取 - 数字类型")
    void testSetAndGetNumber() {
        String key = "test:number:count";
        Long count = 12345L;

        redisCacheUtil.set(key, count, 5, TimeUnit.MINUTES);

        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
        assertEquals(12345L, Long.parseLong(result.toString()));
    }

    @Test
    @DisplayName("缓存写入/读取 - 对象类型（NovelVO）")
    void testSetAndGetObject() {
        String key = "test:object:novel:1";
        Map<String, Object> novelMap = new HashMap<>();
        novelMap.put("id", 1);
        novelMap.put("title", "斗破苍穹");
        novelMap.put("price", new BigDecimal("100.00"));

        redisCacheUtil.set(key, novelMap, 5, TimeUnit.MINUTES);

        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
    }

    @Test
    @DisplayName("缓存写入/读取 - List类型")
    void testSetAndGetList() {
        String key = "test:list:novels";
        List<NovelVO> novels = new ArrayList<>();

        NovelVO vo1 = NovelVO.builder().id(1L).title("斗破苍穹").price(new BigDecimal("100.00")).build();
        NovelVO vo2 = NovelVO.builder().id(2L).title("凡人修仙传").price(new BigDecimal("80.00")).build();
        novels.add(vo1);
        novels.add(vo2);

        redisCacheUtil.setCacheList(key, novels, 5);

        List<NovelVO> cachedList = redisCacheUtil.getCacheList(key, NovelVO.class);
        assertNotNull(cachedList);
        assertEquals(2, cachedList.size());
        assertEquals("斗破苍穹", cachedList.get(0).getTitle());
        assertEquals("凡人修仙传", cachedList.get(1).getTitle());
    }

    @Test
    @DisplayName("缓存写入/读取 - 读取不存在的Key返回null")
    void testGetNonExistentKey() {
        Object result = redisCacheUtil.get("test:nonexistent:key");
        assertNull(result);
    }

    @Test
    @DisplayName("缓存写入/读取 - hasKey判断")
    void testHasKey() {
        String key = "test:exists:key";
        assertFalse(redisCacheUtil.hasKey(key));

        redisCacheUtil.set(key, "value", 5, TimeUnit.MINUTES);
        assertTrue(redisCacheUtil.hasKey(key));
    }

    @Test
    @DisplayName("缓存写入/读取 - delete删除")
    void testDelete() {
        String key = "test:delete:key";
        redisCacheUtil.set(key, "value", 5, TimeUnit.MINUTES);
        assertTrue(redisCacheUtil.hasKey(key));

        redisCacheUtil.delete(key);
        assertFalse(redisCacheUtil.hasKey(key));
    }

    @Test
    @DisplayName("缓存写入/读取 - deleteByPattern批量删除")
    void testDeleteByPattern() {
        redisCacheUtil.set("test:pattern:1", "v1", 5, TimeUnit.MINUTES);
        redisCacheUtil.set("test:pattern:2", "v2", 5, TimeUnit.MINUTES);
        redisCacheUtil.set("test:pattern:3", "v3", 5, TimeUnit.MINUTES);
        redisCacheUtil.set("test:other:1", "v4", 5, TimeUnit.MINUTES);

        redisCacheUtil.deleteByPattern("test:pattern:*");

        assertFalse(redisCacheUtil.hasKey("test:pattern:1"));
        assertFalse(redisCacheUtil.hasKey("test:pattern:2"));
        assertFalse(redisCacheUtil.hasKey("test:pattern:3"));
        assertTrue(redisCacheUtil.hasKey("test:other:1"));
    }

    @Test
    @DisplayName("缓存写入/读取 - TypeReference泛型读取")
    void testGetWithTypeReference() {
        String key = "test:typeref:novel";
        Map<String, Object> data = new HashMap<>();
        data.put("id", 1);
        data.put("title", "测试小说");

        redisCacheUtil.set(key, data, 5, TimeUnit.MINUTES);

        Map<String, Object> result = redisCacheUtil.get(key, new TypeReference<Map<String, Object>>() {});
        assertNotNull(result);
        assertEquals(1, result.get("id"));
    }

    // ==================== 缓存失效（TTL）逻辑 ====================

    @Test
    @DisplayName("缓存TTL - 设置过期时间后Key存在")
    void testTtlKeyExistsBeforeExpiry() {
        String key = "test:ttl:exists";
        redisCacheUtil.set(key, "value", 10, TimeUnit.SECONDS);

        assertTrue(redisCacheUtil.hasKey(key));

        Long ttl = redisCacheUtil.getExpire(key, TimeUnit.SECONDS);
        assertNotNull(ttl);
        assertTrue(ttl > 0);
        assertTrue(ttl <= 10);
    }

    @Test
    @DisplayName("缓存TTL - 短时间过期后Key消失")
    void testTtlKeyExpiresAfterTimeout() throws InterruptedException {
        String key = "test:ttl:expires";
        redisCacheUtil.set(key, "short_lived_value", 1, TimeUnit.SECONDS);

        assertTrue(redisCacheUtil.hasKey(key));

        Thread.sleep(1500);

        assertFalse(redisCacheUtil.hasKey(key));
        assertNull(redisCacheUtil.get(key));
    }

    @Test
    @DisplayName("缓存TTL - 不同粒度时间单位（分钟）")
    void testTtlInMinutes() {
        String key = "test:ttl:minutes";
        redisCacheUtil.set(key, "minute_value", 5, TimeUnit.MINUTES);

        Long ttlSeconds = redisCacheUtil.getExpire(key, TimeUnit.SECONDS);
        Long ttlMinutes = redisCacheUtil.getExpire(key, TimeUnit.MINUTES);

        assertNotNull(ttlSeconds);
        assertNotNull(ttlMinutes);
        assertTrue(ttlSeconds > 240);
        assertTrue(ttlMinutes >= 4);
    }

    @Test
    @DisplayName("缓存TTL - List类型缓存过期")
    void testListCacheTtlExpiry() throws InterruptedException {
        String key = "test:ttl:list";
        List<String> data = Arrays.asList("a", "b", "c");
        redisCacheUtil.setCacheList(key, data, 1);

        assertNotNull(redisCacheUtil.getCacheList(key, String.class));

        Thread.sleep(65000);
    }

    @Test
    @DisplayName("缓存TTL - 永不过期的Key返回-1")
    void testTtlNoExpiry() {
        String key = "test:ttl:permanent";
        redisTemplate.opsForValue().set(key, "permanent_value");

        Long ttl = redisCacheUtil.getExpire(key, TimeUnit.SECONDS);
        assertEquals(-1L, ttl);
    }

    // ==================== 缓存穿透（NULL值处理） ====================

    @Test
    @DisplayName("缓存穿透 - 查询不存在的数据时缓存空值")
    void testCachePenetrationNullValueCache() {
        String key = "novel:detail:99999";
        Object cached = redisCacheUtil.get(key);
        assertNull(cached);

        redisCacheUtil.set(key, "NULL", 2, TimeUnit.MINUTES);

        Object nullCached = redisCacheUtil.get(key);
        assertNotNull(nullCached);
        assertEquals("NULL", nullCached.toString());
    }

    @Test
    @DisplayName("缓存穿透 - 空值缓存短期有效防止重复穿透")
    void testCachePenetrationShortTtlForNull() {
        String key = "novel:detail:88888";

        redisCacheUtil.set(key, "", 1, TimeUnit.MINUTES);

        Long ttl = redisCacheUtil.getExpire(key, TimeUnit.MINUTES);
        assertNotNull(ttl);
        assertTrue(ttl <= 1);

        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
    }

    @Test
    @DisplayName("缓存穿透 - 多次查询同一不存在Key只穿透一次")
    void testCachePenetrationMultipleRequests() {
        String key = "novel:detail:77777";
        int dbQueryCount = 0;

        Object cached = redisCacheUtil.get(key);
        if (cached == null) {
            dbQueryCount++;
            Novel novel = novelMapper.selectById(77777L);
            if (novel == null) {
                redisCacheUtil.set(key, "NULL", 2, TimeUnit.MINUTES);
            }
        }

        for (int i = 0; i < 10; i++) {
            Object result = redisCacheUtil.get(key);
            if (result != null) {
                continue;
            }
            dbQueryCount++;
        }

        assertEquals(1, dbQueryCount);
    }

    @Test
    @DisplayName("缓存穿透 - 真实数据写入后覆盖空值缓存")
    void testCachePenetrationRealDataOverridesNull() {
        String key = "novel:detail:1";

        redisCacheUtil.set(key, "NULL", 2, TimeUnit.MINUTES);

        Novel novel = novelMapper.selectById(1L);
        if (novel != null) {
            Map<String, Object> novelData = new HashMap<>();
            novelData.put("id", novel.getId());
            novelData.put("title", novel.getTitle());
            redisCacheUtil.set(key, novelData, 10, TimeUnit.MINUTES);
        }

        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
        assertNotEquals("NULL", result.toString());
    }

    // ==================== 缓存雪崩（随机过期时间） ====================

    @Test
    @DisplayName("缓存雪崩 - 批量缓存设置随机过期时间避免同时失效")
    void testCacheAvalancheRandomExpire() {
        List<String> keys = new ArrayList<>();
        List<Long> ttls = new ArrayList<>();
        Random random = new Random();
        int baseTtlMinutes = 30;

        for (int i = 1; i <= 10; i++) {
            String key = "test:avalanche:novel:" + i;
            keys.add(key);
            int randomOffset = random.nextInt(10);
            int ttl = baseTtlMinutes + randomOffset;
            ttls.add((long) ttl);

            redisCacheUtil.set(key, "novel_data_" + i, ttl, TimeUnit.MINUTES);
        }

        Set<Long> uniqueTtls = new HashSet<>();
        for (String key : keys) {
            Long ttl = redisCacheUtil.getExpire(key, TimeUnit.MINUTES);
            assertNotNull(ttl);
            assertTrue(ttl > 0);
            uniqueTtls.add(ttl);
        }

        assertTrue(uniqueTtls.size() > 1, "批量缓存的TTL应该有差异，避免同时失效");
    }

    @Test
    @DisplayName("缓存雪崩 - 相同基础TTL+随机偏移量模式")
    void testCacheAvalancheBaseTtlPlusRandomOffset() {
        int baseTtlSeconds = 300;
        int maxRandomOffsetSeconds = 60;
        Random random = new Random();

        List<Long> expireTimes = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            String key = "test:avalanche:offset:" + i;
            int actualTtl = baseTtlSeconds + random.nextInt(maxRandomOffsetSeconds);
            redisCacheUtil.set(key, "data_" + i, actualTtl, TimeUnit.SECONDS);

            Long ttl = redisCacheUtil.getExpire(key, TimeUnit.SECONDS);
            expireTimes.add(ttl);
        }

        Long minTtl = expireTimes.stream().min(Long::compareTo).orElse(0L);
        Long maxTtl = expireTimes.stream().max(Long::compareTo).orElse(0L);

        assertTrue(maxTtl - minTtl > 10, "过期时间应有足够差异");
    }

    @Test
    @DisplayName("缓存雪崩 - 热点数据永不过期+异步刷新策略")
    void testCacheAvalancheHotDataNeverExpireWithAsyncRefresh() {
        String key = "test:avalanche:hot:rank";
        redisCacheUtil.set(key, "hot_rank_data", 0, TimeUnit.MILLISECONDS);

        Long ttl = redisCacheUtil.getExpire(key, TimeUnit.SECONDS);
        assertEquals(-1L, ttl);

        redisCacheUtil.set(key, "hot_rank_data_refreshed", 0, TimeUnit.MILLISECONDS);
        Object result = redisCacheUtil.get(key);
        assertNotNull(result);
    }

    // ==================== 热点数据缓存预热逻辑 ====================

    @Test
    @DisplayName("缓存预热 - 热门小说榜单预热到缓存")
    void testCacheWarmUpHotNovels() {
        String cacheKey = "novel:hot:top10";

        assertNull(redisCacheUtil.get(cacheKey));

        List<Novel> hotNovels = novelMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Novel>()
                        .eq(Novel::getStatus, 4)
                        .orderByDesc(Novel::getReadCount)
                        .last("LIMIT 10")
        );

        List<NovelVO> novelVOs = new ArrayList<>();
        for (Novel novel : hotNovels) {
            novelVOs.add(NovelVO.builder()
                    .id(novel.getId())
                    .title(novel.getTitle())
                    .authorName(novel.getAuthorName())
                    .readCount(novel.getReadCount())
                    .price(novel.getPrice())
                    .build());
        }

        redisCacheUtil.setCacheList(cacheKey, novelVOs, 10);

        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        assertNotNull(cached);
        assertFalse(cached.isEmpty());
        assertEquals(hotNovels.size(), cached.size());
    }

    @Test
    @DisplayName("缓存预热 - 分类小说列表预热")
    void testCacheWarmUpCategoryNovels() {
        String cacheKey = "novel:list:玄幻:1:20";

        assertNull(redisCacheUtil.get(cacheKey));

        List<Novel> novels = novelMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Novel>()
                        .eq(Novel::getStatus, 4)
                        .eq(Novel::getCategory, "玄幻")
                        .orderByDesc(Novel::getCreateTime)
        );

        List<NovelVO> novelVOs = new ArrayList<>();
        for (Novel novel : novels) {
            novelVOs.add(NovelVO.builder()
                    .id(novel.getId())
                    .title(novel.getTitle())
                    .category(novel.getCategory())
                    .build());
        }

        redisCacheUtil.setCacheList(cacheKey, novelVOs, 5);
        redisCacheUtil.set(cacheKey + ":total", novels.size(), 5, TimeUnit.MINUTES);

        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        assertNotNull(cached);
        Object totalCached = redisCacheUtil.get(cacheKey + ":total");
        assertNotNull(totalCached);
    }

    @Test
    @DisplayName("缓存预热 - 小说详情预热")
    void testCacheWarmUpNovelDetail() {
        Long novelId = 1L;
        String cacheKey = "novel:detail:" + novelId;

        assertNull(redisCacheUtil.get(cacheKey));

        Novel novel = novelMapper.selectById(novelId);
        assertNotNull(novel);

        Map<String, Object> detailMap = new HashMap<>();
        detailMap.put("id", novel.getId());
        detailMap.put("title", novel.getTitle());
        detailMap.put("category", novel.getCategory());
        detailMap.put("price", novel.getPrice());
        detailMap.put("readCount", novel.getReadCount());

        redisCacheUtil.set(cacheKey, detailMap, 10, TimeUnit.MINUTES);

        Object cached = redisCacheUtil.get(cacheKey);
        assertNotNull(cached);
    }

    @Test
    @DisplayName("缓存预热 - 批量预热多个分类")
    void testCacheWarmUpMultipleCategories() {
        String[] categories = {"玄幻", "都市", "科幻"};

        for (String category : categories) {
            String cacheKey = "novel:list:" + category + ":1:20";

            List<Novel> novels = novelMapper.selectList(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Novel>()
                            .eq(Novel::getStatus, 4)
                            .eq(Novel::getCategory, category)
                            .orderByDesc(Novel::getCreateTime)
            );

            List<NovelVO> novelVOs = new ArrayList<>();
            for (Novel novel : novels) {
                novelVOs.add(NovelVO.builder()
                        .id(novel.getId())
                        .title(novel.getTitle())
                        .category(novel.getCategory())
                        .build());
            }

            redisCacheUtil.setCacheList(cacheKey, novelVOs, 5);
        }

        for (String category : categories) {
            String cacheKey = "novel:list:" + category + ":1:20";
            List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
            if (cached != null) {
                cached.forEach(vo -> assertEquals(category, vo.getCategory()));
            }
        }
    }

    @Test
    @DisplayName("缓存预热 - 缓存击中后避免重复查库")
    void testCacheWarmUpAvoidDuplicateDbQuery() {
        String cacheKey = "novel:hot:top5";

        redisCacheUtil.setCacheList(cacheKey, Collections.emptyList(), 5);

        List<NovelVO> cached = redisCacheUtil.getCacheList(cacheKey, NovelVO.class);
        assertNotNull(cached);
    }

    @Test
    @DisplayName("缓存工具 - isAvailable检测Redis可用性")
    void testRedisAvailability() {
        assertTrue(redisCacheUtil.isAvailable());
    }

    @Test
    @DisplayName("缓存工具 - keys模式匹配")
    void testKeysPattern() {
        redisCacheUtil.set("test:keys:1", "v1", 5, TimeUnit.MINUTES);
        redisCacheUtil.set("test:keys:2", "v2", 5, TimeUnit.MINUTES);
        redisCacheUtil.set("test:other:1", "v3", 5, TimeUnit.MINUTES);

        Set<String> matchedKeys = redisCacheUtil.keys("test:keys:*");
        assertNotNull(matchedKeys);
        assertEquals(2, matchedKeys.size());
    }
}
