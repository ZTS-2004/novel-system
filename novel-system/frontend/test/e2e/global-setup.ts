import { execSync } from 'child_process';
import { FullConfig } from '@playwright/test';

async function globalSetup(config: FullConfig) {
  try {
    execSync('redis-cli DEL "rate_limit:login:0:0:0:0:0:0:0:1" "rate_limit:normal:0:0:0:0:0:0:0:1" "rate_limit:sensitive:0:0:0:0:0:0:0:1"', { stdio: 'pipe' });
    console.log('✅ Redis rate limit keys cleared');
  } catch (e) {
    console.log('⚠️ Could not clear Redis rate limit keys:', (e as Error).message);
  }
}

export default globalSetup;
