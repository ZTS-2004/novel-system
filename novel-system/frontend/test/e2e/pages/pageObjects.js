export class HomePage {
  constructor(page) {
    this.page = page
    this.url = '/home'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get novelList() {
    return this.page.locator('.featured-card, .novel-card, [class*="card"]')
  }

  get carousel() {
    return this.page.locator('.news-carousel, [class*="carousel"]')
  }

  get categoryList() {
    return this.page.locator('.category-tab, [class*="category"] button')
  }

  async searchNovel(keyword) {
    const searchInput = this.page.locator('input[type="search"], input[placeholder*="搜索"]')
    await searchInput.fill(keyword)
    await searchInput.press('Enter')
    await this.page.waitForLoadState('networkidle')
  }
}

export class NovelDetailPage {
  constructor(page) {
    this.page = page
  }

  get novelTitle() {
    return this.page.locator('.novel-title, h1').first()
  }

  get chapterList() {
    return this.page.locator('.chapter-item, [class*="chapter"] li, .catalog-item')
  }

  get readButton() {
    return this.page.locator('button:has-text("阅读"), button:has-text("开始阅读")').first()
  }

  get buyButton() {
    return this.page.locator('button:has-text("购买"), button:has-text("立即购买")')
  }

  get coverImage() {
    return this.page.locator('.cover-img, [class*="cover"] img').first()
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
    return this.page.locator('.chapter-content, .content, article')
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
    this.url = '/user'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get profileSection() {
    return this.page.locator('.user-info, [class*="profile"], [class*="user-info"]')
  }

  get avatar() {
    return this.page.locator('.avatar, [class*="avatar"]')
  }
}

export class AuthorCenterPage {
  constructor(page) {
    this.page = page
    this.url = '/author'
  }

  async goto() {
    await this.page.goto(this.url)
    await this.page.waitForLoadState('networkidle')
  }

  get createNovelButton() {
    return this.page.locator('button:has-text("创建小说"), button:has-text("新建作品")').first()
  }

  get myNovels() {
    return this.page.locator('.novel-item, [class*="novel"]')
  }

  get statsCards() {
    return this.page.locator('[class*="stat"], [class*="count"], .stat-item, [class*="card"]')
  }
}

export class AdminPage {
  constructor(page) {
    this.page = page
  }

  get dataTable() {
    return this.page.locator('.el-table, [class*="table"]')
  }

  get sidebar() {
    return this.page.locator('[class*="sidebar"], [class*="menu"], nav, .el-aside')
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