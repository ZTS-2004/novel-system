package com.novel.util;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.novel.entity.*;
import org.apache.ibatis.builder.MapperBuilderAssistant;

public class MybatisPlusTestHelper {

    private static volatile boolean initialized = false;

    public static synchronized void initCache() {
        if (initialized) {
            return;
        }
        MybatisConfiguration configuration = new MybatisConfiguration();
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(configuration, "");

        Class<?>[] entities = {
                User.class,
                Novel.class,
                Chapter.class,
                Purchase.class,
                Recharge.class,
                Order.class,
                Comment.class,
                CommentLike.class,
                Favorite.class,
                AiConversation.class,
                AiMessage.class,
                AiQuickReply.class,
                AiKnowledge.class,
                AiKnowledgeCategory.class,
                AiAgent.class,
                AiTransferLog.class,
                Feedback.class,
                FeedbackLog.class,
                Notification.class,
                News.class,
                AuthorIncome.class,
                ReadingHistory.class,
                Category.class,
                AuthorApply.class,
                Review.class,
                Withdrawal.class,
                AuthorMonthlySettlement.class
        };

        for (Class<?> entity : entities) {
            try {
                if (TableInfoHelper.getTableInfo(entity) == null) {
                    TableInfoHelper.initTableInfo(assistant, entity);
                }
            } catch (Exception e) {
                // ignore
            }
        }

        initialized = true;
    }
}
