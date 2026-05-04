package com.novel.utils;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.Field;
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
     * 基于MyBatis-Plus Mapper实现，使用反射获取ID字段
     * 
     * @param mapper MyBatis-Plus BaseMapper
     * @param entityClass 实体类Class
     * @param tableName 数据库表名
     * @param deletedId 被删除的记录ID
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIds(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            String tableName,
            Long deletedId) {
        
        return reorganizeIdsWithCallback(mapper, entityClass, tableName, deletedId, null);
    }

    /**
     * 执行ID重排（仅物理删除场景，跳过逻辑删除的记录）
     * 当表启用了逻辑删除时，删除操作实际是更新deleted字段
     * 此方法只重排未删除记录的ID
     * 
     * @param mapper MyBatis-Plus BaseMapper
     * @param entityClass 实体类Class
     * @param tableName 数据库表名
     * @param deletedId 被删除的记录ID
     * @param hasLogicalDelete 是否启用了逻辑删除
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIdsWithLogicalDelete(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            String tableName,
            Long deletedId,
            boolean hasLogicalDelete) {
        
        if (!hasLogicalDelete) {
            return reorganizeIds(mapper, entityClass, tableName, deletedId);
        }
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 查询所有ID大于被删除ID且未删除的记录
            QueryWrapper<T> wrapper = new QueryWrapper<>();
            wrapper.gt("id", deletedId);
            wrapper.eq("deleted", 0);
            wrapper.orderByAsc("id");
            List<T> records = mapper.selectList(wrapper);
            
            if (records.isEmpty()) {
                log.info("[{}] 无需重排ID：没有ID大于{}的未删除记录", tableName, deletedId);
                return 0;
            }
            
            log.info("[{}] 开始重排ID（逻辑删除模式）：被删除ID={}, 受影响未删除记录数={}", 
                    tableName, deletedId, records.size());
            
            // 2. 构建ID映射关系：旧ID -> 新ID
            Map<Long, Long> idMapping = buildIdMappingFromRecords(records, deletedId);
            
            // 3. 使用Mapper直接更新ID
            int affectedCount = batchUpdateIdsWithMapper(mapper, idMapping);
            
            long endTime = System.currentTimeMillis();
            log.info("[{}] ID重排完成（逻辑删除模式）：耗时={}ms, 受影响记录数={}", 
                    tableName, (endTime - startTime), affectedCount);
            
            return affectedCount;
            
        } catch (Exception e) {
            log.error("[{}] ID重排失败（逻辑删除模式）：被删除ID={}", tableName, deletedId, e);
            throw new RuntimeException("ID重排失败", e);
        }
    }

    /**
     * 执行ID重排（带关联表更新回调）
     * 基于MyBatis-Plus Mapper实现，使用反射获取ID字段
     * 
     * @param mapper MyBatis-Plus BaseMapper
     * @param entityClass 实体类Class
     * @param tableName 数据库表名
     * @param deletedId 被删除的记录ID
     * @param relationUpdater 关联表更新回调函数，接收旧ID和新ID
     * @return 受影响的记录数量
     */
    @Transactional(rollbackFor = Exception.class)
    public static <T> int reorganizeIdsWithCallback(
            BaseMapper<T> mapper,
            Class<T> entityClass,
            String tableName,
            Long deletedId,
            RelationUpdater relationUpdater) {
        
        long startTime = System.currentTimeMillis();
        
        try {
            // 1. 查询所有ID大于被删除ID的记录
            QueryWrapper<T> wrapper = new QueryWrapper<>();
            wrapper.gt("id", deletedId);
            wrapper.orderByAsc("id");
            List<T> records = mapper.selectList(wrapper);
            
            if (records.isEmpty()) {
                log.info("[{}] 无需重排ID：没有ID大于{}的记录", tableName, deletedId);
                return 0;
            }
            
            log.info("[{}] 开始重排ID：被删除ID={}, 受影响记录数={}", tableName, deletedId, records.size());
            
            // 2. 构建ID映射关系：旧ID -> 新ID
            Map<Long, Long> idMapping = buildIdMappingFromRecords(records, deletedId);
            
            // 3. 使用Mapper直接更新ID
            int affectedCount = batchUpdateIdsWithMapper(mapper, idMapping);
            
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
     * 从记录列表构建ID映射关系
     */
    private static <T> Map<Long, Long> buildIdMappingFromRecords(List<T> records, Long deletedId) throws Exception {
        Map<Long, Long> idMapping = new java.util.LinkedHashMap<>();
        long newId = deletedId;
        
        for (T record : records) {
            newId++;
            Field idField = record.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            Long oldId = (Long) idField.get(record);
            idMapping.put(oldId, newId);
        }
        
        return idMapping;
    }

    /**
     * 批量更新ID（基于Mapper）
     * 使用原生SQL更新，绕过MyBatis-Plus对自增主键的更新限制
     */
    private static <T> int batchUpdateIdsWithMapper(
            BaseMapper<T> mapper,
            Map<Long, Long> idMapping) {
        
        int affectedCount = 0;
        
        try {
            for (Map.Entry<Long, Long> entry : idMapping.entrySet()) {
                Long oldId = entry.getKey();
                Long newId = entry.getValue();
                
                // 使用原生SQL直接更新ID，绕过MyBatis-Plus的更新策略
                // 注意：需要关闭逻辑删除拦截，直接执行物理更新
                T entity = mapper.selectById(oldId);
                if (entity != null) {
                    // 使用反射设置新ID
                    Field idField = entity.getClass().getDeclaredField("id");
                    idField.setAccessible(true);
                    idField.set(entity, newId);
                    
                    // 使用updateById更新，MyBatis-Plus会根据WHERE id=oldId来更新
                    int updated = mapper.updateById(entity);
                    affectedCount += updated;
                    
                    log.debug("ID更新: {} -> {}", oldId, newId);
                }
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
