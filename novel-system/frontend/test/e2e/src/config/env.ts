import dotenv from 'dotenv';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

dotenv.config({ path: path.resolve(__dirname, '../../.env.test') });

interface EnvConfig {
  frontendUrl: string;
  apiBaseUrl: string;
  headless: boolean;
  testTimeout: number;
}

interface TestUser {
  username: string;
  password: string;
  email: string;
}

interface TestConfig {
  env: EnvConfig;
  users: {
    normal: TestUser;
    author: TestUser;
    admin: TestUser;
  };
  novels: {
    defaultNovelId: number;
    defaultChapterId: number;
  };
  viewports: {
    mobile: { width: number; height: number };
    tablet: { width: number; height: number };
    desktop: { width: number; height: number };
  };
}

const config: TestConfig = {
  env: {
    frontendUrl: process.env.FRONTEND_URL || 'http://localhost:5173',
    apiBaseUrl: process.env.API_BASE_URL || 'http://localhost:8109/api',
    headless: process.env.HEADLESS !== 'false',
    testTimeout: parseInt(process.env.TEST_TIMEOUT || '60000', 10)
  },
  users: {
    normal: {
      username: process.env.TEST_USER_USERNAME || 'e2e_test_user',
      password: process.env.TEST_USER_PASSWORD || 'test123456',
      email: process.env.TEST_USER_EMAIL || 'e2e@test.com'
    },
    author: {
      username: process.env.TEST_AUTHOR_USERNAME || 'e2e_test_author',
      password: process.env.TEST_AUTHOR_PASSWORD || 'author123456',
      email: process.env.TEST_AUTHOR_EMAIL || 'author@test.com'
    },
    admin: {
      username: process.env.ADMIN_USERNAME || 'admin',
      password: process.env.ADMIN_PASSWORD || 'admin123',
      email: ''
    }
  },
  novels: {
    defaultNovelId: parseInt(process.env.TEST_NOVEL_ID || '15', 10),
    defaultChapterId: parseInt(process.env.TEST_CHAPTER_ID || '593', 10)
  },
  viewports: {
    mobile: { width: 375, height: 812 },
    tablet: { width: 768, height: 1024 },
    desktop: { width: 1920, height: 1080 }
  }
};

export default config;
