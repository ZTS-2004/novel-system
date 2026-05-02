package com.novel.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 通用ID重排工具类
 * 用于在删除记录后自动重新排列剩余记录的ID，保持ID连续
 * 
 * 使用场景：当删除任意位置的记录后，后续记录的ID自动向前补齐
 * 例如：删除ID=5的记录后，原ID=6的记录变为ID=5，原ID=7的记录变为ID=6，以此类推
 * 
 * 注意：此工具类会修改主键ID，适用于ID仅作为排序标识、无外部强依赖的场景
 * 对于有外键关联的表，需要同时更新关联表的外键引用
 */
public class IdReorganizer {

    private static final Logger log = LoggerFactory.getLogger(IdReorganizer.class);

    /**
     * 执行ID重排（适用于无外键关联的简单表）
     * 
     * @param jdbcTemplate Spring JdbcTemplate，用于执行原生SQL更新主键
     * @param tableName 数据库表名
     * @param deletedId 被删除的记录ID
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static int reorganizeIds(
            JdbcTemplate jdbcTemplate,
            String tableName,
            Long deletedId) {
        
        return reorganizeIdsWithCallback(jdbcTemplate, tableName, deletedId, null);
    }

    /**
     * 执行ID重排（带关联表更新回调）
     * 
     * @param jdbcTemplate Spring JdbcTemplate，用于执行原生SQL更新主键
     * @param tableName 数据库表名
     * @param deletedId 被删除的记录ID
     * @param relationUpdater 关联表更新回调函数，接收旧ID和新ID
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static int reorganizeIdsWithCallback(
            JdbcTemplate jdbcTemplate,
            String tableName,
            Long deletedId,
            RelationUpdater relationUpdater) {
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 查询所有ID大于被删除ID的记录
            List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM " + tableName + " WHERE id > ? ORDER BY id ASC",
                Long.class,
                deletedId
            );
            
            if (ids.isEmpty()) {
                log.info("[{}] 无需重排ID：没有ID大于{}的记录", tableName, deletedId);
                return 0;
            }
            
            log.info("[{}] 开始重排ID：被删除ID={}, 受影响记录数={}", tableName, deletedId, ids.size());
            
            // 2. 构建ID映射关系：旧ID -> 新ID
            Map<Long, Long> idMapping = buildIdMapping(ids, deletedId);
            
            // 3. 使用原生SQL批量更新ID（避免MyBatis-Plus对自增主键的更新限制）
            int affectedCount = batchUpdateIds(jdbcTemplate, tableName, idMapping);
            
            // 4. 更新关联表的外键引用
            if (relationUpdater != null) {
                relationUpdater.update(idMapping);
            }
            
            long endTime = System.currentTimeMillis();
            log.info("[{}] ID重排完成：耗时={}ms, 受影响记录数={}", tableName, (endTime - startTime), affectedCount);
            
            return affectedCount;
            
        } catch (Exception e) {
            log.error("[{}] ID重排失败：被删除ID={}", tableName, deletedId, e);
            throw new RuntimeException("ID重排失败", e);
        }
    }

    /**
     * 构建ID映射关系
     * 
     * @param ids 需要重排的ID列表
     * @param deletedId 被删除的记录ID
     * @return 旧ID到新ID的映射
     */
    private static Map<Long, Long> buildIdMapping(List<Long> ids, Long deletedId) {
        Map<Long, Long> idMapping = new java.util.LinkedHashMap<>();
        long newId = deletedId;
        
        for (Long oldId : ids) {
            newId++;
            idMapping.put(oldId, newId);
        }
        
        return idMapping;
    }

    /**
     * 批量更新ID
     * 使用原生SQL直接更新主键，绕过MyBatis-Plus对自增主键的更新限制
     * 
     * @param jdbcTemplate Spring JdbcTemplate
     * @param tableName 数据库表名
     * @param idMapping ID映射关系
     * @return 受影响的记录数量
     */
    private static int batchUpdateIds(
            JdbcTemplate jdbcTemplate,
            String tableName,
            Map<Long, Long> idMapping) {
        
        int affectedCount = 0;
        
        try {
            for (Map.Entry<Long, Long> entry : idMapping.entrySet()) {
                Long oldId = entry.getKey();
                Long newId = entry.getValue();
                
                String sql = "UPDATE " + tableName + " SET id = ? WHERE id = ?";
                int updated = jdbcTemplate.update(sql, newId, oldId);
                affectedCount += updated;
            }
            
        } catch (Exception e) {
            log.error("批量更新ID失败", e);
            throw new RuntimeException("批量更新ID失败", e);
        }
        
        return affectedCount;
    }

    /**
     * 关联表更新器接口
     * 用于在ID重排后更新关联表的外键引用
     */
    @FunctionalInterface
    public interface RelationUpdater {
        /**
         * 更新关联表的外键引用
         * 
         * @param idMapping 旧ID到新ID的映射
         */
        void update(Map<Long, Long> idMapping);
    }
}
