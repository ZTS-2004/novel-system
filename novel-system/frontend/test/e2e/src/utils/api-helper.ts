import { APIRequestContext, request } from '@playwright/test';
import config from '../config/env';

export class ApiHelper {
  private apiContext: APIRequestContext | null = null;
  private token: string | null = null;

  async init(): Promise<void> {
    this.apiContext = await request.newContext({
      baseURL: config.env.apiBaseUrl,
      extraHTTPHeaders: {
        'Content-Type': 'application/json'
      }
    });
  }

  async login(username: string, password: string): Promise<string> {
    if (!this.apiContext) await this.init();
    const response = await this.apiContext!.post('/users/login', {
      data: { username, password }
    });
    const data = await response.json();
    if (data.code === 200 && data.data?.token) {
      this.token = data.data.token;
      return this.token;
    }
    throw new Error(`Login failed: ${data.message || 'Unknown error'}`);
  }

  async cleanupTestUser(username: string): Promise<void> {
    try {
      if (!this.token) {
        await this.login(config.users.admin.username, config.users.admin.password);
      }
      const response = await this.apiContext!.get('/admin/users', {
        params: { keyword: username },
        headers: { Authorization: `Bearer ${this.token}` }
      });
      const data = await response.json();
      if (data.code === 200 && data.data?.records) {
        for (const user of data.data.records) {
          if (user.username === username) {
            await this.apiContext!.delete(`/admin/users/${user.id}`, {
              headers: { Authorization: `Bearer ${this.token}` }
            });
          }
        }
      }
    } catch {
      // 静默处理清理失败
    }
  }

  async cleanupTestNovel(title: string): Promise<void> {
    try {
      if (!this.token) {
        await this.login(config.users.author.username, config.users.author.password);
      }
      const response = await this.apiContext!.get('/authors/novels', {
        headers: { Authorization: `Bearer ${this.token}` }
      });
      const data = await response.json();
      if (data.code === 200 && data.data) {
        const novels = Array.isArray(data.data) ? data.data : data.data.records || [];
        for (const novel of novels) {
          if (novel.title?.includes(title) || title.includes('E2E')) {
            await this.apiContext!.delete(`/authors/novels/${novel.id}`, {
              headers: { Authorization: `Bearer ${this.token}` }
            });
          }
        }
      }
    } catch {
      // 静默处理清理失败
    }
  }

  async cleanupTestAnnouncement(title: string): Promise<void> {
    try {
      if (!this.token) {
        await this.login(config.users.admin.username, config.users.admin.password);
      }
      const response = await this.apiContext!.get('/admin/news', {
        headers: { Authorization: `Bearer ${this.token}` }
      });
      const data = await response.json();
      if (data.code === 200 && data.data) {
        const news = Array.isArray(data.data) ? data.data : data.data.records || [];
        for (const item of news) {
          if (item.title?.includes(title) || title.includes('E2E')) {
            await this.apiContext!.delete(`/admin/news/${item.id}`, {
              headers: { Authorization: `Bearer ${this.token}` }
            });
          }
        }
      }
    } catch {
      // 静默处理清理失败
    }
  }

  async getNovelList(category?: string): Promise<unknown[]> {
    if (!this.apiContext) await this.init();
    const response = await this.apiContext!.get('/novels', {
      params: category ? { category } : {}
    });
    const data = await response.json();
    if (data.code === 200 && data.data) {
      return Array.isArray(data.data) ? data.data : data.data.records || [];
    }
    return [];
  }

  async dispose(): Promise<void> {
    if (this.apiContext) {
      await this.apiContext.dispose();
      this.apiContext = null;
    }
  }
}
