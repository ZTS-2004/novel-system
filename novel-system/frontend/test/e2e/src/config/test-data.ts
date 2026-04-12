export interface TestNovel {
  id: number;
  title: string;
  category: string;
  authorName: string;
  price: number;
  isFree: boolean;
}

export interface TestChapter {
  id: number;
  novelId: number;
  title: string;
  isFree: boolean;
  price: number;
}

export interface TestComment {
  content: string;
  novelId: number;
}

const timestamp = Date.now();
const randomSuffix = Math.floor(Math.random() * 10000);

export const TestData = {
  get uniqueUserPrefix() {
    return `e2e_${timestamp}_${randomSuffix}`;
  },

  newUser: {
    username: `e2e_user_${timestamp}_${randomSuffix}`,
    password: 'Test@123456',
    email: `e2e_user_${timestamp}_${randomSuffix}@test.com`
  },

  existingUser: {
    username: 'e2e_test_user',
    password: 'test123456'
  },

  authorUser: {
    username: 'e2e_test_author',
    password: 'author123456'
  },

  adminUser: {
    username: 'admin',
    password: 'admin123'
  },

  invalidCredentials: {
    wrongPassword: 'wrong_password_123',
    nonExistentUser: `nonexistent_${timestamp}`,
    emptyPassword: '',
    emptyUsername: ''
  },

  rechargePackages: {
    minimum: { price: 6, coins: 60 },
    recommended: { price: 30, coins: 300 },
    premium: { price: 100, coins: 1000 }
  },

  novel: {
    title: `E2E测试小说_${timestamp}`,
    category: '玄幻',
    description: `这是E2E自动化测试创建的小说，创建时间: ${new Date().toISOString()}`,
    price: 0
  },

  paidNovel: {
    title: `E2E付费小说_${timestamp}`,
    category: '都市',
    description: `这是E2E自动化测试创建的付费小说，创建时间: ${new Date().toISOString()}`,
    price: 10
  },

  chapter: {
    title: `E2E测试章节_${timestamp}`,
    content: `这是E2E自动化测试创建的章节内容。\n\n第一段：在遥远的未来，人类已经掌握了星际旅行的技术。\n\n第二段：宇宙中的每一个角落都留下了探索者的足迹。\n\n第三段：然而，未知的危险也在暗处潜伏。`
  },

  comment: {
    valid: `E2E测试评论_${timestamp} - 这本小说写得真好！`,
    tooShort: '好',
    xssContent: '<script>alert("xss")</script>测试评论',
    sqlInjection: "'; DROP TABLE comments; --"
  },

  authorApply: {
    penName: `E2E笔名_${timestamp}`,
    realName: 'E2E测试作者',
    idCard: '110101199001011234',
    reason: `申请成为作者，用于E2E自动化测试。申请时间: ${new Date().toISOString()}`
  },

  searchKeywords: {
    valid: '星际',
    chinese: '玄幻',
    english: 'test',
    empty: '',
    special: '@#$%'
  },

  announcement: {
    title: `E2E测试公告_${timestamp}`,
    content: `这是E2E自动化测试创建的系统公告。发布时间: ${new Date().toISOString()}`,
    shortContent: '短'
  },

  customerService: {
    question: '如何充值书币？',
    emptyMessage: '',
    longMessage: '这是一条很长的消息'.repeat(50),
    rapidMessages: ['问题1', '问题2', '问题3']
  },

  generateUniqueUsername(): string {
    return `e2e_${Date.now()}_${Math.floor(Math.random() * 10000)}`;
  },

  generateUniqueEmail(): string {
    return `e2e_${Date.now()}_${Math.floor(Math.random() * 10000)}@test.com`;
  }
};

export default TestData;
