import { Page, Locator, expect } from '@playwright/test';
import { BasePage } from './BasePage';

export class CustomerServicePage extends BasePage {
  readonly chatWidget: Locator;
  readonly chatHeader: Locator;
  readonly chatBody: Locator;
  readonly messageInput: Locator;
  readonly sendBtn: Locator;
  readonly messagesList: Locator;
  readonly messageItems: Locator;
  readonly aiMessages: Locator;
  readonly userMessages: Locator;
  readonly expandBtn: Locator;
  readonly closeBtn: Locator;
  readonly themeToggle: Locator;
  readonly quickReplyBtns: Locator;
  readonly ratingBtns: Locator;
  readonly tabChat: Locator;
  readonly tabStats: Locator;
  readonly statusText: Locator;

  constructor(page: Page) {
    super(page);
    this.chatWidget = page.locator('.ai-assistant, .customer-service').first();
    this.chatHeader = page.locator('.chat-header').first();
    this.chatBody = page.locator('.chat-body, .messages-container').first();
    this.messageInput = page.locator('.chat-input textarea, .chat-input input, .message-input').first();
    this.sendBtn = page.locator('button:has-text("发送"), .send-btn, .chat-send').first();
    this.messagesList = page.locator('.messages-container, .message-list').first();
    this.messageItems = page.locator('.message-item, .chat-message');
    this.aiMessages = page.locator('.message-item.ai, .message-item.assistant, .chat-message.ai');
    this.userMessages = page.locator('.message-item.user, .chat-message.user');
    this.expandBtn = page.locator('.chat-header button:has(.el-icon), .toggle-btn').nth(1);
    this.closeBtn = page.locator('.chat-header button:last-child, .close-btn').first();
    this.themeToggle = page.locator('.chat-header button:first-child, .theme-btn').first();
    this.quickReplyBtns = page.locator('.quick-reply-btn, .quick-reply button');
    this.ratingBtns = page.locator('.rating-btn, .rate-btn, button:has-text("好评"), button:has-text("差评")');
    this.tabChat = page.locator('.tab-item:has-text("AI对话"), .tab:has-text("对话")').first();
    this.tabStats = page.locator('.tab-item:has-text("数据分析"), .tab:has-text("统计")').first();
    this.statusText = page.locator('.chat-status, .status-text').first();
  }

  async openChat(): Promise<void> {
    const chatTrigger = this.page.locator('.ai-assistant, .customer-service-btn, .chat-trigger').first();
    if (await chatTrigger.isVisible()) {
      await chatTrigger.click();
      await this.page.waitForTimeout(500);
    }
  }

  async expandChat(): Promise<void> {
    if (await this.chatHeader.isVisible()) {
      const isExpanded = await this.chatBody.isVisible();
      if (!isExpanded) {
        await this.chatHeader.click();
        await this.page.waitForTimeout(300);
      }
    }
  }

  async sendMessage(message: string): Promise<void> {
    await this.expandChat();
    await this.messageInput.fill(message);
    await this.sendBtn.click();
    await this.page.waitForTimeout(2000);
  }

  async sendMultipleMessages(messages: string[]): Promise<void> {
    for (const msg of messages) {
      await this.sendMessage(msg);
      await this.page.waitForTimeout(500);
    }
  }

  async clickQuickReply(index: number): Promise<void> {
    await this.quickReplyBtns.nth(index).click();
    await this.page.waitForTimeout(1500);
  }

  async rateService(rating: 'good' | 'bad'): Promise<void> {
    const btn = rating === 'good'
      ? this.page.locator('button:has-text("好评"), button:has-text("满意")').first()
      : this.page.locator('button:has-text("差评"), button:has-text("不满意")').first();
    if (await btn.isVisible()) {
      await btn.click();
      await this.page.waitForTimeout(500);
    }
  }

  async closeChat(): Promise<void> {
    if (await this.closeBtn.isVisible()) {
      await this.closeBtn.click();
      await this.page.waitForTimeout(300);
    }
  }

  async getLastAiMessage(): Promise<string | null> {
    const lastAiMsg = this.aiMessages.last();
    if (await lastAiMsg.isVisible()) {
      return lastAiMsg.textContent();
    }
    return null;
  }

  async getMessageCount(): Promise<number> {
    return this.messageItems.count();
  }

  async isChatOpen(): Promise<boolean> {
    return this.chatBody.isVisible();
  }

  async assertChatVisible(): Promise<void> {
    await expect(this.chatWidget).toBeVisible({ timeout: 10000 });
  }
}
