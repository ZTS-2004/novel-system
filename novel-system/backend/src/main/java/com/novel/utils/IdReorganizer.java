package com.novel.utils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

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
     * @param mapper MyBatis-Plus Mapper接口
     * @param entityClass 实体类Class
     * @param deletedId 被删除的记录ID
     * @param <T> 实体类型
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIds(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            Long deletedId) {
        
        return reorganizeIdsWithCallback(mapper, entityClass, deletedId, null, null);
    }

    /**
     * 执行ID重排（带关联表更新回调）
     * 
     * @param mapper MyBatis-Plus Mapper接口
     * @param entityClass 实体类Class
     * @param deletedId 被删除的记录ID
     * @param relationUpdater 关联表更新回调函数，接收旧ID和新ID
     * @param <T> 实体类型
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIdsWithCallback(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            Long deletedId,
            RelationUpdater relationUpdater) {
        
        return reorganizeIdsWithCallback(mapper, entityClass, deletedId, relationUpdater, null);
    }

    /**
     * 执行ID重排（完整版，支持关联表更新和自定义日志）
     * 
     * @param mapper MyBatis-Plus Mapper接口
     * @param entityClass 实体类Class
     * @param deletedId 被删除的记录ID
     * @param relationUpdater 关联表更新回调函数，接收旧ID和新ID
     * @param tableName 表名（用于日志记录）
     * @param <T> 实体类型
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIdsWithCallback(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            Long deletedId,
            RelationUpdater relationUpdater,
            String tableName) {
        
        long startTime = System.currentTimeMillis();
        String logTableName = tableName != null ? tableName : entityClass.getSimpleName();
        
        try {
            // 1. 查询所有ID大于被删除ID的记录
            LambdaQueryWrapper<T> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.gt(T::getId, deletedId)
                       .orderByAsc(T::getId);
            
            List<T> records = mapper.selectList(queryWrapper);
            
            if (records.isEmpty()) {
                log.info("[{}] 无需重排ID：没有ID大于{}的记录", logTableName, deletedId);
                return 0;
            }
            
            log.info("[{}] 开始重排ID：被删除ID={}, 受影响记录数={}", logTableName, deletedId, records.size());
            
            // 2. 构建ID映射关系：旧ID -> 新ID
            Map<Long, Long> idMapping = buildIdMapping(records, deletedId);
            
            // 3. 批量更新ID（使用两步更新法避免主键冲突）
            int affectedCount = batchUpdateIds(mapper, records, idMapping);
            
            // 4. 更新关联表的外键引用
            if (relationUpdater != null) {
                relationUpdater.update(idMapping);
            }
            
            long endTime = System.currentTimeMillis();
            log.info("[{}] ID重排完成：耗时={}ms, 受影响记录数={}", logTableName, (endTime - startTime), affectedCount);
            
            return affectedCount;
            
        } catch (Exception e) {
            log.error("[{}] ID重排失败：被删除ID={}", logTableName, deletedId, e);
            throw new RuntimeException("ID重排失败", e);
        }
    }

    /**
     * 构建ID映射关系
     * 
     * @param records 需要重排的记录列表
     * @param deletedId 被删除的记录ID
     * @return 旧ID到新ID的映射
     */
    private static <T> Map<Long, Long> buildIdMapping(List<T> records, Long deletedId) {
        Map<Long, Long> idMapping = new java.util.LinkedHashMap<>();
        long newId = deletedId;
        
        for (T record : records) {
            Long oldId = record.getId();
            newId++;
            idMapping.put(oldId, newId);
        }
        
        return idMapping;
    }

    /**
     * 批量更新ID
     * 使用两步更新法避免主键冲突：
     * 1. 先将所有ID更新为负数（临时ID）
     * 2. 再将临时ID更新为目标ID
     * 
     * @param mapper MyBatis-Plus Mapper接口
     * @param records 需要更新的记录列表
     * @param idMapping ID映射关系
     * @return 受影响的记录数量
     */
    private static <T> int batchUpdateIds(
            BaseMapper<T> mapper,
            List<T> records,
            Map<Long, Long> idMapping) {
        
        int affectedCount = 0;
        
        try {
            // 第一步：将所有ID更新为负数（临时ID）
            for (T record : records) {
                Long oldId = record.getId();
                Long tempId = -oldId;
                
                LambdaUpdateWrapper<T> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(T::getId, oldId)
                            .set(T::getId, tempId);
                
                mapper.update(null, updateWrapper);
            }
            
            // 第二步：将临时ID更新为目标ID
            for (T record : records) {
                Long oldId = record.getId();
                Long tempId = -oldId;
                Long newId = idMapping.get(oldId);
                
                LambdaUpdateWrapper<T> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(T::getId, tempId)
                            .set(T::getId, newId);
                
                mapper.update(null, updateWrapper);
                affectedCount++;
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
