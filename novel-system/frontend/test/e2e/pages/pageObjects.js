export class HomePage {
  constructor(page) {
    this.page = page
    this.url = '/'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get novelList() {
    return this.page.locator('[class*="novel"], [class*="book"], .novel-item, [class*="card"]')
  }

  get carousel() {
    return this.page.locator('.el-carousel, [class*="carousel"]')
  }

  get categoryList() {
    return this.page.locator('[class*="category"], [class*="tag"]')
  }

  async searchNovel(keyword) {
    const searchInput = this.page.locator('input[placeholder*="搜索"], input[type="search"]')
    await searchInput.fill(keyword)
    await searchInput.press('Enter')
    await this.page.waitForLoadState('networkidle')
  }
}

export class LoginPage {
  constructor(page) {
    this.page = page
    this.url = '/login'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get usernameInput() {
    return this.page.locator('input[placeholder*="账号"], input[type="text"]').first()
  }

  get passwordInput() {
    return this.page.locator('input[type="password"]')
  }

  get submitButton() {
    return this.page.locator('button[type="submit"], button:has-text("登录")').first()
  }

  async login(username, password) {
    await this.usernameInput.fill(username)
    await this.passwordInput.fill(password)
    await this.submitButton.click()
    await this.page.waitForTimeout(1000)
  }
}

export class NovelDetailPage {
  constructor(page) {
    this.page = page
  }

  get novelTitle() {
    return this.page.locator('h1, [class*="title"]').first()
  }

  get chapterList() {
    return this.page.locator('[class*="chapter"], [class*="catalog"] li, .chapter-item')
  }

  get readButton() {
    return this.page.locator('button:has-text("阅读"), button:has-text("开始阅读")').first()
  }

  get buyButton() {
    return this.page.locator('button:has-text("购买"), button:has-text("立即购买")')
  }
}

export class ChapterPage {
  constructor(page) {
    this.page = page
  }

  get chapterTitle() {
    return this.page.locator('h1, [class*="chapter-title"]').first()
  }

  get chapterContent() {
    return this.page.locator('[class*="content"], .chapter-content, article')
  }

  get prevButton() {
    return this.page.locator('button:has-text("上一章"), button:has-text("上一页")').first()
  }

  get nextButton() {
    return this.page.locator('button:has-text("下一章"), button:has-text("下一页")').first()
  }
}

export class UserCenterPage {
  constructor(page) {
    this.page = page
    this.url = '/user-center'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get profileSection() {
    return this.page.locator('[class*="profile"], [class*="info"]')
  }

  get avatar() {
    return this.page.locator('[class*="avatar"], img[class*="avatar"]')
  }
}

export class AuthorCenterPage {
  constructor(page) {
    this.page = page
    this.url = '/author-center'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get createNovelButton() {
    return this.page.locator('button:has-text("创建小说"), button:has-text("新建作品")').first()
  }

  get myNovels() {
    return this.page.locator('[class*="novel"], [class*="book"]')
  }
}

export class AdminPage {
  constructor(page) {
    this.page = page
    this.url = '/admin'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get userManagementLink() {
    return this.page.locator('a:has-text("用户管理"), [class*="menu"] :has-text("用户")').first()
  }

  get contentAuditLink() {
    return this.page.locator('a:has-text("内容审核"), [class*="menu"] :has-text("审核")').first()
  }

  get dataTable() {
    return this.page.locator('.el-table, [class*="table"]')
  }
}