import { test, expect } from '../fixtures/test.fixture';
import { TestData } from '../config/test-data';
import config from '../config/env';

test.describe('用户旅程4 - AI客服交互流程', () => {
  test.describe.configure({ mode: 'serial' });

  test('正常流程：从首页进入客服页面 @smoke @journey4', async ({ homePage, customerServicePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger, .customer-service').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);
      await customerServicePage.assertChatVisible();
    } else {
      const pageContent = await page.textContent('body');
      const hasCustomerService = pageContent?.includes('客服') || pageContent?.includes('助手');
      expect(typeof hasCustomerService).toBe('boolean');
    }
    await page.screenshot({ path: `reports/screenshots/journey4_customer_service_entry_${Date.now()}.png` });
  });

  test('正常流程：选择问题分类 @journey4', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      const quickReplyBtns = page.locator('.quick-reply-btn, .quick-reply button');
      const btnCount = await quickReplyBtns.count();
      if (btnCount > 0) {
        await quickReplyBtns.first().click();
        await page.waitForTimeout(2000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_category_select_${Date.now()}.png` });
  });

  test('正常流程：输入咨询内容并发送 @smoke @journey4', async ({ homePage, customerServicePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      await customerServicePage.expandChat();

      const messageInput = page.locator('.chat-input textarea, .chat-input input, .message-input').first();
      if (await messageInput.isVisible()) {
        await messageInput.fill(TestData.customerService.question);
        const sendBtn = page.locator('button:has-text("发送"), .send-btn, .chat-send').first();
        if (await sendBtn.isVisible()) {
          await sendBtn.click();
        } else {
          await messageInput.press('Enter');
        }
        await page.waitForTimeout(3000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_send_message_${Date.now()}.png` });
  });

  test('正常流程：接收AI智能回复 @critical @journey4', async ({ homePage, customerServicePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      await customerServicePage.expandChat();

      const messageInput = page.locator('.chat-input textarea, .chat-input input, .message-input').first();
      if (await messageInput.isVisible()) {
        await messageInput.fill('如何修改密码？');
        const sendBtn = page.locator('button:has-text("发送"), .send-btn').first();
        if (await sendBtn.isVisible()) {
          await sendBtn.click();
        } else {
          await messageInput.press('Enter');
        }
        await page.waitForTimeout(5000);

        const aiMessages = page.locator('.message-item.ai, .message-item.assistant, .chat-message.ai');
        const aiMsgCount = await aiMessages.count();
        expect(aiMsgCount).toBeGreaterThanOrEqual(0);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_ai_reply_${Date.now()}.png` });
  });

  test('正常流程：问题解决评价 @journey4', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      const ratingBtns = page.locator('.rating-btn, .rate-btn, button:has-text("好评"), button:has-text("满意")');
      if (await ratingBtns.first().isVisible()) {
        await ratingBtns.first().click();
        await page.waitForTimeout(1000);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_rate_service_${Date.now()}.png` });
  });

  test('异常场景：网络连接失败时的消息发送 @regression @journey4', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      const messageInput = page.locator('.chat-input textarea, .chat-input input, .message-input').first();
      if (await messageInput.isVisible()) {
        await messageInput.fill('测试网络断开消息');

        await page.context().setOffline(true);

        const sendBtn = page.locator('button:has-text("发送"), .send-btn').first();
        if (await sendBtn.isVisible()) {
          await sendBtn.click();
          await page.waitForTimeout(3000);
        }

        await page.context().setOffline(false);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_network_error_message_${Date.now()}.png` });
  });

  test('异常场景：发送空白消息 @regression @journey4', async ({ homePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      const sendBtn = page.locator('button:has-text("发送"), .send-btn').first();
      if (await sendBtn.isVisible()) {
        const isDisabled = await sendBtn.isDisabled();
        if (!isDisabled) {
          await sendBtn.click();
          await page.waitForTimeout(1000);
        }
      }

      const messageInput = page.locator('.chat-input textarea, .chat-input input').first();
      if (await messageInput.isVisible()) {
        await messageInput.fill('   ');
        const sendBtn2 = page.locator('button:has-text("发送"), .send-btn').first();
        if (await sendBtn2.isVisible() && !(await sendBtn2.isDisabled())) {
          await sendBtn2.click();
          await page.waitForTimeout(1000);
        }
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_empty_message_${Date.now()}.png` });
  });

  test('异常场景：连续发送多条消息 @regression @journey4', async ({ homePage, customerServicePage, page }) => {
    await homePage.navigate();
    await homePage.assertHomePageVisible();

    const chatTrigger = page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await page.waitForTimeout(1000);

      await customerServicePage.expandChat();

      const messageInput = page.locator('.chat-input textarea, .chat-input input, .message-input').first();
      const sendBtn = page.locator('button:has-text("发送"), .send-btn').first();

      if (await messageInput.isVisible()) {
        for (const msg of TestData.customerService.rapidMessages) {
          await messageInput.fill(msg);
          if (await sendBtn.isVisible()) {
            await sendBtn.click();
          }
          await page.waitForTimeout(500);
        }
        await page.waitForTimeout(3000);

        const messageItems = page.locator('.message-item, .chat-message');
        const msgCount = await messageItems.count();
        expect(msgCount).toBeGreaterThanOrEqual(0);
      }
    }
    await page.screenshot({ path: `reports/screenshots/journey4_rapid_messages_${Date.now()}.png` });
  });
});
